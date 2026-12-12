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

test('keeps published dialogue continuations together while question turns stay separate', () => {
    const run = fragments => {
        const engine = decoder();
        const session = new BrowserSpeechSession(engine);
        let transcript = '';
        fragments.forEach((fragment, offset) => {
            engine.text = fragment;
            engine.endpoint = true;
            const reply = session.accept(offset, new ArrayBuffer(2));
            if (reply.patch) transcript = transcript.slice(0, reply.patch.keep) + reply.patch.tail;
        });
        session.cancel();
        return transcript;
    };

    assert.equal(run([
        'LOOK CELIA, WE HAVE TO FOLLOW OUR PASSIONS;',
        '...YOU HAVE YOUR ROBOTICS, AND I JUST WANT TO BE AWESOME IN SPACE.',
    ]), 'Look celia, we have to follow our passions; ...you have your robotics, and I just want to be awesome in space.');
    assert.equal(run(["I'M NOT FREAKED OUT BY-", "IT'S...", '...ALRIGHT! FINE!']),
        "I'm not freaked out by- it's... ...alright! Fine!");
    assert.equal(run(['EXCUSE ME?', 'EXCUSE ME, SIR?', 'EXCUSE ME?']),
        'Excuse me?\nExcuse me, sir?\nExcuse me?');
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

test('keeps Elephants Dream dialogue continuations and short replies auditable', () => {
    const run = fragments => {
        const engine = decoder();
        const session = new BrowserSpeechSession(engine);
        let transcript = '';
        fragments.forEach((fragment, offset) => {
            engine.text = fragment;
            engine.endpoint = true;
            const reply = session.accept(offset, new ArrayBuffer(2));
            if (reply.patch) transcript = transcript.slice(0, reply.patch.keep) + reply.patch.tail;
        });
        session.cancel();
        return transcript;
    };

    assert.equal(run(['ONE MOVE OUT OF PLACE...', "...AND YOU'RE GROUND TO A PULP."]),
        "One move out of place... ...and you're ground to a pulp.");
    assert.equal(run(['WHY?', 'NOW!']), 'Why?\nNow!');
    assert.equal(run(['NOTHING.', 'REALLY?', 'NO, NOTHING AT ALL.']),
        'Nothing.\nReally?\nNo, nothing at all.');
});

test('an empty endpoint cannot remove a committed turn or invent missing decoder text', () => {
    const engine = decoder();
    const session = new BrowserSpeechSession(engine);
    engine.text = 'CHECK THE FIRST BOX';
    engine.endpoint = true;
    const committed = session.accept(0, new ArrayBuffer(2));
    assert.deepEqual(committed.patch, {keep: 0, tail: 'Check the first box.'});

    engine.endpoint = true;
    const empty = session.accept(1, new ArrayBuffer(2));
    assert.equal(empty.patch, undefined);
    assert.equal(empty.processedSamples, 2);
    assert.equal(engine.resets, 2);

    engine.text = 'SECOND';
    const partial = session.accept(2, new ArrayBuffer(2));
    assert.deepEqual(partial.patch, {keep: committed.patch.tail.length, tail: '\nSecond'});
    engine.text = 'SECOND BOX';
    const final = session.finish(3);
    assert.equal(final.kind, 'FINAL');
    assert.equal(final.processedSamples, 3);
    assert.equal(final.rawText, 'CHECK THE FIRST BOX\nSECOND BOX');
    assert.deepEqual(final.patch, {keep: committed.patch.tail.length + partial.patch.tail.length, tail: ' box.'});
    assert.equal(engine.freed, 1);
});

test('the adapter does not invent an opening that is absent from both decoder revisions', () => {
    const engine = decoder();
    const session = new BrowserSpeechSession(engine);
    engine.endpoint = true;
    assert.equal(session.accept(0, new ArrayBuffer(2)).patch, undefined);
    engine.text = 'NOT SURE';
    assert.deepEqual(session.accept(1, new ArrayBuffer(2)).patch, {keep: 0, tail: 'Not sure'});
    const final = session.finish(2);
    assert.equal(final.rawText, 'NOT SURE');
    assert.deepEqual(final.patch, {keep: 'Not sure'.length, tail: '.'});
});
