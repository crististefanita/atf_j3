// The official Sherpa WASM binary and ONNX assets are supplied by the pinned build.
let session;
let sessionId;
let recognizer;
let Session;
self.Module = {
    locateFile: path => new URL('./vendor/' + path, self.location.href).href,
    setStatus: value => {
        const match = /Downloading data\.\.\. \((\d+)\/(\d+)\)/.exec(value);
        if (match) self.postMessage({progress: Math.min(100, Math.floor(Number(match[1]) * 100 / Number(match[2])))});
    },
    print: () => {},
    printErr: value => console.warn(value),
    onAbort: () => self.postMessage({fatal: 'PROCESS_START'}),
    onRuntimeInitialized: async () => {
        try {
            ({BrowserSpeechSession: Session} = await import('./browser-session.mjs'));
            recognizer = createOnlineRecognizer(Module, {
                featConfig: {sampleRate: 16000, featureDim: 80},
                modelConfig: {transducer: {encoder: './encoder.onnx', decoder: './decoder.onnx', joiner: './joiner.onnx'},
                    tokens: './tokens.txt', numThreads: 1, provider: 'cpu', debug: 0, modelType: 'zipformer'},
                decodingMethod: 'greedy_search', maxActivePaths: 1, enableEndpoint: 0,
                rule1MinTrailingSilence: 2.4, rule2MinTrailingSilence: 1.2, rule3MinUtteranceLength: 20,
                hotwordsFile: '', hotwordsScore: 1.5, ctcFstDecoderConfig: {graph: '', maxActive: 3000},
                ruleFsts: '', ruleFars: '',
            });
            if (!recognizer.handle) throw new Error('PROCESS_START');
            self.postMessage({ready: true});
        } catch (error) { self.postMessage({fatal: error.message}); }
    },
};

self.onmessage = ({data}) => {
    const {request, method, id, offset, pcm, sampleRate} = data;
    try {
        if (!recognizer) throw new Error('PROCESS_START');
        let value;
        if (method === 'start') {
            if (session) throw new Error('MIC_BUSY');
            session = new Session(recognizer, sampleRate);
            sessionId = crypto.randomUUID();
            value = {schemaVersion: 1, id: sessionId, sampleRate: session.sampleRate, frameSamples: session.frameSamples};
        } else {
            if (!session || id !== sessionId) throw new Error('MIC_SESSION');
            if (method === 'accept') value = session.accept(offset, pcm);
            else if (method === 'finish') {
                try { value = session.finish(offset); }
                finally { session = undefined; sessionId = undefined; }
            } else if (method === 'cancel') {
                session.cancel(); session = undefined; sessionId = undefined;
                value = {};
            } else throw new Error('MIC_PROTOCOL');
        }
        self.postMessage({request, value});
    } catch (error) { self.postMessage({request, error: error.message}); }
};

importScripts('./vendor/sherpa-onnx-asr.js', './vendor/sherpa-onnx-wasm-main-asr.js');
