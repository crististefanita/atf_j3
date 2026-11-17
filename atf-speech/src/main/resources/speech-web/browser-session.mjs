import {SpeechText} from './speech-text.mjs';

// A browser adapter around the official decoder; PCM positions exclude decoder padding.
export class BrowserSpeechSession {
    constructor(recognizer, sampleRate = 16000) {
        if (!Number.isInteger(sampleRate) || sampleRate < 8000 || sampleRate > 96000) throw new Error('MIC_PROTOCOL');
        this.sampleRate = sampleRate;
        this.frameSamples = Math.floor(sampleRate * .16);
        this.recognizer = recognizer;
        this.stream = recognizer.createStream();
        this.received = 0;
        this.frames = 0;
        this.previous = '';
        this.text = new SpeechText();
        try {
            this.stream.acceptWaveform(sampleRate, new Float32Array(Math.round(sampleRate * .5)));
            this.decode();
        } catch (error) { this.cancel(); throw error; }
    }

    require(offset) {
        if (!this.stream) throw new Error('MIC_SESSION');
        if (!Number.isSafeInteger(offset) || offset !== this.received) throw new Error('MIC_OFFSET');
    }

    accept(offset, pcm) {
        this.require(offset);
        if (!(pcm instanceof ArrayBuffer) || !pcm.byteLength || pcm.byteLength % 2 || pcm.byteLength > this.frameSamples * 2) {
            throw new Error('MIC_FRAME');
        }
        const count = pcm.byteLength / 2;
        if (this.received + count > this.sampleRate * 1800 || this.frames >= 20000) {
            this.cancel();
            throw new Error('OUTPUT_LIMIT');
        }
        const view = new DataView(pcm);
        const samples = Float32Array.from({length: count}, (_, i) => view.getInt16(i * 2, true) / 32768);
        this.stream.acceptWaveform(this.sampleRate, samples);
        this.received += count;
        this.frames++;
        this.decode();
        return this.reply('PARTIAL');
    }

    finish(offset) {
        this.require(offset);
        if (!this.received) { this.cancel(); throw new Error('MIC_NO_AUDIO'); }
        try {
            this.stream.acceptWaveform(this.sampleRate, new Float32Array(Math.round(this.sampleRate * .8)));
            this.stream.inputFinished();
            this.decode();
            return this.reply('FINAL');
        } finally { this.cancel(); }
    }

    decode() {
        while (this.recognizer.isReady(this.stream)) this.recognizer.decode(this.stream);
    }

    reply(kind) {
        const raw = this.recognizer.getResult(this.stream).text;
        if (typeof raw !== 'string') { this.cancel(); throw new Error('MIC_PROTOCOL'); }
        const endpoint = kind === 'PARTIAL' && this.recognizer.isEndpoint(this.stream);
        const rendered = this.text.render(raw, kind === 'FINAL' || endpoint);
        const text = rendered.text;
        if (text.length > 65536 || rendered.raw.length > 65536) {
            this.cancel();
            throw new Error('OUTPUT_LIMIT');
        }
        const value = {schemaVersion: 1, kind, processedSamples: this.received};
        if (kind === 'FINAL') value.rawText = rendered.raw;
        if (text !== this.previous) {
            let keep = 0;
            while (keep < text.length && keep < this.previous.length && text[keep] === this.previous[keep]) keep++;
            if (keep && /[\uD800-\uDBFF]/.test(text[keep - 1])) keep--;
            value.patch = {keep, tail: text.slice(keep)};
            this.previous = text;
        }
        if (endpoint) {
            this.text.commit(raw);
            this.recognizer.reset(this.stream);
        }
        return value;
    }

    cancel() {
        this.stream?.free();
        this.stream = undefined;
    }
}
