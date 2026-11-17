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
    status.textContent = 'Se încarcă motorul local…';
    let transport;
    const close = () => transport?.close();
    try {
        transport = new BrowserMicrophone(percent => {
            status.textContent = percent < 100 ? `Se descarcă modelul EN · ${percent}%` : 'Se pregătește motorul local…';
        });
        window.addEventListener('pagehide', close, {once: true});
        await transport.ready;
        start.textContent = 'Pornește microfonul';
        mountMicrophone({headers: () => ({}), transport, nativeCapture: true});
    } catch {
        transport?.close();
        window.removeEventListener('pagehide', close);
        status.dataset.state = 'error';
        status.textContent = 'Motor indisponibil';
        element('mic-error').textContent = 'Motorul nu s-a putut încărca. Verifică conexiunea și încearcă din nou.';
        element('mic-error').hidden = false;
        start.textContent = 'Reîncarcă motorul';
        start.disabled = false;
        start.addEventListener('click', prepare);
    }
}

void prepare();
