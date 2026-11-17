// Explicit local inference over the built production worker. No browser, microphone or network.
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const crypto = require('node:crypto');
const {pathToFileURL} = require('node:url');
const {Worker, isMainThread, parentPort, workerData} = require('node:worker_threads');

if (isMainThread) {
    const [site, wav, output] = process.argv.slice(2);
    if (!site || !wav || !output || process.argv.length !== 5) {
        throw new Error('Usage: node offline-wasm-sanity.cjs EXTERNAL_BUILT_SITE PCM16_MONO_16K_WAV NEW_EXTERNAL_OUTPUT');
    }
    fs.mkdirSync(output); // Fresh evidence only; never replace an earlier run.
    const worker = new Worker(__filename, {workerData: {site: path.resolve(site), wav: path.resolve(wav), output: path.resolve(output)}});
    let finished = false;
    let deadline;
    const arm = milliseconds => {
        clearTimeout(deadline);
        deadline = setTimeout(() => { console.error('Offline inference exceeded the original deadline'); process.exitCode = 1; worker.terminate(); }, milliseconds);
    };
    arm(30000);
    worker.on('message', message => {
        if (message.done) { finished = true; clearTimeout(deadline); console.log('OFFLINE_WASM_RECEIPT=' + path.join(output, 'result.json')); worker.terminate(); }
        else arm(5000);
    });
    worker.on('error', error => { clearTimeout(deadline); console.error(error); process.exitCode = 1; });
    worker.on('exit', () => { clearTimeout(deadline); if (!finished) process.exitCode = 1; });
} else {
    const {site, wav, output} = workerData;
    const sha = bytes => crypto.createHash('sha256').update(bytes).digest('hex');
    const manifest = JSON.parse(fs.readFileSync(path.join(site, 'manifest.json'), 'utf8'));
    if (!/^[a-f0-9]{64}$/.test(manifest.identity) || sha(JSON.stringify(manifest.entries)) !== manifest.identity) throw new Error('Invalid site identity');
    const runtime = path.join(site, 'runtime', manifest.identity);
    for (const [name, expected] of Object.entries(manifest.entries)) {
        if (!/^[a-zA-Z0-9./-]+$/.test(name) || name.includes('..') || sha(fs.readFileSync(path.join(runtime, name))) !== expected) throw new Error('Site asset hash mismatch');
    }
    const sourceWorker = path.join(runtime, 'sherpa-worker.js');
    const vendor = path.join(runtime, 'vendor');
    const bytes = fs.readFileSync(wav);
    if (bytes.toString('ascii', 0, 4) !== 'RIFF' || bytes.toString('ascii', 8, 12) !== 'WAVE' || bytes.readUInt32LE(4) + 8 !== bytes.length) throw new Error('Invalid WAV');
    let pcm, format;
    for (let at = 12; at + 8 <= bytes.length;) {
        const length = bytes.readUInt32LE(at + 4);
        if (at + 8 + length > bytes.length) throw new Error('Truncated WAV');
        const kind = bytes.toString('ascii', at, at + 4);
        if (kind === 'fmt ') { if (format || length < 16) throw new Error('Invalid format'); format = bytes.subarray(at + 8, at + 8 + length); }
        if (kind === 'data') { if (pcm) throw new Error('Repeated PCM'); pcm = bytes.subarray(at + 8, at + 8 + length); }
        at += 8 + length + length % 2;
    }
    if (!format || format.readUInt16LE(0) !== 1 || format.readUInt16LE(2) !== 1 || format.readUInt32LE(4) !== 16000
            || format.readUInt16LE(12) !== 2 || format.readUInt16LE(14) !== 16 || !pcm?.length || pcm.length % 2) throw new Error('Requires PCM16 mono 16 kHz');
    global.self = global; global.location = {href: pathToFileURL(sourceWorker).href};
    global.require = require; global.module = {exports: {}}; global.crypto = crypto.webcrypto;
    global.__dirname = vendor; global.__filename = path.join(vendor, 'sherpa-onnx-wasm-main-asr.js');
    let resolveReady, rejectReady;
    const ready = new Promise((resolve, reject) => { resolveReady = resolve; rejectReady = reject; });
    const replies = new Map();
    global.postMessage = data => { if (data.ready) resolveReady(); if (data.fatal) rejectReady(new Error(data.fatal)); if (data.request) replies.set(data.request, data); };
    global.importScripts = (...scripts) => {
        for (const script of scripts) {
            const filename = path.join(vendor, path.basename(script));
            if (filename.endsWith('sherpa-onnx-wasm-main-asr.js')) global.Module.locateFile = name => path.join(vendor, name);
            vm.runInThisContext(fs.readFileSync(filename, 'utf8'), {filename});
        }
    };
    let request = 0;
    const call = (method, fields = {}) => {
        parentPort.postMessage({stage: method});
        const number = ++request, before = performance.now();
        global.onmessage({data: {request: number, method, ...fields}});
        const reply = replies.get(number); replies.delete(number);
        if (!reply || reply.error || performance.now() - before > 5000) throw new Error(reply?.error || 'Missing or late decoder reply');
        return reply.value;
    };
    (async () => {
        const started = performance.now();
        vm.runInThisContext(fs.readFileSync(sourceWorker, 'utf8'), {filename: sourceWorker, importModuleDynamically: vm.constants.USE_MAIN_CONTEXT_DEFAULT_LOADER});
        await ready;
        const readyMs = performance.now() - started;
        const session = call('start', {sampleRate: 16000});
        const inferenceStart = performance.now();
        let text = '', offset = 0;
        const revisions = [];
        for (let at = 0; at < pcm.length; at += session.frameSamples * 2) {
            const frame = pcm.subarray(at, at + session.frameSamples * 2);
            const reply = call('accept', {id: session.id, offset, pcm: frame.buffer.slice(frame.byteOffset, frame.byteOffset + frame.length)});
            offset += frame.length / 2;
            if (reply.processedSamples !== offset) throw new Error('Invalid PCM acknowledgement');
            if (reply.patch) {
                text = text.slice(0, reply.patch.keep) + reply.patch.tail;
                revisions.push({text, milliseconds: performance.now() - inferenceStart,
                    audioPositionSamples: offset, audioPositionMillis: offset * 1000 / 16000});
            }
        }
        const beforeStop = performance.now();
        const final = call('finish', {id: session.id, offset});
        const stopToFinalMs = performance.now() - beforeStop;
        if (final.processedSamples !== offset || final.kind !== 'FINAL') throw new Error('Invalid final acknowledgement');
        if (final.patch) text = text.slice(0, final.patch.keep) + final.patch.tail;
        const receipt = {schemaVersion: 1, source: 'LOCAL_WASM_INFERENCE / built production worker; no browser or physical microphone',
            identity: manifest.identity, fixtureSha256: sha(bytes), pcmSha256: sha(pcm), sampleRate: 16000,
            samples: offset, acknowledged: final.processedSamples, final: text, raw: final.rawText, revisions, readyMs, stopToFinalMs,
            inferenceMs: performance.now() - inferenceStart};
        fs.writeFileSync(path.join(output, 'transcriere.txt'), text);
        fs.writeFileSync(path.join(output, 'result.json'), JSON.stringify(receipt, null, 2) + '\n');
        parentPort.postMessage({done: true});
    })().catch(error => { throw error; });
}
