import assert from 'node:assert/strict';
import test from 'node:test';
import {formatSpeechText, SpeechText} from '../../../../atf-speech/src/main/resources/speech-web/speech-text.mjs';

test('uses sentence case for uniform model capitals and preserves mixed-case names', () => {
    assert.equal(formatSpeechText('PLEASE OPEN THE BLUE FOLDER'), 'Please open the blue folder');
    assert.equal(formatSpeechText('Please call Cristi at OpenAI'), 'Please call Cristi at OpenAI');
    assert.equal(formatSpeechText("I THINK I'M READY"), "I think I'm ready");
});

test('finishes only a completed non-empty sentence and retains existing final punctuation', () => {
    assert.equal(formatSpeechText('HELLO'), 'Hello');
    assert.equal(formatSpeechText('HELLO', {complete: true}), 'Hello.');
    assert.equal(formatSpeechText('WHY?', {complete: true}), 'Why?');
    assert.equal(formatSpeechText('   ', {complete: true}), '');
});

test('keeps ellipses and continuation marks instead of adding a contradictory full stop', () => {
    for (const [raw, expected] of [
        ['I AM NOT SURE…', 'I am not sure…'],
        ['I AM NOT SURE...', 'I am not sure...'],
        ['WE CAN PAUSE,', 'We can pause,'],
        ['WE CAN CONTINUE;', 'We can continue;'],
        ['THE QUESTION IS:', 'The question is:'],
        ['AND THEN—', 'And then—'],
    ]) assert.equal(formatSpeechText(raw, {complete: true}), expected);
    assert.equal(formatSpeechText('THE ANSWER IS CLEAR', {complete: true}), 'The answer is clear.');
});

test('preserves Romanian diacritics and numeric values without a model or reference', () => {
    assert.equal(formatSpeechText('ASTĂZI ÎNCEPE O NOUĂ ZI', {language: 'ro', complete: true}), 'Astăzi începe o nouă zi.');
    assert.equal(formatSpeechText('SUMA ESTE -3.50 € ȘI ORA 12:30', {language: 'ro', complete: true}), 'Suma este -3.50 € și ora 12:30.');
    assert.equal(formatSpeechText('21.11.2026 ȘI 25%', {language: 'ro', complete: true}), '21.11.2026 și 25%.');
});

test('keeps committed sentences, full text beyond the report preview and corrected partials', () => {
    const text = new SpeechText();
    text.commit('A sentence. '.repeat(40));
    const result = text.render('SECOND SENTENCE', true);
    assert.equal(result.raw, 'A sentence. '.repeat(40) + '\nSECOND SENTENCE');
    assert.ok(result.text.length > 240);
    assert.ok(result.text.endsWith('\nSecond sentence.'));
    assert.equal(text.render('SECOND SENTENCE REVISED').text.endsWith('Second sentence revised'), true);
});

test('retains uncertainty punctuation across completed endpoint segments', () => {
    const text = new SpeechText();
    text.commit('I MAY BE WRONG…');
    text.commit('WE CAN WAIT,');
    assert.equal(text.render('', true).text, 'I may be wrong…\nWe can wait,');
});
