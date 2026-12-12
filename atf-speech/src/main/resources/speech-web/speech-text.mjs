const lexical = value => value.normalize('NFC').toLocaleLowerCase('en')
    .replace(/[^\p{L}\p{N}\s]/gu, '').trim().replace(/\s+/gu, ' ');
const quantities = value => [...value.matchAll(/[+\-−]?\s*\p{Sc}?\s*\d+(?:[.,:/-]\d+)*(?:\s*(?:%|\p{Sc}))?/gu)]
    .map(match => match[0].replace(/\s/gu, ''));
const continuationMark = /(?:\.{3}|…|[,;:—–-])["'”»\])]*$/u;

// Deterministic presentation only. References and acoustic quality never enter this policy.
export function formatSpeechText(raw, {complete = false, language = 'en', sentenceStart = true} = {}) {
    if (typeof raw !== 'string' || !['en', 'ro'].includes(language)) throw new Error('MIC_PROTOCOL');
    let text = raw.trim();
    if (!text) return '';
    if (/\p{L}/u.test(text) && text === text.toLocaleUpperCase(language)) text = text.toLocaleLowerCase(language);
    if (language === 'en') text = text.replace(/(?<![\p{L}\p{N}_])i(?![\p{L}\p{N}_])/gu, 'I');
    const boundary = sentenceStart
        ? /(^|(?<!\.)[!?]\s+|(?<!\.)\.(?!\.)\s+|\n)[\s"'“«(]*\p{L}/gu
        : /((?<!\.)[!?]\s+|(?<!\.)\.(?!\.)\s+|\n)[\s"'“«(]*\p{L}/gu;
    text = text.replace(boundary, start => {
        const letter = [...start].at(-1);
        const upper = letter.toLocaleUpperCase(language);
        return lexical(letter) === lexical(upper) ? start.slice(0, -letter.length) + upper : start;
    });
    const terminal = /(?:\.{3}|[.!?…])["'”»\])]*$/u.test(text);
    const continuation = continuationMark.test(text);
    if (complete && !terminal && !continuation) text += '.';
    if (lexical(text) !== lexical(raw) || JSON.stringify(quantities(text)) !== JSON.stringify(quantities(raw))) {
        throw new Error('MIC_PROTOCOL');
    }
    return text;
}

export class SpeechText {
    constructor(language = 'en') { this.language = language; this.segments = []; }

    commit(raw) {
        if (raw.trim()) this.segments.push(raw);
    }

    render(raw, final = false) {
        const fragments = this.segments.map(value => ({value, complete: true}));
        if (raw.trim()) fragments.push({value: raw, complete: final});
        let text = '';
        let previous;
        for (const fragment of fragments) {
            const continues = previous !== undefined && continuationMark.test(previous.trimEnd());
            const formatted = formatSpeechText(fragment.value, {
                complete: fragment.complete,
                language: this.language,
                sentenceStart: !continues,
            });
            if (formatted) text += (previous === undefined ? '' : continues ? ' ' : '\n') + formatted;
            previous = fragment.value;
        }
        return {raw: [...this.segments, raw].filter(Boolean).join('\n'), text};
    }
}
