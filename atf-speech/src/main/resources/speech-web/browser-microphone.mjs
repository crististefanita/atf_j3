export class BrowserMicrophone {
    constructor(progress, worker = new Worker(new URL('./sherpa-worker.js', import.meta.url))) {
        this.worker = worker;
        this.pending = new Map();
        this.sequence = 0;
        this.ready = new Promise((resolve, reject) => { this.loaded = resolve; this.failed = reject; });
        this.worker.onmessage = ({data}) => {
            if (data.progress !== undefined) return progress(data.progress);
            if (data.fatal) return this.close(new Error('PROCESS_START'));
            if (data.ready) return this.loaded();
            const call = this.pending.get(data.request);
            if (!call) return;
            call.complete(data.error ? new Error(data.error) : null, data.value);
        };
        this.worker.onerror = () => this.close(new Error('PROCESS_START'));
    }

    // An opened stream must yield its id even if the page cancels while it opens, so it can be freed.
    start(options) { return this.call('start', {...options, signal: undefined}); }
    accept(options) { return this.call('accept', options); }
    finish(options) { return this.call('finish', options); }
    cancel(options) {
        if (options.id && !this.closed) void this.call('cancel', options).catch(() => {});
    }

    call(method, {id, offset, pcm, signal, sampleRate} = {}) {
        if (this.closed) return Promise.reject(new Error('PROCESS_START'));
        return new Promise((resolve, reject) => {
            const request = ++this.sequence;
            const abort = () => complete(signal.reason ?? new DOMException('Aborted', 'AbortError'));
            const complete = (error, value) => {
                clearTimeout(timer);
                signal?.removeEventListener('abort', abort);
                this.pending.delete(request);
                error ? reject(error) : resolve(value);
            };
            const timer = setTimeout(() => this.close(new Error('TIMEOUT')), method === 'start' ? 30000 : 5000);
            this.pending.set(request, {complete});
            signal?.addEventListener('abort', abort, {once: true});
            if (signal?.aborted) { abort(); return; }
            try { this.worker.postMessage({request, method, id, offset, pcm, sampleRate}, pcm ? [pcm] : []); }
            catch (error) { complete(error); }
        });
    }

    close(error = new Error('MIC_SESSION')) {
        if (this.closed) return;
        this.closed = true;
        this.worker.terminate();
        this.failed(error);
        for (const call of this.pending.values()) call.complete(error);
    }
}
