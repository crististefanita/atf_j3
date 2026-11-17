class SpeechPcm extends AudioWorkletProcessor {
    constructor({processorOptions}) {
        super();
        this.frameBytes = processorOptions.frameSamples * 2;
        this.pcm = new ArrayBuffer(this.frameBytes);
        this.view = new DataView(this.pcm);
        this.bytes = 0;
        this.closed = false;
        this.port.onmessage = ({data}) => {
            if (data !== 'stop' || this.closed) return;
            this.closed = true;
            if (this.bytes) this.send();
            this.port.postMessage('flushed');
        };
    }

    send() {
        const pcm = this.bytes === this.pcm.byteLength ? this.pcm : this.pcm.slice(0, this.bytes);
        this.port.postMessage(pcm, [pcm]);
        this.pcm = new ArrayBuffer(this.frameBytes);
        this.view = new DataView(this.pcm);
        this.bytes = 0;
    }

    process(inputs) {
        const channel = inputs[0]?.[0];
        if (this.closed) return false;
        if (!channel) return true;
        for (const sample of channel) {
            const value = Math.max(-1, Math.min(1, sample));
            this.view.setInt16(this.bytes, Math.round(value * (value < 0 ? 32768 : 32767)), true);
            this.bytes += 2;
            if (this.bytes === this.pcm.byteLength) this.send();
        }
        return true;
    }
}

registerProcessor('speech-pcm', SpeechPcm);
