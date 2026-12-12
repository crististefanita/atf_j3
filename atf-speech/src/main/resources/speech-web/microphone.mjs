const api = '/api/v1/microphone';
const rate = 16_000;

const messages = {
    KEY_REQUIRED: 'Enter a valid access key.',
    MIC_BUSY: 'The microphone is in use by another session.',
    MIC_NO_AUDIO: 'No audio was received. Start again and speak after “Listening” appears.',
    MIC_SESSION: 'The session expired. You can start a new recording.',
    MIC_OFFSET: 'The audio stream was interrupted. The remaining transcript is partial.',
    MIC_LAG: 'Audio transfer fell behind. The remaining transcript is partial.',
    MIC_DEVICE: 'The microphone stopped delivering audio.',
    MIC_FAILED: 'The transcription service could not process the recording. Try again.',
    PROCESS_START: 'The local engine could not start. Check the service diagnostics.',
    AbortError: 'The browser could not start the microphone. Check that the device is available.',
    NotSupportedError: 'The browser or audio device does not support the capture format.',
    NotAllowedError: 'Allow microphone access in your browser and try again.',
    NotFoundError: 'No microphone is available in the browser.',
    NotReadableError: 'The browser cannot read the selected microphone.',
    TIMEOUT: 'The engine did not respond in time.',
    TimeoutError: 'The service or microphone did not respond in time.',
    OUTPUT_LIMIT: 'The session reached the streaming profile limit.',
};

export function appendTranscript(previous, next) {
    if (!previous) return next;
    if (!next) return previous;
    return previous.endsWith('\n') || next.startsWith('\n') ? previous + next : previous + '\n' + next;
}

export function mountMicrophone({headers, transport, nativeCapture = false}) {
    const element = id => document.getElementById(id);
    const start = element('mic-start');
    const pause = element('mic-pause');
    const stop = element('mic-stop');
    const clear = element('mic-clear');
    const status = element('mic-status');
    const error = element('mic-error');
    const text = element('live-text');
    const follow = element('mic-follow');
    const save = element('mic-save');
    const clock = element('mic-time');
    const level = element('mic-level');
    let current;
    let transcript = '';
    let download;

    element('microphone').hidden = false;
    element('live-output').hidden = false;
    setStatus('ready', 'Ready');
    start.disabled = !navigator.mediaDevices?.getUserMedia || !window.AudioWorkletNode;
    clear.disabled = !text.value;
    if (start.disabled) setStatus('error', 'Microphone unavailable at this address.');

    start.addEventListener('click', begin);
    pause.addEventListener('click', togglePause);
    stop.addEventListener('click', finish);
    clear.addEventListener('click', clearTranscript);
    text.addEventListener('scroll', () => { follow.hidden = atEnd(); });
    follow.addEventListener('click', () => {
        text.scrollTop = text.scrollHeight;
        text.focus({preventScroll: true});
    });
    window.addEventListener('pagehide', () => {
        if (current) {
            const run = current;
            settle(run);
            abandon(run);
            setStatus('ready', run.started && run.text ? 'Partial transcript · session closed' :
                download ? 'Previous transcript preserved' : 'Ready');
        }
    });

    function setStatus(state, label) {
        status.dataset.state = state;
        status.textContent = label;
        start.classList.toggle('home-primary', state !== 'listening');
        stop.classList.toggle('home-primary', state === 'listening');
        pause.classList.toggle('home-primary', state === 'paused');
        pause.textContent = state === 'paused' ? 'Resume' : 'Pause';
        pause.setAttribute('aria-pressed', state === 'paused' ? 'true' : 'false');
    }

    function atEnd() {
        return text.scrollHeight - text.clientHeight - text.scrollTop <= 12;
    }

    function showText(value) {
        const stick = atEnd();
        const position = text.scrollTop;
        const selection = [text.selectionStart, text.selectionEnd];
        text.value = value;
        if (!stick) text.setSelectionRange(...selection);
        text.scrollTop = stick ? text.scrollHeight : position;
        follow.hidden = atEnd();
    }

    function displayTime(samples, sampleRate = rate) {
        const seconds = Math.floor(samples / sampleRate);
        const value = [Math.floor(seconds / 60), seconds % 60].map(x => String(x).padStart(2, '0')).join(':');
        if (clock.textContent !== value) clock.textContent = value;
    }

    async function request(run, path, audio, offset) {
        if (transport) {
            const options = {id: run.id, offset, pcm: audio, signal: run.abort.signal, sampleRate: run.sampleRate};
            const method = path === api ? 'start' : audio ? 'accept' : 'finish';
            return transport[method](options);
        }
        const fields = {...run.headers};
        if (offset !== undefined) fields['X-Audio-Offset'] = String(offset);
        if (audio) fields['Content-Type'] = 'application/octet-stream';
        const response = await fetch(path, {
            method: 'POST', headers: fields, body: audio,
            signal: AbortSignal.any([run.abort.signal, AbortSignal.timeout(path === api ? 45000 : 20000)]),
        });
        const reply = await response.json();
        if (!response.ok) throw new Error(reply.error);
        if (reply.schemaVersion !== 1) throw new Error('MIC_PROTOCOL');
        return reply;
    }

    async function begin() {
        if (current) return;
        const run = {
            headers: headers(), abort: new AbortController(), offset: 0, pending: 0,
            queue: Promise.resolve(), text: '', baseText: transcript,
        };
        run.trigger = document.activeElement === start ? start : null;
        current = run;
        start.disabled = true;
        pause.hidden = true;
        pause.disabled = true;
        stop.disabled = true;
        clear.disabled = true;
        save.hidden = true;
        error.hidden = true;
        showText(run.baseText);
        displayTime(0);
        level.value = 0;
        setStatus('opening', 'Preparing microphone…');
        try {
            run.context = new AudioContext(nativeCapture ? {} : {sampleRate: rate});
            run.sampleRate = run.context.sampleRate;
            if (!nativeCapture && run.sampleRate !== rate) throw new Error('MIC_PROTOCOL');
            await run.context.audioWorklet.addModule(new URL('./pcm-worklet.mjs', import.meta.url));
            const opened = await request(run, api);
            run.id = opened.id;
            if (typeof opened.id === 'string' && /^[a-f0-9-]{36}$/.test(opened.id)) run.path = api + '/' + opened.id;
            if (current !== run) { abandon(run); return; }
            if (!run.path || opened.sampleRate !== run.sampleRate || !Number.isInteger(opened.frameSamples) ||
                opened.frameSamples < 1 || opened.frameSamples > run.sampleRate / 5) throw new Error('MIC_PROTOCOL');
            await run.context.resume();
            run.node = new AudioWorkletNode(run.context, 'speech-pcm', {
                channelCount: 1, channelCountMode: 'explicit', outputChannelCount: [1],
                processorOptions: {frameSamples: opened.frameSamples},
            });
            run.node.port.onmessage = ({data}) => {
                if (current !== run) return;
                if (data === 'flushed') run.flushed?.();
                else if (data === 'resumed') run.resumed?.();
                else if (data instanceof ArrayBuffer) enqueue(run, data);
            };
            run.node.onprocessorerror = () => fail(run, new Error('MIC_DEVICE'));
            setStatus('opening', 'Allow microphone access…');
            const stream = await navigator.mediaDevices.getUserMedia({
                audio: {channelCount: 1, echoCancellation: false, noiseSuppression: false, autoGainControl: false}, video: false,
            });
            if (current !== run) { stream.getTracks().forEach(track => track.stop()); release(run); return; }
            connectInput(run, stream);
            run.started = true;
            pause.hidden = false;
            pause.disabled = false;
            stop.disabled = false;
            setStatus('listening', 'Listening');
            transferFocus(run.trigger, stop);
        } catch (problem) {
            console.warn('Speech Lab microphone:', problem.stack ?? problem.message);
            fail(run, problem);
        }
    }

    function connectInput(run, stream) {
        run.stream = stream;
        run.source = run.context.createMediaStreamSource(stream);
        for (const track of stream.getAudioTracks()) {
            track.addEventListener('ended', () => {
                if (!run.pausing && !run.paused && !run.stopping) fail(run, new Error('MIC_DEVICE'));
            }, {once: true});
        }
        run.lastFrame = performance.now();
        clearInterval(run.watchdog);
        run.watchdog = setInterval(() => {
            if (!run.pausing && !run.paused && !run.stopping && performance.now() - run.lastFrame > 4000) {
                fail(run, new Error('MIC_DEVICE'));
            }
        }, 1000);
        run.source.connect(run.node).connect(run.context.destination);
    }

    function enqueue(run, pcm) {
        run.lastFrame = performance.now();
        const samples = pcm.byteLength / 2;
        const audio = new DataView(pcm);
        let peak = 0;
        for (let i = 0; i < pcm.byteLength; i += 2) peak = Math.max(peak, Math.abs(audio.getInt16(i, true)));
        level.value = peak / 32768;
        if (run.pending + samples > 5 * run.sampleRate) {
            fail(run, new Error('MIC_LAG'));
            return;
        }
        run.pending += samples;
        run.queue = run.queue.then(async () => {
            if (current !== run) return;
            const expected = run.offset + samples;
            const reply = await request(run, run.path + '/audio', pcm, run.offset);
            if (current === run) apply(run, reply, expected, 'PARTIAL');
        }).catch(problem => fail(run, problem)).finally(() => { run.pending -= samples; });
    }

    function apply(run, reply, expected, kind) {
        if (reply.kind !== kind || reply.processedSamples !== expected) throw new Error('MIC_PROTOCOL');
        run.offset = expected;
        displayTime(expected, run.sampleRate);
        if (reply.patch) {
            const {keep, tail} = reply.patch;
            if (!Number.isInteger(keep) || keep < 0 || keep > run.text.length || typeof tail !== 'string') {
                throw new Error('MIC_PROTOCOL');
            }
            run.text = run.text.slice(0, keep) + tail;
            if (run.stopping && run.text.trim()) run.stopText = run.text;
            showText(appendTranscript(run.baseText, run.stopText ?? run.text));
        }
    }

    async function signalWorklet(run, command, acknowledgement) {
        await new Promise((resolve, reject) => {
            const timer = setTimeout(() => reject(new Error('MIC_DEVICE')), 3000);
            run[acknowledgement] = () => { clearTimeout(timer); resolve(); };
            run.node.port.postMessage(command);
        });
    }

    async function togglePause() {
        const run = current;
        if (!run?.started || run.pausing || run.stopping) return;
        if (run.paused) return resume(run);
        run.pausing = true;
        pause.disabled = true;
        stop.disabled = true;
        setStatus('pausing', 'Pausing microphone…');
        try {
            await signalWorklet(run, 'pause', 'flushed');
            await run.queue;
            if (current !== run) return;
            releaseInput(run);
            run.paused = true;
            run.pausing = false;
            level.value = 0;
            pause.disabled = false;
            stop.disabled = false;
            setStatus('paused', 'Paused · transcript preserved');
        } catch (problem) {
            fail(run, problem);
        }
    }

    async function resume(run) {
        run.pausing = true;
        pause.disabled = true;
        stop.disabled = true;
        setStatus('opening', 'Resuming microphone…');
        try {
            const stream = await navigator.mediaDevices.getUserMedia({
                audio: {channelCount: 1, echoCancellation: false, noiseSuppression: false, autoGainControl: false}, video: false,
            });
            if (current !== run) { stream.getTracks().forEach(track => track.stop()); return; }
            await run.context.resume();
            await signalWorklet(run, 'resume', 'resumed');
            if (current !== run) { stream.getTracks().forEach(track => track.stop()); return; }
            run.paused = false;
            run.pausing = false;
            connectInput(run, stream);
            pause.disabled = false;
            stop.disabled = false;
            setStatus('listening', 'Listening');
        } catch (problem) {
            fail(run, problem);
        }
    }

    async function finish() {
        const run = current;
        if (!run?.node || run.stopping) return;
        run.trigger = document.activeElement === stop ? stop : null;
        run.stopping = true;
        // Keep usable text visible while draining audio and applying the final revision.
        run.stopText = run.text;
        run.pausing = true;
        pause.disabled = true;
        stop.disabled = true;
        setStatus('finishing', 'Finishing…');
        try {
            await signalWorklet(run, 'stop', 'flushed');
            release(run);
            await run.queue;
            if (current !== run) return;
            const reply = await request(run, run.path + '/finish', undefined, run.offset);
            if (current !== run) return;
            apply(run, reply, run.offset, 'FINAL');
            run.text = run.stopText;
            commit(run);
            publishDownload();
            settle(run);
            setStatus('done', transcript.trim() ? 'Stopped · transcript kept' : 'Stopped · no speech detected');
            transferFocus(run.trigger, save.hidden ? start : save);
        } catch (problem) {
            fail(run, problem);
        }
    }

    function commit(run) {
        if (run.committed) return;
        transcript = appendTranscript(run.baseText, run.text);
        run.committed = true;
        showText(transcript);
    }

    function clearTranscript() {
        if (current || !text.value) return;
        transcript = '';
        clearDownload();
        showText('');
        displayTime(0);
        error.hidden = true;
        clear.disabled = true;
        setStatus('ready', 'Transcript cleared');
        transferFocus(clear, start);
    }

    function publishDownload() {
        clearDownload();
        if (!transcript.trim()) return;
        download = URL.createObjectURL(new Blob([transcript], {type: 'text/plain;charset=utf-8'}));
        save.href = download;
        save.hidden = false;
    }

    function clearDownload() {
        if (download) URL.revokeObjectURL(download);
        download = undefined;
        save.hidden = true;
        save.removeAttribute('href');
    }

    function transferFocus(from, to) {
        if (from && (document.activeElement === from || document.activeElement === document.body)) {
            to.focus({preventScroll: true});
        }
    }

    function releaseInput(run) {
        clearInterval(run.watchdog);
        run.watchdog = undefined;
        try { run.source?.disconnect(); } catch { /* A closed browser graph is already released. */ }
        run.source = undefined;
        run.stream?.getTracks().forEach(track => track.stop());
        run.stream = undefined;
    }

    function release(run) {
        releaseInput(run);
        level.value = 0;
        if (run.context && run.context.state !== 'closed') void run.context.close().catch(() => {});
    }

    function abandon(run) {
        run.abort.abort();
        if (transport) { transport.cancel({id: run.id}); return; }
        if (run.path) void fetch(run.path, {method: 'DELETE', headers: run.headers, keepalive: true}).catch(() => {});
    }

    function settle(run) {
        current = undefined;
        release(run);
        start.disabled = false;
        pause.hidden = true;
        pause.disabled = true;
        pause.textContent = 'Pause';
        stop.disabled = true;
        clear.disabled = !text.value;
    }

    function fail(run, problem) {
        if (current !== run) return;
        const from = document.activeElement === stop || document.activeElement === pause ? document.activeElement : run.trigger;
        // Keep the interrupted preview visible without adding it to the next finalized session.
        if (run.text) showText(appendTranscript(run.baseText, run.text));
        settle(run);
        abandon(run);
        error.textContent = messages[problem.message] ?? messages[problem.name] ?? 'Capture was interrupted. Try again.';
        error.hidden = false;
        const partial = run.text.trim().length > 0;
        save.hidden = partial || !download;
        setStatus('error', partial ? 'Partial transcript · session interrupted' :
            !run.started && download ? 'Previous transcript preserved' : 'Capture interrupted');
        transferFocus(from, start);
    }
}
