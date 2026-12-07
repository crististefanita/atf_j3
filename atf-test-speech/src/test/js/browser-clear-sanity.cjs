const {chromium} = require(process.env.ATF_PW);
const assert = require('node:assert/strict');
const fs = require('node:fs/promises');
const path = require('node:path');
const [origin, executablePath, fixture, evidence] = process.argv.slice(2);

(async () => {
    await fs.mkdir(evidence, {recursive:true});
    const browser = await chromium.launch({executablePath, headless:true, args:[
        '--mute-audio', '--use-fake-device-for-media-stream',
        '--use-file-for-fake-audio-capture=' + path.resolve(fixture) + '%noloop',
    ]});
    try {
        const page = await browser.newPage({permissions:['microphone'], acceptDownloads:true, viewport:{width:390,height:820}});
        await page.goto(origin, {waitUntil:'domcontentloaded', timeout:45000});
        const start = page.getByRole('button', {name:'Start microphone', exact:true});
        const clear = page.getByRole('button', {name:'Clear text', exact:true});
        const stop = page.getByRole('button', {name:'Stop', exact:true});
        const transcript = page.locator('#live-text');
        const status = page.locator('#mic-status');
        const save = page.getByRole('link', {name:'Save TXT', exact:true});
        await clear.waitFor();
        assert.equal(await clear.isDisabled(), true);
        for (const width of [320,390,1180]) {
            await page.setViewportSize({width,height:820});
            const [textBox, clearBox] = await Promise.all([transcript.boundingBox(), clear.boundingBox()]);
            assert.ok(clearBox.y >= textBox.y + textBox.height, 'Clear under textarea at ' + width + 'px');
            assert.equal(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth), true);
        }
        await page.setViewportSize({width:390,height:820});
        await page.waitForFunction(() => !document.getElementById('mic-start').disabled, null, {timeout:180000});
        await start.click();
        await page.waitForFunction(() => document.getElementById('live-text').value.length
            || document.getElementById('mic-status').dataset.state === 'error', null, {timeout:30000});
        assert.equal(await status.getAttribute('data-state'), 'listening', await status.innerText());
        assert.equal(await clear.isDisabled(), true);
        await stop.press('Enter');
        await page.locator('#mic-status[data-state=done]').waitFor({timeout:15000});
        const finalText = await transcript.inputValue();
        assert.ok(finalText.trim());
        assert.equal(await clear.isEnabled(), true);
        const [download] = await Promise.all([page.waitForEvent('download'), save.click()]);
        const saved = path.join(evidence,'transcript.txt');
        await download.saveAs(saved);
        assert.equal(await fs.readFile(saved,'utf8'),finalText);
        await page.screenshot({path:path.join(evidence,'after-stop.png')});
        await clear.press('Enter');
        assert.equal(await transcript.inputValue(),'');
        assert.equal(await clear.isDisabled(),true);
        assert.equal(await save.count(),0);
        assert.equal(await page.locator('#mic-save').getAttribute('href'),null);
        assert.equal(await page.evaluate(() => document.activeElement.id),'mic-start');
        assert.equal(await fs.readFile(saved,'utf8'),finalText);
        await page.screenshot({path:path.join(evidence,'after-clear.png')});
        const receipt = {origin, source:'CHROMIUM_AUDIO_FIXTURE', widths:[320,390,1180],
            partial:true, stopRetainedText:true, txtMatches:true, clearRemovedText:true, clearedExport:true, savedTxtPreserved:true};
        await fs.writeFile(path.join(evidence,'result.json'), JSON.stringify(receipt,null,2));
        console.log(JSON.stringify(receipt));
    } finally { await browser.close(); }
})().catch(error => { console.error(error); process.exitCode = 1; });
