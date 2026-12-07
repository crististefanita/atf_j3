import test from 'node:test';
import assert from 'node:assert/strict';
import {mountMicrophone} from '../../../../atf-speech/src/main/resources/speech-web/microphone.mjs';

test('STOP retains the completed transcript, and Clear removes only the current result', async t => {
    const controls = new Map();
    const element = id => {
        if (!controls.has(id)) controls.set(id, Object.assign(new EventTarget(), {
            dataset: {}, scrollHeight: 0, scrollTop: 0, clientHeight: 0, value: '',
            disabled: true, classList: {toggle() {}}, removeAttribute(name) { delete this[name]; }, setAttribute(name, value) { this[name] = value; },
            focus() { document.activeElement = this; },
        }));
        return controls.get(id);
    };
    let node;
    class Worklet {
        constructor() { node = this; }
        port = {postMessage: () => {
            if (this.flushAudio) this.port.onmessage({data: new ArrayBuffer(2)});
            this.port.onmessage({data: 'flushed'});
        }};
        connect() {}
    }
    class Context {
        sampleRate = 16000;
        audioWorklet = {async addModule() {}};
        createMediaStreamSource() { return {connect: output => output, disconnect() {}}; }
        async resume() {}
        async close() {}
    }
    const track = Object.assign(new EventTarget(), {stop() {}});
    const globals = {
        document: {getElementById: element, activeElement: null},
        window: Object.assign(new EventTarget(), {AudioWorkletNode: Worklet}),
        navigator: {mediaDevices: {async getUserMedia() {
            return {getTracks: () => [track], getAudioTracks: () => [track]};
        }}},
        AudioContext: Context, AudioWorkletNode: Worklet,
    };
    for (const [name, value] of Object.entries(globals)) {
        const original = Object.getOwnPropertyDescriptor(globalThis, name);
        Object.defineProperty(globalThis, name, {value, configurable:true});
        t.after(() => original ? Object.defineProperty(globalThis, name, original) : delete globalThis[name]);
    }
    const urls = [], revoked = [];
    t.mock.method(URL, 'createObjectURL', blob => { urls.push(blob); return 'blob:speech-' + urls.length; });
    t.mock.method(URL, 'revokeObjectURL', url => revoked.push(url));
    let runs = 0;
    const finalText = ['First sentence.', 'Second sentence.', 'Third sentence.', '', 'Fifth sentence.'];
    const reply = (kind, processedSamples, tail) => ({kind, processedSamples, patch:{keep:0, tail}});
    mountMicrophone({headers: () => ({}), transport: {
        async start() { runs++; return {id:'abcdef01-0101-0101-0101-010101010101',sampleRate:16000,frameSamples:2560}; },
        async accept({offset}) {
            return reply('PARTIAL', offset + 1, runs === 4 && offset > 0 ? '' : 'Partial ' + runs);
        },
        async finish({offset}) { return reply('FINAL', offset, finalText[runs - 1]); },
        cancel() {},
    }});
    const tick = () => new Promise(resolve => setImmediate(resolve));
    const status = () => element('mic-status').dataset.state;
    const clear = element('mic-clear'), stop = element('mic-stop'), text = element('live-text'), save = element('mic-save');
    async function listen() {
        element('mic-start').dispatchEvent(new Event('click'));
        await tick();
        assert.equal(status(), 'listening');
        node.port.onmessage({data:new ArrayBuffer(2)});
        await tick();
    }
    try {
        assert.equal(clear.disabled, true);
        await listen();
        assert.equal(text.value, 'Partial 1');
        assert.equal(clear.disabled, true);
        clear.dispatchEvent(new Event('click'));
        assert.equal(text.value, 'Partial 1');
        stop.dispatchEvent(new Event('click'));
        await tick();
        assert.equal(status(), 'done');
        assert.equal(text.value, finalText[0]);
        assert.equal(clear.disabled, false);
        assert.equal(await urls[0].text(), finalText[0]);
        assert.equal(save.hidden, false);
        clear.focus();
        clear.dispatchEvent(new Event('click'));
        assert.equal(text.value, '');
        assert.equal(element('mic-time').textContent, '00:00');
        assert.equal(save.hidden, true);
        assert.equal(save.href, undefined);
        assert.equal(clear.disabled, true);
        assert.equal(document.activeElement, element('mic-start'));
        assert.deepEqual(revoked, ['blob:speech-1']);
        assert.equal(await urls[0].text(), finalText[0]);
        await listen();
        stop.dispatchEvent(new Event('click'));
        await tick();
        assert.equal(text.value, finalText[1]);
        assert.equal(await urls[1].text(), finalText[1]);
        element('mic-start').dispatchEvent(new Event('click'));
        await tick();
        assert.equal(status(), 'listening');
        assert.equal(text.value, finalText[1]);
        node.port.onmessage({data:new ArrayBuffer(2)});
        await tick();
        assert.equal(text.value, finalText[1] + '\nPartial 3');
        stop.dispatchEvent(new Event('click'));
        await tick();
        assert.equal(text.value, finalText[1] + '\n' + finalText[2]);
        assert.equal(await urls[2].text(), text.value);
        const previous = text.value;
        await listen();
        assert.equal(text.value, previous + '\nPartial 4');
        node.flushAudio = true;
        stop.dispatchEvent(new Event('click'));
        await tick();
        assert.equal(status(), 'done');
        assert.equal(text.value, previous + '\nPartial 4', 'An empty FINAL must keep the visible partial');
        const stopped = text.value;
        assert.equal(await urls[3].text(), stopped);
        assert.equal(clear.disabled, false);
        await listen();
        assert.equal(text.value, stopped + '\nPartial 5');
        stop.dispatchEvent(new Event('click'));
        await tick();
        assert.equal(text.value, stopped + '\n' + finalText[4]);
        assert.equal(await urls[4].text(), text.value);
        clear.dispatchEvent(new Event('click'));
        assert.equal(text.value, '');
    } finally { window.dispatchEvent(new Event('pagehide')); }
});
