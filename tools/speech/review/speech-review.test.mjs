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
    await writeFile(join(root,'docs','ATF_Speech_Testing.md'), '# Tests\n### Verificarea pentru Stop și Clear text\n## Dialog live ritmat și întreruperi Web\n');
    await writeFile(join(root,'docs','ATF_Speech_Interfaces.md'), '# Interfaces\n## Aplicația Android\n');
    const paths = ['android/app/src/main/AndroidManifest.xml', 'atf-speech/src/main/resources/speech-web/microphone.mjs',
        'pom.xml', 'android/app/build.gradle'];
    const result = await reviewChanges(sources, paths);
    assert.deepEqual(result.covered, [paths[0], paths[1], paths[3]]);
    assert.deepEqual(result.needsReview, ['pom.xml']);
    assert.deepEqual(result.citations.map(citation => citation.firstLine), [2,2,3]);
    assert.deepEqual(result.answer.map(citation => citation.check), ['Proba APK pe emulator sau telefon','browser-clear-sanity.cjs','browser-microphone-sanity.cjs']);
});

test('rejects a missing or ambiguous route heading and invalid paths', async t => {
    const {sources, root} = await fixture(t);
    const android = ['android/app/build.gradle'];
    await assert.rejects(reviewChanges(sources, android), /REVIEW_ROUTE/u);
    await writeFile(join(root,'docs','ATF_Speech_Interfaces.md'), '## Aplicația Android\n## Aplicația Android\n');
    await assert.rejects(reviewChanges(sources, android), /REVIEW_ROUTE/u);
    await assert.rejects(reviewChanges(sources, ['android/../README.md']), /REVIEW_CHANGE/u);
    const result = await reviewChanges(sources, ['pom.xml']);
    assert.equal(result.disposition, 'INSUFFICIENT_SOURCE');
    assert.deepEqual(result.needsReview, ['pom.xml']);
});
