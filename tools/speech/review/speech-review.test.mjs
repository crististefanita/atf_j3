import test from 'node:test';
import assert from 'node:assert/strict';
import {mkdtemp, mkdir, writeFile, rm} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import {SpeechSources} from './speech-sources.mjs';
import {reviewSpeech, reviewChanges} from './speech-review.mjs';

async function fixture(t) {
    const root = await mkdtemp(join(tmpdir(), 'speech-review-test-'));
    t.after(() => rm(root, {recursive:true, force:true}));
    await mkdir(join(root,'docs'));
    await writeFile(join(root,'README.md'),'# Speech Lab\n');
    for (const file of ['Interfaces','Caption_Corpus','Testing','Usage','Architecture','Rag_Review']) {
        await writeFile(join(root,'docs','ATF_Speech_'+file+'.md'), '# Documentation\n');
    }
    const contract = join(root,'docs','ATF_Speech_Interfaces.md');
    await writeFile(contract,'# Microphone\r\nCaptură hardware și confirmare PCM.\r\n');
    return {contract, root, sources:await SpeechSources.at(root)};
}

test('retrieves and verifies original lines before returning their exact text', async t => {
    const {sources} = await fixture(t);
    const result = await reviewSpeech(sources,'captura hardware confirmare');
    assert.equal(result.disposition,'GROUNDED_EXCERPTS');
    assert.equal(result.citations.length,1);
    const [citation] = result.citations;
    assert.equal(citation.path,'docs/ATF_Speech_Interfaces.md');
    assert.deepEqual([citation.firstLine,citation.lastLine],[1,2]);
    assert.match(citation.sha256,/^[a-f0-9]{64}$/u);
    assert.equal(result.answer[0].excerpt,'# Microphone\nCaptură hardware și confirmare PCM.');
});

test('refuses drift before returning an answer', async t => {
    const {sources,contract} = await fixture(t);
    const racing = {
        async retrieve(query) {
            const citations = await sources.retrieve(query);
            await writeFile(contract,'# Microphone\nChanged evidence.');
            return citations;
        },
        verify: citations => sources.verify(citations),
    };
    await assert.rejects(reviewSpeech(racing,'captura hardware'), /REVIEW_CITATION/u);
});

test('abstains without validating irrelevant sources and rejects unknown paths', async t => {
    const {sources} = await fixture(t);
    const adapter = {retrieve:query=>sources.retrieve(query),verify:()=>assert.fail('Verification is unreachable')};
    assert.deepEqual(await reviewSpeech(adapter,'orbital astrophysics'),{
        citations:[], disposition:'INSUFFICIENT_SOURCE', answer:[],
    });
    await assert.rejects(sources.read('../private.md'), /REVIEW_SOURCE/u);
    await assert.rejects(sources.read('constructor'), /REVIEW_SOURCE/u);
    await assert.rejects(sources.retrieve('a'.repeat(201)), /REVIEW_QUERY/u);
});

test('rejects altered excerpt and line range for a valid digest', async t => {
    const {sources} = await fixture(t);
    const [citation] = await sources.retrieve('captura hardware');
    await assert.rejects(sources.verify([{...citation,excerpt:'Wrong text'}]), /REVIEW_CITATION/u);
    await assert.rejects(sources.verify([{...citation,lastLine:3}]), /REVIEW_CITATION/u);
});


test('selects Web and Android evidence, exposes uncovered paths and deduplicates routes', async t => {
    const {sources, root} = await fixture(t);
    await writeFile(join(root,'docs','ATF_Speech_Testing.md'), '# Tests\n<a id="impact-stop-and-clear"></a>\n### Stop and Clear text checks\n<a id="impact-web-interruptions"></a>\n## Web interruptions\n');
    await writeFile(join(root,'docs','ATF_Speech_Interfaces.md'), '# Interfaces\n<a id="impact-android-install"></a>\n## Aplicația Android\n');
    const paths = ['android/app/src/main/AndroidManifest.xml', 'atf-speech/src/main/resources/speech-web/microphone.mjs',
        'pom.xml', 'android/app/build.gradle'];
    const result = await reviewChanges(sources, paths);
    assert.deepEqual(result.covered, [paths[0], paths[1], paths[3]]);
    assert.deepEqual(result.needsReview, ['pom.xml']);
    assert.deepEqual(result.citations.map(citation => citation.firstLine), [3,3,5]);
    assert.deepEqual(result.answer.map(citation => citation.check), ['Proba APK pe emulator sau telefon','browser-clear-sanity.cjs','browser-microphone-sanity.cjs']);
});

test('rejects a missing or ambiguous route anchor and invalid paths', async t => {
    const {sources, root} = await fixture(t);
    const android = ['android/app/build.gradle'];
    await assert.rejects(reviewChanges(sources, android), /REVIEW_ROUTE/u);
    await writeFile(join(root,'docs','ATF_Speech_Interfaces.md'), '<a id="impact-android-install"></a>\n## First\n<a id="impact-android-install"></a>\n## Second\n');
    await assert.rejects(reviewChanges(sources, android), /REVIEW_ROUTE/u);

    await writeFile(join(root,'docs','ATF_Speech_Interfaces.md'),
        '~~~markdown\n<a id="impact-android-install"></a>\n## Example\n~~~\n');
    await assert.rejects(reviewChanges(sources, android), /REVIEW_ROUTE/u);
    await writeFile(join(root,'docs','ATF_Speech_Interfaces.md'),
        '<a id="impact-android-install"></a>\nUnbound paragraph.\n## Unrelated heading\n');
    await assert.rejects(reviewChanges(sources, android), /REVIEW_ROUTE/u);
    await assert.rejects(reviewChanges(sources, ['android/../README.md']), /REVIEW_CHANGE/u);
    const result = await reviewChanges(sources, ['pom.xml']);
    assert.equal(result.disposition, 'INSUFFICIENT_SOURCE');
    assert.deepEqual(result.needsReview, ['pom.xml']);
});

const documentationRoot = process.env.ATF_SPEECH_REVIEW_ROOT;
test('resolves all six impact routes against the selected edition', {
    skip: !documentationRoot && 'Set ATF_SPEECH_REVIEW_ROOT to an edition checkout',
}, async () => {
    const sources = await SpeechSources.at(documentationRoot);
    const routes = {
        'atf-speech/src/main/resources/speech-web/microphone.mjs': 'docs/execution/ATF_Speech_Testing.md',
        'atf-speech/src/main/java/atf/speech/quality/WordErrorRate.java': 'docs/execution/ATF_Speech_Testing.md',
        'atf-test-speech/src/test/resources/captions/TOS-en.srt': 'docs/execution/ATF_Speech_Testing.md',
        'android/app/src/main/AndroidManifest.xml': 'docs/architecture/ATF_Speech_Interfaces.md',
        'tools/speech/review/speech-sources.mjs': 'docs/assessment/ATF_Speech_Rag_Review.md',
    };
    const result = await reviewChanges(sources, [...Object.keys(routes), 'pom.xml']);
    assert.equal(result.disposition, 'GROUNDED_EXCERPTS');
    assert.deepEqual(result.covered, Object.keys(routes));
    assert.deepEqual(result.needsReview, ['pom.xml']);
    assert.deepEqual(result.citations.map(citation => citation.path), [
        ...Array(4).fill('docs/execution/ATF_Speech_Testing.md'),
        'docs/architecture/ATF_Speech_Interfaces.md',
        'docs/assessment/ATF_Speech_Rag_Review.md',
    ]);
    assert.ok(result.citations.every(citation => /^#{2,3} \S/u.test(citation.excerpt)));
    await sources.verify(result.citations);
});
