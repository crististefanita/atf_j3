const assert = require('node:assert/strict');

// Java Character.isWhitespace at the edges, then Java's default ASCII \\s+ inside.
const edgeWhitespace = /^[\t-\r\u001c-\u0020\u1680\u2000-\u2006\u2008-\u200a\u2028\u2029\u205f\u3000]+|[\t-\r\u001c-\u0020\u1680\u2000-\u2006\u2008-\u200a\u2028\u2029\u205f\u3000]+$/gu;

function words(text) {
    const value = text.normalize('NFC').toLowerCase().replace(edgeWhitespace, '');
    return value ? value.split(/[\t-\r ]+/u) : [];
}

function distance(reference, actual) {
    const expected = words(reference), observed = words(actual);
    let previous = Array.from({length: observed.length + 1}, (_, i) => i);
    expected.forEach((word, i) => {
        const next = [i + 1];
        observed.forEach((other, j) => {
            next[j + 1] = Math.min(next[j] + 1, previous[j + 1] + 1, previous[j] + (word !== other));
        });
        previous = next;
    });
    const edits = previous.at(-1);
    return {distance: edits, words: expected.length, ratio: expected.length ? edits / expected.length : observed.length ? Infinity : 0};
}

function verifyCapturedFrames(frames, samples, acknowledged) {
    let next = 0;
    for (const [index, frame] of frames.entries()) {
        assert.equal(frame.offset, next, 'Unexpected PCM offset at frame ' + (index + 1));
        assert.ok(Number.isSafeInteger(frame.samples) && frame.samples > 0, 'Invalid PCM frame length');
        next += frame.samples;
    }
    assert.equal(next, samples, 'PCM bytes must cover exactly the listed frames');
    assert.equal(acknowledged, samples, 'Every captured sample must be acknowledged');
}

module.exports = {distance, verifyCapturedFrames};
