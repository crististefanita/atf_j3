const lexical = value => value.normalize('NFC').toLocaleLowerCase('en')
    .replace(/[^\p{L}\p{N}\s]/gu, '').trim().replace(/\s+/gu, ' ');
const quantities = value => [...value.matchAll(/[+\-−]?\s*\p{Sc}?\s*\d+(?:[.,:/-]\d+)*(?:\s*(?:%|\p{Sc}))?/gu)]
    .map(match => match[0].replace(/\s/gu, ''));

// Deterministic presentation only. References and acoustic quality never enter this policy.
export function formatSpeechText(raw, {complete = false, language = 'en'} = {}) {
    if (typeof raw !== 'string' || !['en', 'ro'].includes(language)) throw new Error('MIC_PROTOCOL');
    let text = raw.trim();
    if (!text) return '';
    if (/\p{L}/u.test(text) && text === text.toLocaleUpperCase(language)) text = text.toLocaleLowerCase(language);
    if (language === 'en') text = text.replace(/(?<![\p{L}\p{N}_])i(?![\p{L}\p{N}_])/gu, 'I');
    text = text.replace(/(^|[.!?]\s+|\n)[\s"'“«(]*\p{L}/gu, start => {
        const letter = [...start].at(-1);
        const upper = letter.toLocaleUpperCase(language);
        return lexical(letter) === lexical(upper) ? start.slice(0, -letter.length) + upper : start;
    });
    const terminal = /(?:\.{3}|[.!?…])["'”»\])]*$/u.test(text);
    const continuation = /[,;:—–]["'”»\])]*$/u.test(text);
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
        const parts = this.segments.map(segment => formatSpeechText(segment, {complete: true, language: this.language}));
        if (raw.trim()) parts.push(formatSpeechText(raw, {complete: final, language: this.language}));
        return {raw: [...this.segments, raw].filter(Boolean).join('\n'), text: parts.join('\n')};
    }
}
