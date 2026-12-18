const TESTING = 'docs/execution/ATF_Speech_Testing.md';
const INTERFACES = 'docs/architecture/ATF_Speech_Interfaces.md';
const RAG = 'docs/assessment/ATF_Speech_Rag_Review.md';

const routes = Object.freeze([
    {prefix:'atf-speech/src/main/resources/speech-web/microphone.mjs', document:TESTING,
        anchor:'impact-stop-and-clear', check:'browser-clear-sanity.cjs'},
    {prefix:'atf-speech/src/main/resources/speech-web/', document:TESTING,
        anchor:'impact-web-interruptions', check:'browser-microphone-sanity.cjs'},
    {prefix:'atf-speech/src/main/java/atf/speech/quality/', document:TESTING,
        anchor:'impact-real-inference', check:'WordErrorRateOracleTest'},
    {prefix:'atf-test-speech/src/test/resources/captions/', document:TESTING,
        anchor:'impact-caption-corpus', check:'CaptionReferenceComponentTest'},
    {prefix:'android/', document:INTERFACES, anchor:'impact-android-install', check:'Proba APK pe emulator sau telefon'},
    {prefix:'tools/speech/review/', document:RAG, anchor:'impact-rag-checks', check:'SpeechReviewComponentTest'},
]);

export function selectImpact(paths) {
    if (!Array.isArray(paths) || !paths.length || paths.length > 64) {
        throw new Error('REVIEW_CHANGE: Supply between one and 64 paths.');
    }
    const covered = [], needsReview = [], selected = new Set();
    for (const input of new Set(paths)) {
        if (typeof input !== 'string' || input.length > 240
                || !/^[\p{L}\p{N}_. -]+(?:\/[\p{L}\p{N}_. -]+)*$/u.test(input)
                || input.split('/').some(part => part === '.' || part === '..')) {
            throw new Error('REVIEW_CHANGE: Supply repository-relative paths with forward slashes.');
        }
        const matches = routes.filter(({prefix}) => prefix.endsWith('/') ? input.startsWith(prefix) : input === prefix);
        (matches.length ? covered : needsReview).push(input);
        for (const match of matches) selected.add(match);
    }
    return {covered, needsReview, routes:[...selected]};
}
