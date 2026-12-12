import test from 'node:test';
import assert from 'node:assert/strict';
import {distance, verifyCapturedFrames} from './wasm-evidence.cjs';

test('strict WER retains punctuation and matches Java whitespace boundaries', () => {
    assert.deepEqual(distance('  CAFE\u0301.\r\nNext   word. ', 'Café.\tNext word.'),
        {distance: 0, words: 3, ratio: 0});
    assert.equal(distance('Leave now.', 'Leave now').ratio, .5);
    assert.deepEqual(distance('two\u00a0words', 'two words'), {distance: 2, words: 1, ratio: 2});
    assert.equal(distance('\u00a0word', 'word').ratio, 1);
    assert.equal(distance('\u2003word\u2003', 'word').ratio, 0);
});

test('one final short PCM frame is valid when position, length and ack agree', () => {
    verifyCapturedFrames([{offset: 0, samples: 2560}, {offset: 2560, samples: 137}], 2697, 2697);
});

test('matching totals do not mask a PCM gap, overlap or replay', () => {
    for (const offset of [0, 2559, 2561]) {
        assert.throws(() => verifyCapturedFrames([{offset: 0, samples: 2560},
            {offset, samples: 137}], 2697, 2697), /offset at frame 2/u);
    }
});

test('PCM frame lengths, actual byte total and final acknowledgement are independent checks', () => {
    assert.throws(() => verifyCapturedFrames([{offset: 0, samples: 0}], 0, 0), /frame length/u);
    assert.throws(() => verifyCapturedFrames([{offset: 0, samples: 7}], 8, 8), /exactly the listed frames/u);
    assert.throws(() => verifyCapturedFrames([{offset: 0, samples: 7}], 7, 6), /must be acknowledged/u);
});
