import {mountMicrophone} from './microphone.mjs';

const element = id => document.getElementById(id);
const form = element('transcription');
const media = element('media');
const start = element('start');
const status = element('status');
const error = element('error');
const output = element('output');
const text = element('text');
const save = element('save');
const android = navigator.userAgent.includes('SpeechLabAndroid/1');
let capabilities;
let download;

const errors = {
    KEY_REQUIRED: 'Cheia de acces lipsește sau este incorectă.',
    SERVER_BUSY: 'Motorul transcrie deja un fișier. Încearcă din nou după finalizare.',
    AUDIO: 'Fișierul audio nu a putut fi citit. Verifică formatul și conținutul.',
    UPLOAD_TOO_LARGE: 'Fișierul depășește limita profilului.',
    UPLOAD_EMPTY: 'Fișierul ales este gol.',
    FORMAT_UNSUPPORTED: 'Alege un fișier într-unul dintre formatele afișate.',
    TIMEOUT: 'Transcrierea a depășit termenul configurat.',
    OUTPUT_LIMIT: 'Fișierul sau rezultatul depășește o limită a profilului.',
    CONFIGURATION: 'Profilul motorului are nevoie de o corecție pe calculator.',
};

function showError(message) {
    error.textContent = message;
    error.hidden = false;
}

function showLoadError(message) {
    const notice = element('load-error');
    notice.textContent = message;
    notice.hidden = false;
}

function requestHeaders() {
    const headers = { 'X-Speech-Lab': '1' };
    if (capabilities.requiresKey) headers.Authorization = 'Bearer ' + element('access-key').value.trim();
    return headers;
}

function clearResult() {
    if (download) URL.revokeObjectURL(download);
    download = undefined;
    save.removeAttribute('href');
    text.value = '';
    delete text.dataset.transcript;
    element('digest').textContent = '';
    output.hidden = true;
}

async function initialize() {
    try {
        const response = await fetch('/api/v1/capabilities');
        if (!response.ok) throw new Error('Capabilities unavailable');
        capabilities = await response.json();
        if (capabilities.schemaVersion !== 1 || !Array.isArray(capabilities.formats)) throw new Error('Unsupported capabilities');
        media.accept = capabilities.formats.map(format => '.' + format).join(',');
        const size = new Intl.NumberFormat('ro', { maximumFractionDigits: 1 }).format(capabilities.maxUploadBytes / 1_048_576);
        element('formats').textContent = capabilities.formats.join(', ').toUpperCase() + ' · maximum ' + size + ' MiB';
        element('access').hidden = !capabilities.requiresKey;
        const microphone = capabilities.microphone && !android;
        const fileEntry = element('file-entry');
        fileEntry.hidden = !capabilities.formats.length;
        fileEntry.open = !microphone;
        media.disabled = start.disabled = !capabilities.formats.length;
        if (microphone) mountMicrophone({headers: requestHeaders});
        if (!microphone && fileEntry.hidden) showLoadError('Acest serviciu are activă doar captura din browser.');
    } catch {
        element('formats').textContent = 'Motor indisponibil.';
        showLoadError('Verifică dacă serviciul Speech Lab este pornit și redeschide pagina.');
    }
}

media.addEventListener('change', () => {
    element('file-name').textContent = media.files[0]?.name ?? 'Niciun fișier ales.';
});

form.addEventListener('submit', async event => {
    event.preventDefault();
    if (start.disabled || !capabilities || !media.files.length) return;
    const file = media.files[0];
    const format = file.name.includes('.') ? file.name.split('.').at(-1).toLowerCase() : '';
    clearResult();
    error.hidden = true;
    status.textContent = '';
    if (!capabilities.formats.includes(format)) return showError(errors.FORMAT_UNSUPPORTED);
    if (!file.size) return showError(errors.UPLOAD_EMPTY);
    if (file.size > capabilities.maxUploadBytes) return showError(errors.UPLOAD_TOO_LARGE);

    media.disabled = start.disabled = true;
    status.textContent = 'Se transcrie fișierul…';
    try {
        const headers = { ...requestHeaders(), 'Content-Type': 'application/octet-stream', 'X-Audio-Format': format };
        const response = await fetch('/api/v1/transcriptions', { method: 'POST', headers, body: file });
        const result = await response.json();
        if (!response.ok || result.schemaVersion !== 1 || typeof result.text !== 'string') {
            return showError(errors[result.error] ?? 'Transcrierea a eșuat. Verifică diagnosticul pe calculator.');
        }
        text.value = result.text;
        element('digest').textContent = result.inputSha256;
        const duration = new Intl.NumberFormat('ro', { maximumFractionDigits: 1 }).format(result.audioMillis / 1000);
        element('summary').textContent = result.text.trim()
            ? 'Audio în engleză · ' + duration + ' s'
            : 'Motorul a încheiat analiza și nu a returnat text.';
        if (android) {
            text.dataset.transcript = result.text;
            save.href = 'speech-lab://save';
            save.removeAttribute('download');
        } else {
            download = URL.createObjectURL(new Blob([result.text], { type: 'text/plain;charset=utf-8' }));
            save.href = download;
        }
        output.hidden = false;
        status.textContent = 'Transcriere încheiată.';
    } catch {
        showError('Conexiunea cu motorul a fost întreruptă.');
    } finally {
        if (output.hidden) status.textContent = '';
        media.disabled = start.disabled = false;
    }
});

element('clear').addEventListener('click', () => {
    clearResult();
    status.textContent = 'Rezultatul a fost șters.';
    media.focus();
});

initialize();
