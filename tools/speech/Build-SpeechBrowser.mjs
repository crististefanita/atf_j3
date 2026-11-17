import {createReadStream, createWriteStream} from 'node:fs';
import {mkdir, mkdtemp, readFile, writeFile, copyFile, rename, rm} from 'node:fs/promises';
import {createHash} from 'node:crypto';
import {execFileSync} from 'node:child_process';
import {pipeline} from 'node:stream/promises';
import {tmpdir} from 'node:os';
import {resolve, relative, join, sep} from 'node:path';
import {fileURLToPath} from 'node:url';

const root = fileURLToPath(new URL('../..', import.meta.url));
const args = process.argv.slice(2);
if (args.length !== 2 && args.length !== 4 || args[0] !== '--output' || args.length === 4 && args[2] !== '--archive') {
    throw new Error('Usage: node Build-SpeechBrowser.mjs --output EXTERNAL_NEW_DIRECTORY [--archive PINNED_ARCHIVE]');
}
const output = resolve(args[1]);
const inside = (parent, child) => relative(parent, child) === '' ||
    !relative(parent, child).startsWith('..' + sep) && !relative(parent, child).startsWith('..') && !relative(parent, child).includes(':');
if (inside(root, output)) throw new Error('The output must be outside the source checkout');
const release = 'sherpa-onnx-wasm-simd-v1.13.5-en-asr-zipformer';
const url = `https://github.com/k2-fsa/sherpa-onnx/releases/download/v1.13.5/${release}.tar.bz2`;
const expected = 'c8eb6a87d5c6763d3746c63ec90a039d44804492f31a7a828aefba9b2b6d5712';
const scratch = await mkdtemp(join(tmpdir(), 'speech-browser-build-'));
async function sha(path) {
    const hash = createHash('sha256');
    for await (const chunk of createReadStream(path)) hash.update(chunk);
    return hash.digest('hex');
}
try {
    const archive = args[3] ? resolve(args[3]) : join(scratch, 'upstream.tar.bz2');
    if (!args[3]) {
        const response = await fetch(url);
        if (!response.ok) throw new Error('Official Sherpa download failed: ' + response.status);
        await pipeline(response.body, createWriteStream(archive));
    }
    if (await sha(archive) !== expected) throw new Error('The Sherpa archive SHA-256 does not match the pinned release');
    await mkdir(output);
    const runtime = join(output, 'bundle');
    const vendor = join(runtime, 'vendor');
    await mkdir(vendor, {recursive: true});
    const supplied = ['sherpa-onnx-asr.js', 'sherpa-onnx-wasm-main-asr.js',
        'sherpa-onnx-wasm-main-asr.wasm', 'sherpa-onnx-wasm-main-asr.data'];
    // Extract only these four pinned regular-file members, never the archive's HTML or sample UI.
    execFileSync('tar', ['-xjf', archive, '-C', scratch, ...supplied.map(name => `./${release}/${name}`)]);
    for (const name of supplied) await copyFile(join(scratch, release, name), join(vendor, name));
    const assets = ['app.css', 'microphone.mjs', 'pcm-worklet.mjs', 'browser-microphone.mjs',
        'browser-session.mjs', 'speech-text.mjs', 'sherpa-worker.js', 'hosted.mjs', 'SHERPA-LICENSE.txt'];
    const source = join(root, 'atf-speech/src/main/resources/speech-web');
    for (const name of assets) {
        const content = (await readFile(join(source, name), 'utf8')).replace(/\r\n/g, '\n');
        await writeFile(join(runtime, name), content);
    }
    const entries = {};
    for (const name of [...assets, ...supplied.map(name => 'vendor/' + name)].sort()) entries[name] = await sha(join(runtime, name));
    const identity = createHash('sha256').update(JSON.stringify(entries)).digest('hex');
    await mkdir(join(output, 'runtime'));
    await rename(runtime, join(output, 'runtime', identity));
    let html = (await readFile(join(source, 'index.html'), 'utf8')).replace(/\r\n/g, '\n');
    html = html.replace('href="/app.css"', `href="./runtime/${identity}/app.css"`)
        .replace('src="/app.mjs"', `src="./runtime/${identity}/hosted.mjs"`);
    await writeFile(join(output, 'index.html'), html);
    await writeFile(join(output, '.nojekyll'), '');
    await writeFile(join(output, 'manifest.json'), JSON.stringify({schemaVersion: 1, identity, entries,
        indexSha256: await sha(join(output, 'index.html')), upstream: {url, sha256: expected,
            engine: 'sherpa-onnx 1.13.5 WebAssembly SIMD', model: 'zipformer-en-2023-06-21'},
        audio: {featureSampleRate: 16000, captureSampleRate: 'AudioContext native',
            frameMilliseconds: 160, prefixMilliseconds: 500, flushMilliseconds: 800},
    }, null, 2) + '\n');
    console.log('SPEECH_BROWSER_SITE=' + output);
    console.log('SPEECH_BROWSER_IDENTITY=' + identity);
} finally {
    if (!inside(resolve(tmpdir()), resolve(scratch)) || scratch === resolve(tmpdir())) throw new Error('Unsafe temporary path');
    await rm(scratch, {recursive: true, force: true});
}
