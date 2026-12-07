import {mountMicrophone} from './microphone.mjs';
import {BrowserMicrophone} from './browser-microphone.mjs';

const element = id => document.getElementById(id);
const start = element('mic-start');
const status = element('mic-status');
element('microphone').hidden = false;
element('live-output').hidden = false;

async function prepare() {
    start.removeEventListener('click', prepare);
    start.disabled = true;
    element('mic-error').hidden = true;
    status.dataset.state = 'opening';
    status.textContent = 'Loading local engine…';
    let transport;
    const close = () => transport?.close();
    try {
        transport = new BrowserMicrophone(percent => {
            status.textContent = percent < 100 ? `Downloading English model · ${percent}%` : 'Preparing local engine…';
        });
        window.addEventListener('pagehide', close, {once: true});
        await transport.ready;
        start.textContent = 'Start microphone';
        mountMicrophone({headers: () => ({}), transport, nativeCapture: true});
    } catch {
        transport?.close();
        window.removeEventListener('pagehide', close);
        status.dataset.state = 'error';
        status.textContent = 'Engine unavailable';
        element('mic-error').textContent = 'The engine could not be loaded. Check your connection and try again.';
        element('mic-error').hidden = false;
        start.textContent = 'Reload engine';
        start.disabled = false;
        start.addEventListener('click', prepare);
    }
}

void prepare();
