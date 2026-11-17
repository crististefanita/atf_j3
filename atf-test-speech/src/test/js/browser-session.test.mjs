import assert from 'node:assert/strict';
import test from 'node:test';
import {BrowserSpeechSession} from '../../../../atf-speech/src/main/resources/speech-web/browser-session.mjs';
import {BrowserMicrophone} from '../../../../atf-speech/src/main/resources/speech-web/browser-microphone.mjs';

function decoder(sampleRate = 16000) {
    const input = [];
    const state = {input, text: '', freed: 0, finished: 0, endpoint: false, resets: 0};
    state.createStream = () => ({
        acceptWaveform(rate, samples) { assert.equal(rate, sampleRate); input.push([...samples]); },
        inputFinished() { state.finished++; },
        free() { state.freed++; },
    });
    state.isReady = () => false;
    state.getResult = () => ({text: state.text});
    state.isEndpoint = () => state.endpoint;
    state.reset = () => { state.text = ''; state.endpoint = false; state.resets++; };
    return state;
}

test('converts the exact signed PCM and excludes padding from the acknowledged samples', () => {
    const engine = decoder();
    const session = new BrowserSpeechSession(engine);
    const bytes = Uint8Array.from([0, 128, 255, 127, 0, 64]).buffer;
    assert.equal(session.accept(0, bytes).processedSamples, 3);
    assert.deepEqual(engine.input[1], [-1, 32767 / 32768, .5]);
    assert.deepEqual(session.finish(3), {schemaVersion: 1, kind: 'FINAL', processedSamples: 3, rawText: ''});
    assert.equal(engine.input[0].length, 8000);
    assert.equal(engine.input[2].length, 12800);
    assert.equal(engine.finished, 1);
    session.cancel();
    assert.equal(engine.freed, 1);
    assert.throws(() => session.accept(3, bytes), /MIC_SESSION/);
});

test('rejects reordered and malformed PCM before it reaches the decoder', () => {
    const engine = decoder();
    const session = new BrowserSpeechSession(engine);
    for (const offset of [-1, 1, NaN, .5]) assert.throws(() => session.accept(offset, new ArrayBuffer(2)), /MIC_OFFSET/);
    for (const bytes of [0, 1, 5122]) assert.throws(() => session.accept(0, new ArrayBuffer(bytes)), /MIC_FRAME/);
    assert.equal(engine.input.length, 1);
    assert.throws(() => session.finish(0), /MIC_NO_AUDIO/);
    assert.equal(engine.freed, 1);
});

test('passes the real capture rate to Sherpa and keeps padding and duration at that one rate', () => {
    for (const rate of [44100, 48000]) {
        const engine = decoder(rate);
        const session = new BrowserSpeechSession(engine, rate);
        assert.equal(session.frameSamples, Math.floor(rate * .16));
        assert.equal(session.accept(0, new ArrayBuffer(session.frameSamples * 2)).processedSamples, session.frameSamples);
        session.finish(session.frameSamples);
        assert.equal(engine.input[0].length, Math.round(rate * .5));
        assert.equal(engine.input[2].length, Math.round(rate * .8));
        assert.equal(engine.freed, 1);
    }
    for (const rate of [0, NaN, 44100.5, 96001]) assert.throws(() => new BrowserSpeechSession(decoder(), rate), /MIC_PROTOCOL/);
});

test('keeps full revised UTF-16 text and never splits a surrogate pair in a patch', () => {
    const engine = decoder();
    const session = new BrowserSpeechSession(engine);
    const previous = 'Aa'.repeat(150) + '🗣';
    engine.text = previous;
    const first = session.accept(0, new ArrayBuffer(2));
    assert.equal(first.patch.tail, previous);
    engine.text = 'Aa'.repeat(150) + '🗡';
    const next = session.accept(1, new ArrayBuffer(2));
    assert.equal(next.patch.keep, 300);
    assert.equal(previous.slice(0, next.patch.keep) + next.patch.tail, engine.text);
    engine.text = '';
    assert.deepEqual(session.finish(2).patch, {keep: 0, tail: ''});
});

test('preserves the terminal decoder error and still releases the stream', () => {
    const engine = decoder();
    const session = new BrowserSpeechSession(engine);
    session.accept(0, new ArrayBuffer(2));
    const cause = new Error('decoder failed');
    engine.isReady = () => { throw cause; };
    assert.throws(() => session.finish(1), error => error === cause);
    assert.equal(engine.freed, 1);
});

test('retains endpoint words across decoder resets and finalizes the remaining sentence', () => {
    const engine = decoder();
    const session = new BrowserSpeechSession(engine);
    engine.text = 'PLEASE OPEN THE BLUE FOLDER'; engine.endpoint = true;
    const first = session.accept(0, new ArrayBuffer(2));
    assert.equal(first.patch.tail, 'Please open the blue folder.');
    assert.equal(engine.resets, 1);
    engine.text = 'THE WEATHER IS CLEAR TODAY';
    const next = session.accept(1, new ArrayBuffer(2));
    const text = first.patch.tail.slice(0, next.patch.keep) + next.patch.tail;
    assert.equal(text, 'Please open the blue folder.\nThe weather is clear today');
    const final = session.finish(2);
    assert.equal(text.slice(0, final.patch.keep) + final.patch.tail, 'Please open the blue folder.\nThe weather is clear today.');
    assert.equal(final.rawText, 'PLEASE OPEN THE BLUE FOLDER\nTHE WEATHER IS CLEAR TODAY');
    assert.equal(final.processedSamples, 2);
});

test('retains the declared sample, frame and complete-text bounds', () => {
    for (const boundary of ['samples', 'frames', 'text']) {
        const engine = decoder();
        const session = new BrowserSpeechSession(engine);
        if (boundary === 'samples') session.received = 28800000;
        if (boundary === 'frames') session.frames = 20000;
        if (boundary === 'text') engine.text = 'a'.repeat(65537);
        assert.throws(() => session.accept(session.received, new ArrayBuffer(2)), /OUTPUT_LIMIT/);
        assert.equal(engine.freed, 1);
    }
});

class TestWorker {
    constructor() { TestWorker.last = this; this.sent = []; }
    postMessage(value) { this.sent.push(value); }
    terminate() { this.terminated = true; }
    emit(data) { this.onmessage({data}); }
}

test('a cancelled opening still returns its id so the stream can be closed', async t => {
    const client = new BrowserMicrophone(() => {}, new TestWorker());
    const worker = TestWorker.last;
    worker.emit({ready: true});
    await client.ready;
    const controller = new AbortController();
    const opening = client.start({signal: controller.signal});
    controller.abort();
    const request = worker.sent[0].request;
    worker.emit({request, value: {id: 'opened'}});
    assert.equal((await opening).id, 'opened');
    client.cancel({id: 'opened'});
    assert.equal(worker.sent[1].method, 'cancel');
    worker.emit({request: worker.sent[1].request, value: {}});
    client.close();
});

test('a five-second decoder timeout rejects every pending request and terminates the worker', async t => {
    t.mock.timers.enable({apis: ['setTimeout']});
    const client = new BrowserMicrophone(() => {}, new TestWorker());
    const worker = TestWorker.last;
    worker.emit({ready: true});
    await client.ready;
    const one = assert.rejects(client.accept({id: 'one', pcm: new ArrayBuffer(2)}), /TIMEOUT/);
    const two = assert.rejects(client.finish({id: 'one', offset: 1}), /TIMEOUT/);
    t.mock.timers.tick(5000);
    await Promise.all([one, two]);
    assert.equal(worker.terminated, true);
    assert.equal(client.pending.size, 0);
    await assert.rejects(client.start(), /PROCESS_START/);
});
