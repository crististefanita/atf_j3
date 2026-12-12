import {readFile} from 'node:fs/promises';
import assert from 'node:assert/strict';
import test from 'node:test';
import {runInNewContext} from 'node:vm';

const asset = new URL('../../../../atf-speech/src/main/resources/speech-web/pcm-worklet.mjs', import.meta.url);
const program = await readFile(asset, 'utf8');

function microphone(frameSamples) {
    let Processor;
    const messages = [];
    class AudioWorkletProcessor {
        constructor() {
            this.port = {
                postMessage(value, transfer = []) {
                    messages.push(structuredClone(value, {transfer}));
                },
            };
        }
    }
    runInNewContext(program, {
        AudioWorkletProcessor,
        registerProcessor(name, implementation) {
            assert.equal(name, 'speech-pcm');
            Processor = implementation;
        },
    }, {filename: 'pcm-worklet.mjs'});
    const worklet = new Processor({processorOptions: {frameSamples}});
    return {
        messages,
        accept: (...samples) => worklet.process([[Float32Array.from(samples)]]),
        pause: () => worklet.port.onmessage({data: 'pause'}),
        resume: () => worklet.port.onmessage({data: 'resume'}),
        stop: () => worklet.port.onmessage({data: 'stop'}),
    };
}

function pcm(buffer) {
    const view = new DataView(buffer);
    return Array.from({length: buffer.byteLength / 2}, (_, i) => view.getInt16(i * 2, true));
}

test('clips samples and encodes signed 16-bit PCM in little-endian order', () => {
    const mic = microphone(5);
    assert.equal(mic.accept(-2, -0.5, 0, 0.5, 2), true);
    assert.deepEqual(pcm(mic.messages[0]), [-32768, -16384, 0, 16384, 32767]);
    assert.deepEqual([...new Uint8Array(mic.messages[0]).slice(0, 2)], [0, 128]);
});

test('keeps sample order across render blocks and flushes the exact remainder', () => {
    const mic = microphone(3);
    mic.accept(0, 0.5);
    assert.equal(mic.messages.length, 0);
    mic.accept(1, -1, -0.5);
    mic.stop();
    assert.deepEqual(mic.messages.map(value => typeof value === 'string' ? value : pcm(value)),
        [[0, 16384, 32767], [-32768, -16384], 'flushed']);
});

test('sends one flush acknowledgement even when stop is repeated without audio', () => {
    const mic = microphone(3);
    mic.stop();
    mic.stop();
    assert.equal(mic.accept(1, 0, -1), false);
    assert.deepEqual(mic.messages, ['flushed']);
});

test('pause flushes accepted samples, ignores input until resumed and keeps the processor reusable', () => {
    const mic = microphone(4);
    mic.accept(0, 0.5);
    mic.pause();
    assert.equal(mic.accept(1, 1), true);
    mic.resume();
    mic.accept(-0.5, -1);
    mic.stop();
    assert.deepEqual(mic.messages.map(value => typeof value === 'string' ? value : pcm(value)),
        [[0, 16384], 'flushed', 'resumed', [-16384, -32768], 'flushed']);
});
