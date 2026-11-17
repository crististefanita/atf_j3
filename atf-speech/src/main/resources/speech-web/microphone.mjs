const api = '/api/v1/microphone';
const rate = 16_000;

const messages = {
    KEY_REQUIRED: 'Introdu cheia de acces corectă.',
    MIC_BUSY: 'Microfonul este folosit într-o altă sesiune.',
    MIC_NO_AUDIO: 'Nu a sosit audio. Pornește din nou și vorbește după ce apare „Se ascultă”.',
    MIC_SESSION: 'Sesiunea a expirat. Poți porni o captură nouă.',
    MIC_OFFSET: 'Fluxul audio a fost întrerupt. Textul rămas este parțial.',
    MIC_LAG: 'Transferul audio nu mai ține pasul. Textul rămas este parțial.',
    MIC_DEVICE: 'Microfonul a încetat să livreze audio.',
    MIC_FAILED: 'Serviciul de transcriere nu a putut procesa captura. Poți încerca din nou.',
    PROCESS_START: 'Motorul local nu a putut fi pornit. Verifică diagnosticul serviciului.',
    AbortError: 'Browserul nu a putut porni microfonul. Verifică dacă dispozitivul este disponibil.',
    NotSupportedError: 'Browserul sau dispozitivul audio nu acceptă formatul de captură.',
    NotAllowedError: 'Permite accesul la microfon din browser și încearcă din nou.',
    NotFoundError: 'Nu există un microfon disponibil în browser.',
    NotReadableError: 'Browserul nu poate citi microfonul selectat.',
    TIMEOUT: 'Motorul nu a răspuns în timp util.',
    TimeoutError: 'Serviciul sau microfonul nu a răspuns în timp util.',
    OUTPUT_LIMIT: 'Sesiunea a atins limita profilului de streaming.',
};

export function mountMicrophone({headers, transport, nativeCapture = false}) {
    const element = id => document.getElementById(id);
    const start = element('mic-start');
    const stop = element('mic-stop');
    const status = element('mic-status');
    const error = element('mic-error');
    const text = element('live-text');
    const follow = element('mic-follow');
    const save = element('mic-save');
    const clock = element('mic-time');
    const level = element('mic-level');
    let current;
    let download;

    element('microphone').hidden = false;
    element('live-output').hidden = false;
    setStatus('ready', 'Pregătit');
    start.disabled = !navigator.mediaDevices?.getUserMedia || !window.AudioWorkletNode;
    if (start.disabled) setStatus('error', 'Microfon indisponibil la această adresă.');

    start.addEventListener('click', begin);
    stop.addEventListener('click', finish);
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
            setStatus('ready', run.started && run.text ? 'Text parțial · sesiune închisă' :
                download ? 'Transcriere anterioară păstrată' : 'Pregătit');
        }
    });

    function setStatus(state, label) {
        status.dataset.state = state;
        status.textContent = label;
        start.classList.toggle('home-primary', state !== 'listening');
        stop.classList.toggle('home-primary', state === 'listening');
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
        const run = {headers: headers(), abort: new AbortController(), offset: 0, pending: 0, queue: Promise.resolve(), text: ''};
        run.trigger = document.activeElement === start ? start : null;
        current = run;
        start.disabled = true;
        error.hidden = true;
        setStatus('opening', 'Se pregătește microfonul…');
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
                else if (data instanceof ArrayBuffer) enqueue(run, data);
            };
            run.node.onprocessorerror = () => fail(run, new Error('MIC_DEVICE'));
            setStatus('opening', 'Permite accesul la microfon…');
            run.stream = await navigator.mediaDevices.getUserMedia({
                audio: {channelCount: 1, echoCancellation: false, noiseSuppression: false, autoGainControl: false}, video: false,
            });
            if (current !== run) { release(run); return; }
            const source = run.context.createMediaStreamSource(run.stream);
            for (const track of run.stream.getAudioTracks()) {
                track.addEventListener('ended', () => fail(run, new Error('MIC_DEVICE')), {once: true});
            }
            run.lastFrame = performance.now();
            run.watchdog = setInterval(() => {
                if (!run.stopping && performance.now() - run.lastFrame > 4000) fail(run, new Error('MIC_DEVICE'));
            }, 1000);
            source.connect(run.node).connect(run.context.destination);
            run.started = true;
            clearPreviousResult();
            stop.disabled = false;
            setStatus('listening', 'Se ascultă');
            transferFocus(run.trigger, stop);
        } catch (problem) {
            console.warn('Speech Lab microphone:', problem.stack ?? problem.message);
            fail(run, problem);
        }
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
            showText(run.text);
        }
    }

    async function finish() {
        const run = current;
        if (!run?.node || run.stopping) return;
        run.trigger = document.activeElement === stop ? stop : null;
        run.stopping = true;
        stop.disabled = true;
        setStatus('finishing', 'Se finalizează…');
        try {
            await new Promise((resolve, reject) => {
                const timer = setTimeout(() => reject(new Error('MIC_DEVICE')), 3000);
                run.flushed = () => { clearTimeout(timer); resolve(); };
                run.node.port.postMessage('stop');
            });
            release(run);
            await run.queue;
            if (current !== run) return;
            const reply = await request(run, run.path + '/finish', undefined, run.offset);
            if (current !== run) return;
            apply(run, reply, run.offset, 'FINAL');
            if (run.text.trim()) {
                download = URL.createObjectURL(new Blob([run.text], {type: 'text/plain;charset=utf-8'}));
                save.href = download;
                save.hidden = false;
            }
            settle(run);
            setStatus('done', run.text.trim() ? 'Transcriere finală' : 'Captură încheiată · fără vorbire detectată');
            transferFocus(run.trigger, save.hidden ? start : save);
        } catch (problem) {
            fail(run, problem);
        }
    }

    function clearPreviousResult() {
        if (download) URL.revokeObjectURL(download);
        download = undefined;
        save.hidden = true;
        save.removeAttribute('href');
        showText('');
        displayTime(0);
    }

    function transferFocus(from, to) {
        if (from && (document.activeElement === from || document.activeElement === document.body)) {
            to.focus({preventScroll: true});
        }
    }

    function release(run) {
        clearInterval(run.watchdog);
        level.value = 0;
        run.stream?.getTracks().forEach(track => track.stop());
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
        stop.disabled = true;
    }

    function fail(run, problem) {
        if (current !== run) return;
        const from = document.activeElement === stop ? stop : run.trigger;
        settle(run);
        abandon(run);
        error.textContent = messages[problem.message] ?? messages[problem.name] ?? 'Captura s-a întrerupt. Încearcă din nou.';
        error.hidden = false;
        const label = run.text ? 'Text parțial · sesiune întreruptă' : 'Captură întreruptă';
        setStatus('error', !run.started && download ? 'Transcriere anterioară păstrată' : label);
        transferFocus(from, start);
    }
}
