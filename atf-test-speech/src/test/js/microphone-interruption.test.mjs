import test from 'node:test';
import assert from 'node:assert/strict';
import {mountMicrophone} from '../../../../atf-speech/src/main/resources/speech-web/microphone.mjs';

function control() {
    return Object.assign(new EventTarget(), {
        dataset: {}, scrollHeight: 0, scrollTop: 0, clientHeight: 0, value: '', textContent: '', classList: {toggle() {}},
        setAttribute(name, value) { this[name] = value; },
        removeAttribute(name) { delete this[name]; },
    });
}

class Track extends EventTarget {
    stop() {}
}

class Context {
    sampleRate = 16_000;
    audioWorklet = {async addModule() {}};
    async resume() {}
    async close() {}
    createMediaStreamSource() { return {connect: node => node, disconnect() {}}; }
}

for (const reason of ['ended', 'backlog']) {
    test(reason + ': interrupted words never enter a later complete TXT', async t => {
        const controls = new Map();
        const element = id => {
            if (!controls.has(id)) controls.set(id, control());
            return controls.get(id);
        };
        let track, node, starts = 0, downloads = [], cancels = 0, delayed;
        class Worklet {
            constructor() { node = this; }
            port = {postMessage: () => this.port.onmessage({data: 'flushed'})};
            connect() {}
        }
        t.mock.method(URL, 'createObjectURL', blob => { downloads.push(blob); return 'blob:fixture'; });
        t.mock.method(URL, 'revokeObjectURL', () => {});
        const globals = {
            document: {getElementById: element, activeElement: null}, window: Object.assign(new EventTarget(), {AudioWorkletNode: Worklet}),
            navigator: {mediaDevices: {async getUserMedia() {
                track = new Track();
                return {getTracks: () => [track], getAudioTracks: () => [track]};
            }}},
            AudioContext: Context, AudioWorkletNode: Worklet,
        };
        for (const [name, value] of Object.entries(globals)) {
            const original = Object.getOwnPropertyDescriptor(globalThis, name);
            Object.defineProperty(globalThis, name, {value, configurable: true});
            t.after(() => original ? Object.defineProperty(globalThis, name, original) : delete globalThis[name]);
        }
        const sessionId = 'abcdef01-0101-0101-0101-010101010101';
        const texts = ['First complete turn.', 'Unfinished words', 'Second complete turn.'];
        const reply = (kind, processedSamples) => ({kind, processedSamples, patch: {keep: 0, tail: texts[starts - 1]}});
        mountMicrophone({headers: () => ({}), transport: {
            async start() { starts++; return {id: sessionId, sampleRate: 16_000, frameSamples: 2560}; },
            async accept({offset}) {
                if (reason === 'backlog' && starts === 2 && offset > 0) {
                    const late = reply('PARTIAL', offset + 1);
                    return new Promise(resolve => { delayed = () => resolve(late); });
                }
                return reply('PARTIAL', offset + 1);
            },
            async finish({offset}) { return reply('FINAL', offset); },
            cancel() { cancels++; },
        }});
        const tick = () => new Promise(resolve => setImmediate(resolve));
        const status = () => element('mic-status').dataset.state;
        async function start() {
            element('mic-start').dispatchEvent(new Event('click'));
            await tick();
            assert.equal(status(), 'listening');
            if (starts === 3) assert.equal(element('live-text').value, texts[0]);
            node.port.onmessage({data: new ArrayBuffer(2)});
            await tick();
        }
        async function stop() {
            element('mic-stop').dispatchEvent(new Event('click'));
            await tick();
            assert.equal(status(), 'done');
        }
        try {
            await start();
            await stop();
            assert.equal(await downloads[0].text(), texts[0]);

            await start();
            if (reason === 'ended') {
                track.dispatchEvent(new Event('ended'));
            } else {
                // Hold the first reply and let accepted frame buffers exceed five seconds.
                node.port.onmessage({data: new ArrayBuffer(2)});
                await tick();
                assert.equal(typeof delayed, 'function');
                for (let frame = 0; frame < 32; frame++) node.port.onmessage({data: new ArrayBuffer(5120)});
                await tick();
            }
            assert.equal(status(), 'error');
            assert.equal(element('live-text').value, texts[0] + '\n' + texts[1]);
            assert.equal(element('mic-save').hidden, true);
            assert.equal(cancels, 1);

            await start();
            delayed?.();
            await tick();
            await stop();
            const expected = texts[0] + '\n' + texts[2];
            assert.equal(element('live-text').value, expected);
            assert.equal(await downloads[1].text(), expected);
        } finally {
            if (status() === 'listening') track.dispatchEvent(new Event('ended'));
        }
    });
}
