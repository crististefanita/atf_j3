const { chromium } = require(process.env.ATF_PW);
const assert = require('node:assert/strict');
const fs = require('node:fs/promises');
const path = require('node:path');
const [origin, exe, wav, evidence] = process.argv.slice(2);
const fixed = true;
const shortWait = ms => new Promise(resolve => setTimeout(resolve, ms));
const sample = 'A complete transcript.\nKeep these exact UTF-8 bytes: é 🧪';
async function provision(page) {
    await page.addInitScript(() => {
        const original = navigator.mediaDevices.getUserMedia.bind(navigator.mediaDevices);
        let ask = 0;
        navigator.mediaDevices.getUserMedia = args => {
            ask += 1;
            if (ask === 2) return Promise.reject(new DOMException('Denied by fixture', 'NotAllowedError'));
            return original(args);
        };
    });
    let accepted = 0, runs = 0, cancellations = 0, partial = '';
    await page.route(/\/api\/v1\/microphone(?:\/.*)?$/, async route => {
        const req = route.request();
        const suffix = new URL(req.url()).pathname;
        const reply = body => route.fulfill({json:{schemaVersion:1,...body}});
        if (req.method()==='DELETE') {
            cancellations++;
            return reply({});
        }
        if (suffix.endsWith('/audio')) {
            assert.equal(Number(req.headers()['x-audio-offset']), accepted);
            let patch = accepted ? {} : {patch:{keep:0,tail:'A complete transcr'}};
            if (runs >= 3) {
                const before = partial;
                partial += partial ? '\nAnother received segment.' :
                    Array.from({length:70},(_,i) => 'Line '+(i+1)+'. Earlier text remains readable while speech arrives.').join('\n');
                patch = {patch:{keep:before.length,tail:partial.slice(before.length)}};
            }
            accepted += req.postDataBuffer().length / 2;
            return reply({kind:'PARTIAL',processedSamples:accepted,...patch});
        }
        if (suffix.endsWith('/finish')) {
            assert.equal(Number(req.headers()['x-audio-offset']), accepted);
            return reply({kind:'FINAL',processedSamples:accepted,patch:{keep:0,tail:sample}});
        }
        runs++;
        accepted = 0;
        await shortWait(100);
        return reply({id:'abcdef01-0101-0101-0101-010101010101',sampleRate:16000,frameSamples:2560});
    });
    return () => ({runs,cancellations});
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
        const stop=page.locator('#mic-stop');
        const save=page.locator('#mic-save');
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
        const focusWhileRecording=await focus();
        const until=Date.now()+5000;
        while (!(await text.inputValue()).length && Date.now()<until) await shortWait(80);
        assert.ok((await text.inputValue()).startsWith('A complete'));
        assert.equal(await save.isHidden(),true);
        let meterDeadline = Date.now()+5000;
        while (!(await page.locator('#mic-level').evaluate(el => el.value > 0)) && Date.now()<meterDeadline) await shortWait(80);
        assert.equal(await page.locator('#mic-level').evaluate(el => el.value > 0),true);
        if(fixed) assert.ok((await stop.getAttribute('class')).includes('home-primary'));
        await stop.press('Enter');
        await page.locator('#mic-status[data-state=done]').waitFor();
        const focusAfterStop=await focus();
        assert.equal(await text.inputValue(),sample);
        assert.equal(await page.locator('#mic-level').evaluate(el => el.value),0);
        const oldHref=await save.getAttribute('href');
        await start.press('Enter');
        await page.getByText('Permite accesul la microfon din browser și încearcă din nou.').waitFor();
        await start.waitFor();
        const state={focusWhileRecording,focusAfterStop,focusAfterDenial:await focus(),
            resultPreserved:await text.inputValue()===sample,linkPreserved:await save.getAttribute('href')===oldHref,
            exportVisible:await save.isVisible()};
        console.log('UI_STATE '+JSON.stringify(state));
        if(fixed) {
            assert.deepEqual(state,{focusWhileRecording:'mic-stop',focusAfterStop:'mic-save',focusAfterDenial:'mic-start',
                resultPreserved:true,linkPreserved:true,exportVisible:true});
            assert.equal(await page.locator('#mic-status').innerText(),'Transcriere anterioară păstrată');
            const [download]=await Promise.all([page.waitForEvent('download'),save.click()]);
            await download.saveAs(path.join(evidence,'preserved.txt'));
            assert.equal(await fs.readFile(path.join(evidence,'preserved.txt'),'utf8'),sample);
            await page.screenshot({path:path.join(evidence,'permission-denied.png')});
        }
        await start.press('Enter');
        await page.locator('#mic-status[data-state=listening]').waitFor();
        const scroll = () => text.evaluate(el => ({top:el.scrollTop,bottom:Math.ceil(el.scrollHeight-el.clientHeight-el.scrollTop)}));
        let deadline = Date.now()+5000;
        while (!(await text.inputValue()).includes('Line 70.') && Date.now()<deadline) await shortWait(80);
        assert.ok((await text.inputValue()).includes('Line 70.'));
        assert.ok((await scroll()).bottom <= 2);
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
        console.log('SCROLL_PASS (wheel; retained position during new text; keyboard follow)');
        assert.deepEqual(errors,[]);
        console.log('BROWSER_UI '+JSON.stringify(stats()));
    } finally { await browser.close(); }
})().catch(e=>{console.error(e);process.exitCode=1;});
