const { chromium } = require(process.env.ATF_PW);
const assert = require('node:assert/strict');
const fs = require('node:fs/promises');
const path = require('node:path');
const [origin, exe, wav, evidence] = process.argv.slice(2);
const fixed = true;
const shortWait = ms => new Promise(resolve => setTimeout(resolve, ms));
const sample = 'A complete transcript.\nKeep these exact UTF-8 bytes: é 🧪';
async function provision(page) {
    await page.route('**/api/v1/capabilities', route => route.fulfill({json:{schemaVersion:1,
        formats:['wav'],maxUploadBytes:1048576,requiresKey:false,microphone:true}}));
    await page.addInitScript(() => {
        const original = navigator.mediaDevices.getUserMedia.bind(navigator.mediaDevices);
        let ask = 0;
        navigator.mediaDevices.getUserMedia = args => {
            ask += 1;
            if (ask === 2) return Promise.reject(new DOMException('Denied by fixture', 'NotAllowedError'));
            return original(args);
        };
    });
    let accepted = 0, runs = 0, cancellations = 0, partial = '', peak = 0;
    let deferredAudio;
    const deferNextAudio = () => {
        let release, entered;
        const gate = new Promise(resolve => { release = resolve; });
        const received = new Promise(resolve => { entered = resolve; });
        const pending = {gate, release, entered};
        deferredAudio = pending;
        return {received, release: () => { if (deferredAudio === pending) deferredAudio = undefined; pending.release(); }};
    };
    const patchFor = (before, after) => {
        let keep = 0;
        while (keep < before.length && keep < after.length && before[keep] === after[keep]) keep++;
        return {patch:{keep, tail:after.slice(keep)}};
    };
    await page.route(/\/api\/v1\/microphone(?:\/.*)?$/, async route => {
        const req = route.request();
        const suffix = new URL(req.url()).pathname;
        const reply = body => route.fulfill({json:{schemaVersion:1,...body}});
        if (req.method()==='DELETE') {
            cancellations++;
            return reply({});
        }
        if (suffix.endsWith('/audio')) {
            const pending = deferredAudio;
            if (pending) { deferredAudio = undefined; pending.entered(); await pending.gate; }
            assert.equal(Number(req.headers()['x-audio-offset']), accepted);
            const pcm = req.postDataBuffer();
            for (let i = 0; i + 1 < pcm.length; i += 2) peak = Math.max(peak, Math.abs(pcm.readInt16LE(i)));
            const before = partial;
            if (runs === 1) partial = 'A complete transcr';
            else if (!partial) partial = Array.from({length:70},(_,i) => 'Line '+(i+1)+'. Earlier text remains readable while speech arrives.').join('\n');
            else partial += '\nAdditional live words.';
            accepted += pcm.length / 2;
            return reply({kind:'PARTIAL',processedSamples:accepted,...patchFor(before, partial)});
        }
        if (suffix.endsWith('/finish')) {
            assert.equal(Number(req.headers()['x-audio-offset']), accepted);
            const before = partial;
            partial = runs === 1 ? sample : 'A second received segment.';
            return reply({kind:'FINAL',processedSamples:accepted,...patchFor(before, partial)});
        }
        runs++;
        accepted = 0;
        partial = '';
        await shortWait(100);
        return reply({id:'abcdef01-0101-0101-0101-010101010101',sampleRate:16000,frameSamples:2560});
    });
    return Object.assign(() => ({runs,cancellations,accepted,peak}), {deferNextAudio});
}
(async () => {
    await fs.mkdir(evidence,{recursive:true});
    const browser = await chromium.launch({executablePath:exe, args:[
        '--use-fake-device-for-media-stream','--use-fake-ui-for-media-stream','--use-file-for-fake-audio-capture='+wav,
    ]});
    try {
        const context = await browser.newContext({viewport:{width:320,height:690},acceptDownloads:true,permissions:['microphone']});
        const page = await context.newPage();
        page.on('console', message => {
            if (['warning', 'error'].includes(message.type())) console.log('BROWSER_DIAGNOSTIC ' + message.text());
        });
        await page.addInitScript(() => {
            document.addEventListener('DOMContentLoaded', () => {
                const status = document.getElementById('mic-status');
                new MutationObserver(() => {
                    if (status.dataset.state === 'error') console.log('CAPTURE_ERROR ' + document.getElementById('mic-error').textContent);
                }).observe(status, {attributes: true, childList: true});
            });
        });
        const errors=[];
        page.on('pageerror',e=>errors.push(e.message));
        const stats=await provision(page);
        await page.goto(origin);
        const start=page.locator('#mic-start:enabled');
        const pause=page.locator('#mic-pause');
        const stop=page.locator('#mic-stop');
        const save=page.locator('#mic-save');
        const clear=page.locator('#mic-clear');
        const text=page.locator('#live-text');
        const focus=()=>page.evaluate(()=>document.activeElement.id);
        await start.waitFor();
        for (const width of [320,390,1180]) {
            await page.setViewportSize({width,height:760});
            assert.equal(await page.evaluate(()=>document.documentElement.scrollWidth <= innerWidth),true);
            assert.ok((await start.boundingBox()).height>=48);
            await page.screenshot({path:path.join(evidence,'ready-'+width+'.png')});
        }
        await page.setViewportSize({width:390,height:760});
        await start.press('Enter');
        await page.locator('#mic-status[data-state=listening]').waitFor();
        await pause.waitFor({state:'visible'});
        const focusWhileRecording=await focus();
        const until=Date.now()+5000;
        while (!(await text.inputValue()).length && Date.now()<until) await shortWait(80);
        assert.ok((await text.inputValue()).startsWith('A complete'));
        assert.equal(await save.isHidden(),true);
        let meterDeadline = Date.now()+5000;
        while (!(await page.locator('#mic-level').evaluate(el => el.value > 0)) && Date.now()<meterDeadline) await shortWait(80);
        assert.equal(await page.locator('#mic-level').evaluate(el => el.value > 0),true,
            `The browser meter should show the current fake input; stats=${JSON.stringify(stats())}`);
        if(fixed) assert.ok((await stop.getAttribute('class')).includes('home-primary'));
        await stop.press('Enter');
        await page.locator('#mic-status[data-state=done]').waitFor();
        const focusAfterStop=await focus();
        assert.equal(await text.inputValue(),sample);
        assert.equal(await page.locator('#mic-level').evaluate(el => el.value),0);
        const oldHref=await save.getAttribute('href');
        await start.press('Enter');
        await page.getByText('Allow microphone access in your browser and try again.').waitFor();
        await start.waitFor();
        const state={focusWhileRecording,focusAfterStop,focusAfterDenial:await focus(),
            resultPreserved:await text.inputValue()===sample,linkPreserved:await save.getAttribute('href')===oldHref,
            exportVisible:await save.isVisible()};
        console.log('UI_STATE '+JSON.stringify(state));
        if(fixed) {
            assert.deepEqual(state,{focusWhileRecording:'mic-stop',focusAfterStop:'mic-save',focusAfterDenial:'mic-start',
                resultPreserved:true,linkPreserved:true,exportVisible:true});
            assert.equal(await page.locator('#mic-status').innerText(),'Previous transcript preserved');
            const [download]=await Promise.all([page.waitForEvent('download'),save.click()]);
            await download.saveAs(path.join(evidence,'preserved.txt'));
            assert.equal(await fs.readFile(path.join(evidence,'preserved.txt'),'utf8'),sample);
            await page.screenshot({path:path.join(evidence,'permission-denied.png')});
        }
        const heldAudio = stats.deferNextAudio();
        await start.press('Enter');
        await page.locator('#mic-status[data-state=listening]').waitFor();
        await heldAudio.received;
        assert.equal(await text.inputValue(), sample,
            'Start preserves finalized text while the first new PCM request is unanswered');
        heldAudio.release();
        const scroll = () => text.evaluate(el => ({top:el.scrollTop,bottom:Math.ceil(el.scrollHeight-el.clientHeight-el.scrollTop)}));
        let deadline = Date.now()+5000;
        while (!(await text.inputValue()).includes('Line 70.') && Date.now()<deadline) await shortWait(80);
        assert.ok((await text.inputValue()).includes('Line 70.'));
        assert.ok((await scroll()).bottom <= 2);
        assert.equal(await clear.isDisabled(), true, 'Text cannot be cleared while a session owns a revisable partial');
        await pause.press('Enter');
        await page.locator('#mic-status[data-state=paused]').waitFor();
        assert.equal(await pause.innerText(), 'Resume');
        assert.equal(await pause.getAttribute('aria-pressed'), 'true');
        assert.ok((await text.inputValue()).includes('Line 70.'), 'Pause preserves the visible partial transcript');
        const openedBeforePause=stats().runs;
        const acceptedDuringPause=stats().accepted;
        await shortWait(500);
        assert.equal(stats().accepted, acceptedDuringPause, 'Paused capture sends no new PCM');
        await page.screenshot({path:path.join(evidence,'paused.png')});
        await pause.press('Enter');
        await page.locator('#mic-status[data-state=listening]').waitFor();
        assert.equal(await pause.innerText(), 'Pause');
        assert.equal(await pause.getAttribute('aria-pressed'), 'false');
        assert.equal(stats().runs, openedBeforePause, 'Resume continues the same decoder session');
        await text.hover();
        await page.mouse.wheel(0,-12000);
        await shortWait(200);
        assert.ok((await scroll()).top <= 2,JSON.stringify(await scroll()));
        await page.locator('#mic-follow').waitFor();
        const count=(await text.inputValue()).length;
        deadline=Date.now()+5000;
        while((await text.inputValue()).length < count + 80 && Date.now()<deadline) await shortWait(80);
        assert.ok((await text.inputValue()).length >= count+80);
        assert.ok((await scroll()).top <= 2,JSON.stringify(await scroll()));
        await page.locator('#mic-follow').press('Enter');
        assert.ok((await scroll()).bottom <= 2);
        assert.equal(await focus(),'live-text');
        await page.screenshot({path:path.join(evidence,'scroll.png')});
        await stop.press('Enter');
        await page.locator('#mic-status[data-state=done]').waitFor();
        const expected='A complete transcript.\nKeep these exact UTF-8 bytes: é 🧪\nA second received segment.';
        assert.equal(await text.inputValue(), expected, 'STOP appends one finalized session after the existing text');
        assert.equal((await text.inputValue()).split('A complete transcript.').length-1, 1, 'The earlier transcript appears once');
        const [fullDownload]=await Promise.all([page.waitForEvent('download'),save.click()]);
        const fullPath=path.join(evidence,'combined.txt');
        await fullDownload.saveAs(fullPath);
        assert.equal(await fs.readFile(fullPath,'utf8'),expected);
        const textareaBox = await text.boundingBox();
        const clearBox = await clear.boundingBox();
        assert.ok(clearBox.y >= textareaBox.y + textareaBox.height, 'Clear text appears below the textarea');
        assert.equal(await clear.isEnabled(), true, 'STOP retains the transcript and enables Clear text');
        await clear.press('Enter');
        assert.equal(await clear.isDisabled(), true, 'The empty transcript cannot be cleared again');
        assert.equal(await focus(), 'mic-start');
        assert.equal(await text.inputValue(),'');
        assert.equal(await save.isHidden(),true);
        assert.equal(await save.getAttribute('href'),null);
        assert.equal(await fs.readFile(fullPath,'utf8'),expected,'Clearing the editor does not delete a TXT already downloaded');
        console.log('SCROLL_PASS (wheel; retained position during new text; keyboard follow)');
        console.log('SESSION_CONTROLS_PASS (append; pause/resume; no PCM while paused; clear; immutable downloaded TXT)');
        assert.deepEqual(errors,[]);
        console.log('BROWSER_UI '+JSON.stringify(stats()));
    } finally { await browser.close(); }
})().catch(e=>{console.error(e);process.exitCode=1;});
