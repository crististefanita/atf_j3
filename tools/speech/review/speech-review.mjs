import {resolve} from 'node:path';
import {pathToFileURL} from 'node:url';
import {parseArgs} from 'node:util';
import {SpeechSources} from './speech-sources.mjs';

export function reviewSpeech(sources, query) {
    return runReview(sources, async () => ({citations: await sources.retrieve(query)}));
}

export function reviewChanges(sources, paths) {
    return runReview(sources, () => sources.selectChanges(paths));
}

async function runReview(sources, retrieve) {
    process.env.LANGSMITH_TRACING = 'false';
    process.env.LANGCHAIN_TRACING_V2 = 'false';
    process.env.LANGSMITH_TRACING_V2 = 'false';
    const {Annotation, StateGraph, START, END} = await import('@langchain/langgraph');
    const state = Annotation.Root({citations: Annotation(), answer: Annotation(), disposition: Annotation(), covered: Annotation(), needsReview: Annotation()});
    const graph = new StateGraph(state)
        .addNode('retrieve', retrieve)
        .addNode('verify', async ({citations}) => { await sources.verify(citations); return {}; })
        .addNode('publish', ({citations}) => ({
            disposition: 'GROUNDED_EXCERPTS',
            answer: citations.map(({excerpt, path, firstLine, lastLine, check}) => ({excerpt, path, firstLine, lastLine, ...(check ? {check} : {})})),
        }))
        .addNode('abstain', () => ({disposition: 'INSUFFICIENT_SOURCE', answer: []}))
        .addEdge(START, 'retrieve')
        .addConditionalEdges('retrieve', ({citations}) => citations.length ? 'verify' : 'abstain', ['verify', 'abstain'])
        .addEdge('verify', 'publish')
        .addEdge('publish', END)
        .addEdge('abstain', END)
        .compile();
    return graph.invoke({});
}

async function main() {
    const {values} = parseArgs({options: {
        root: {type:'string'}, query: {type:'string'}, changed: {type:'string', multiple:true},
    }});
    if (!values.root || Boolean(values.query) === Boolean(values.changed)) {
        throw new Error('Usage: node speech-review.mjs --root CHECKOUT (--query QUESTION | --changed PATH [--changed PATH])');
    }
    const sources = await SpeechSources.at(values.root);
    const result = values.changed ? await reviewChanges(sources, values.changed) : await reviewSpeech(sources, values.query);
    console.log(JSON.stringify(result));
}

if (process.argv[1] && import.meta.url === pathToFileURL(resolve(process.argv[1])).href) {
    try { await main(); }
    catch (error) { console.error(error.message); process.exitCode = 1; }
}
