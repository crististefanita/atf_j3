import {createHash} from 'node:crypto';
import {open, realpath} from 'node:fs/promises';
import {join, resolve} from 'node:path';
import {selectImpact} from './speech-impact.mjs';

const MAX_SOURCE_BYTES = 262144;
const SOURCES = Object.freeze([
    'README.md',
    'docs/architecture/ATF_Speech_Interfaces.md',
    'docs/audio/ATF_Speech_Caption_Corpus.md',
    'docs/architecture/ATF_Speech_Architecture.md',
    'docs/assessment/ATF_Speech_Rag_Review.md',
    'docs/execution/ATF_Speech_Testing.md',
    'docs/execution/ATF_Speech_Usage.md',
]);
const publishedPaths = Object.freeze({
    'docs/ATF_Speech_Rag_Review.md': 'docs/assessment/ATF_Speech_Rag_Review.md',
    'docs/ATF_Speech_Interfaces.md': 'docs/architecture/ATF_Speech_Interfaces.md',
    'docs/ATF_Speech_Architecture.md': 'docs/architecture/ATF_Speech_Architecture.md',
    'docs/ATF_Speech_Caption_Corpus.md': 'docs/audio/ATF_Speech_Caption_Corpus.md',
    'docs/ATF_Speech_Testing.md': 'docs/execution/ATF_Speech_Testing.md',
    'docs/ATF_Speech_Usage.md': 'docs/execution/ATF_Speech_Usage.md',
});
const common = new Set(['the', 'and', 'for', 'with', 'what', 'how', 'are', 'from', 'unde', 'care', 'este', 'pentru', 'din', 'cum']);
const digest = value => createHash('sha256').update(value).digest('hex');
const terms = value => value.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase().match(/[\p{L}\p{N}]+/gu) ?? [];
const sourceLines = text => text.replace(/\r\n?/gu, '\n').replace(/\n$/u, '').split('\n');

function anchoredHeading(lines, anchor, document) {
    const marker = '<a id="' + anchor + '"></a>';
    const positions = [];
    let fence;
    for (const [index, line] of lines.entries()) {
        const delimiter = /^ {0,3}(\u0060{3,}|~{3,})(.*)$/u.exec(line);
        if (fence) {
            if (delimiter && delimiter[1][0] === fence[0] && delimiter[1].length >= fence.length
                    && !delimiter[2].trim()) fence = undefined;
            continue;
        }
        if (delimiter) {
            fence = delimiter[1];
        } else if (line.trim() === marker) {
            positions.push(index);
        }
    }
    const heading = positions.length === 1
        ? lines.findIndex((line, index) => index > positions[0] && line.trim())
        : -1;
    if (heading < 0 || !/^ {0,3}#{1,6}\s+\S/u.test(lines[heading])) {
        throw new Error('REVIEW_ROUTE: Expected one heading after #' + anchor + ' in ' + document);
    }
    return heading;
}

export class SpeechSources {
    static async at(root) {
        return new SpeechSources(await realpath(root));
    }

    constructor(root) {
        this.root = root;
    }

    async read(source) {
        const alternate = Object.hasOwn(publishedPaths, source)
            ? publishedPaths[source]
            : Object.keys(publishedPaths).find(path => publishedPaths[path] === source);
        if (!SOURCES.includes(source) && !alternate) {
            throw new Error('REVIEW_SOURCE: Select a declared documentation source.');
        }
        let location = source;
        let file = resolve(join(this.root, location));
        let canonical;
        try {
            canonical = await realpath(file);
        } catch (error) {
            if (error.code !== 'ENOENT' || !alternate) throw error;
            location = alternate;
            file = resolve(join(this.root, location));
            canonical = await realpath(file);
        }
        if (canonical !== file) throw new Error('REVIEW_SOURCE: Use a canonical documentation path.');
        const stream = await open(file);
        try {
            const info = await stream.stat();
            if (!info.isFile() || info.size > MAX_SOURCE_BYTES) throw new Error('REVIEW_SOURCE: Invalid documentation size.');
            const bytes = Buffer.alloc(info.size + 1);
            let bytesRead = 0;
            while (bytesRead < bytes.length) {
                const read = await stream.read(bytes, bytesRead, bytes.length - bytesRead, bytesRead);
                if (read.bytesRead === 0) break;
                bytesRead += read.bytesRead;
            }
            if (bytesRead !== info.size) throw new Error('REVIEW_SOURCE: Documentation changed during read.');
            const content = bytes.subarray(0, bytesRead);
            return {location, sha256: digest(content), lines: sourceLines(new TextDecoder('utf-8', {fatal:true}).decode(content))};
        } finally {
            await stream.close();
        }
    }

    async retrieve(query) {
        if (typeof query !== 'string' || query.length > 200) throw new Error('REVIEW_QUERY: Use at most 200 characters.');
        const wanted = [...new Set(terms(query).filter(term => term.length >= 3 && !common.has(term)))];
        if (!wanted.length) throw new Error('REVIEW_QUERY: Enter a focused question.');
        const citations = [];
        for (const source of SOURCES.filter(path => path !== 'docs/assessment/ATF_Speech_Rag_Review.md')) {
            const {location, sha256, lines} = await this.read(source);
            for (let first = 0; first < lines.length; first += 12) {
                const end = Math.min(first + 16, lines.length);
                const excerpt = lines.slice(first, end).join('\n');
                const available = new Set(terms(excerpt));
                const score = wanted.filter(term => available.has(term)).length;
                if (score >= Math.min(2, wanted.length)) {
                    citations.push({path:location, sha256, firstLine:first + 1, lastLine:end, excerpt, score});
                }
            }
        }
        return citations.sort((a,b) => b.score - a.score || a.path.localeCompare(b.path, 'en') || a.firstLine - b.firstLine).slice(0, 3);
    }

    async selectChanges(paths) {
        const impact = selectImpact(paths);
        const citations = [];
        const snapshots = new Map();
        for (const {document, anchor, check} of impact.routes) {
            if (!snapshots.has(document)) snapshots.set(document, await this.read(document));
            const {location, sha256, lines} = snapshots.get(document);
            const index = anchoredHeading(lines, anchor, location);
            citations.push({path:location, sha256, firstLine:index + 1, lastLine:index + 1, excerpt:lines[index], check});
        }
        return {citations, covered:impact.covered, needsReview:impact.needsReview};
    }

    async verify(citations) {
        for (const citation of citations) {
            const {path, sha256, firstLine, lastLine, excerpt} = citation;
            if (!Number.isSafeInteger(firstLine) || !Number.isSafeInteger(lastLine) || firstLine < 1 || lastLine < firstLine || lastLine - firstLine > 15) {
                throw new Error('REVIEW_CITATION: Invalid source line range.');
            }
            const current = await this.read(path);
            if (current.sha256 !== sha256 || lastLine > current.lines.length
                    || current.lines.slice(firstLine - 1, lastLine).join('\n') !== excerpt) {
                throw new Error('REVIEW_CITATION: Source changed or excerpt differs. Run retrieval again.');
            }
        }
    }
}
