// Explicit acoustic fixture test: real browser WASM inference, not physical microphone acceptance.
const {chromium} = require(process.env.ATF_PW);
const fs = require('node:fs/promises');
const path = require('node:path');
const assert = require('node:assert/strict');
const {createHash} = require('node:crypto');
const [origin, executablePath, wav, manifestPath, evidence] = process.argv.slice(2);
const delay = ms => new Promise(resolve => setTimeout(resolve, ms));

function distance(reference, actual) {
    const words = text => { const value = text.normalize('NFC').toLowerCase().trim(); return value ? value.split(/\s+/u) : []; };
    const expected = words(reference), observed = words(actual);
    let previous = Array.from({length: observed.length + 1}, (_, i) => i);
    expected.forEach((word, i) => {
        const next = [i + 1];
        observed.forEach((other, j) => { next[j + 1] = Math.min(next[j] + 1, previous[j + 1] + 1, previous[j] + (word !== other)); });
        previous = next;
    });
    return {distance: previous.at(-1), words: expected.length, ratio: expected.length ? previous.at(-1) / expected.length : observed.length ? Infinity : 0};
}

(async () => {
    await fs.mkdir(evidence, {recursive: true});
    const corpus = JSON.parse(await fs.readFile(manifestPath, 'utf8'));
    const fixture = corpus.samples.find(sample => sample.file === path.basename(wav));
    assert(fixture, 'An independent fixture reference is required');
    const original = await fs.readFile(wav);
    assert.equal(createHash('sha256').update(original).digest('hex'), fixture.sha256);
    const browser = await chromium.launch({executablePath, args: ['--use-fake-device-for-media-stream',
        '--use-fake-ui-for-media-stream', '--use-file-for-fake-audio-capture=' + path.resolve(wav) + '%noloop']});
    const context = await browser.newContext({permissions: ['microphone'], acceptDownloads: true,
        viewport: {width: 390, height: 820}, recordVideo: {dir: path.join(evidence, 'video'), size: {width: 390, height: 820}}});
    const page = await context.newPage();
    await page.addInitScript(() => {
        const WorkerClass = window.Worker;
        window.speechCaptureProbe = {chunks: [], frames: [], rate: 0};
        window.Worker = class extends WorkerClass {
            constructor(...args) {
                super(...args);
                this.addEventListener('message', ({data}) => {
                    if (data.value?.sampleRate) window.speechCaptureProbe.rate = data.value.sampleRate;
                    if (data.value?.processedSamples !== undefined) window.speechCaptureProbe.acknowledged = data.value.processedSamples;
                });
            }
            postMessage(data, ...args) {
                if (data.method === 'accept') {
                    window.speechCaptureProbe.chunks.push(Array.from(new Uint8Array(data.pcm)));
                    window.speechCaptureProbe.frames.push({offset: data.offset, samples: data.pcm.byteLength / 2});
                }
                return super.postMessage(data, ...args);
            }
        };
    });
    const result = {origin, source: 'TEST_AUDIO_FIXTURE / real Sherpa WASM inference',
        fixtureSha256: fixture.sha256, revisions: [], requests: []};
    page.on('request', request => {
        result.requests.push({url: request.url(), method: request.method()});
        assert.equal(request.method(), 'GET', 'The hosted recognizer must not upload microphone audio');
    });
    page.on('console', message => { if (['error', 'warning'].includes(message.type())) console.log('BROWSER_DIAGNOSTIC ' + message.text()); });
    page.on('pageerror', error => console.log('PAGE_ERROR ' + error.message));
    try {
        const loading = Date.now();
        await page.goto(origin);
        await page.locator('#mic-start:enabled').waitFor({timeout: 180000});
        assert.equal(await page.locator('#mic-status').getAttribute('data-state'), 'ready');
        result.modelReadyMs = Date.now() - loading;
        await page.locator('#mic-start').click();
        await page.locator('#mic-status[data-state=listening]').waitFor();
        const listening = Date.now();
        console.log('WASM_LISTENING ' + JSON.stringify({modelReadyMs: result.modelReadyMs}));
        let previous = '';
        const requiredAudioSeconds = Math.ceil(fixture.frames / 16000) + 2;
        while (Date.now() - listening < 40000) {
            const state = await page.locator('#mic-status').getAttribute('data-state');
            assert.notEqual(state, 'error', await page.locator('#mic-error').textContent());
            const text = await page.locator('#live-text').inputValue();
            if (text !== previous) {
                result.revisions.push({text, milliseconds: Date.now() - listening});
                previous = text;
                console.log('WASM_PARTIAL ' + JSON.stringify(result.revisions.at(-1)));
                if (result.revisions.length === 1) await page.screenshot({path: path.join(evidence, 'partial.png')});
            }
            const meter = (await page.locator('#mic-time').textContent()).split(':').map(Number);
            result.confirmedAudioSeconds = meter[0] * 60 + meter[1];
            if (result.confirmedAudioSeconds >= requiredAudioSeconds) break;
            await delay(150);
        }
        assert.ok(result.confirmedAudioSeconds >= requiredAudioSeconds, 'The fixture and its short final silence must be acknowledged');
        if (fixture.reference) assert.ok(result.revisions.some(update => update.text.trim()), 'Actual WASM inference must produce a visible partial');
        const stopping = Date.now();
        await page.locator('#mic-stop').click();
        await page.locator('#mic-status[data-state=done]').waitFor({timeout: 8000});
        result.stopToFinalMs = Date.now() - stopping;
        assert.ok(result.stopToFinalMs <= 5000, 'STOP must complete within the unchanged five-second decoder deadline');
        result.final = await page.locator('#live-text').inputValue();
        const capture = await page.evaluate(() => window.speechCaptureProbe);
        const capturedPcm = Buffer.concat(capture.chunks.map(bytes => Buffer.from(bytes)));
        await fs.writeFile(path.join(evidence, 'captured.pcm'), capturedPcm);
        result.capture = {sampleRate: capture.rate, samples: capturedPcm.length / 2,
            acknowledged: capture.acknowledged, frames: capture.frames, sha256: createHash('sha256').update(capturedPcm).digest('hex')};
        assert.equal(result.capture.acknowledged, result.capture.samples, 'Every captured sample is acknowledged');
        result.reference = fixture.reference;
        result.maximumWer = fixture.maximumWer;
        result.quality = distance(result.reference, result.final);
        assert.ok(result.quality.ratio <= fixture.maximumWer, JSON.stringify(result.quality));
        if (fixture.reference) {
            const [download] = await Promise.all([page.waitForEvent('download'), page.locator('#mic-save').click()]);
            await download.saveAs(path.join(evidence, 'transcriere.txt'));
            assert.equal(await fs.readFile(path.join(evidence, 'transcriere.txt'), 'utf8'), result.final);
        } else {
            assert.equal(result.final, '', 'Silence must not invent words');
            assert.equal(await page.locator('#mic-save').isVisible(), false, 'No empty transcript download');
        }
        for (const width of [320, 390, 1180]) {
            await page.setViewportSize({width, height: 820});
            assert.ok(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
        }
        await page.screenshot({path: path.join(evidence, 'final.png')});
        const manifest = await (await page.request.get(new URL('manifest.json', origin).href)).json();
        result.identity = manifest.identity;
        assert.ok(result.requests.every(request => request.url.startsWith(new URL(origin).origin + '/')),
            'Inference assets and audio must remain on the selected origin');
        console.log('WASM_PASS ' + JSON.stringify({origin, identity: result.identity, revisions: result.revisions.length,
            firstPartialMs: result.revisions[0]?.milliseconds, stopToFinalMs: result.stopToFinalMs,
            quality: result.quality, sampleRate: result.capture.sampleRate, acknowledged: result.capture.acknowledged}));
    } finally {
        result.lastState = await page.locator('#mic-status').textContent().catch(() => 'page closed');
        result.lastError = await page.locator('#mic-error').textContent().catch(() => 'page closed');
        await page.screenshot({path: path.join(evidence, 'last-state.png')}).catch(() => {});
        await fs.writeFile(path.join(evidence, 'result.json'), JSON.stringify(result, null, 2));
        await context.close();
        await browser.close();
    }
})().catch(error => { console.error(error); process.exitCode = 1; });
