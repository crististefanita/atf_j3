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
    KEY_REQUIRED: 'The access key is missing or incorrect.',
    SERVER_BUSY: 'The engine is already transcribing a file. Try again when it finishes.',
    AUDIO: 'The audio file could not be read. Check its format and contents.',
    UPLOAD_TOO_LARGE: 'The file exceeds the configured profile limit.',
    UPLOAD_EMPTY: 'The selected file is empty.',
    FORMAT_UNSUPPORTED: 'Choose a file in one of the listed formats.',
    TIMEOUT: 'Transcription exceeded the configured deadline.',
    OUTPUT_LIMIT: 'The file or result exceeds a configured profile limit.',
    CONFIGURATION: 'The engine profile needs to be fixed on this computer.',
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
        const size = new Intl.NumberFormat('en', { maximumFractionDigits: 1 }).format(capabilities.maxUploadBytes / 1_048_576);
        element('formats').textContent = capabilities.formats.join(', ').toUpperCase() + ' · maximum ' + size + ' MiB';
        element('access').hidden = !capabilities.requiresKey;
        const microphone = capabilities.microphone && !android;
        const fileEntry = element('file-entry');
        fileEntry.hidden = !capabilities.formats.length;
        fileEntry.open = !microphone;
        media.disabled = start.disabled = !capabilities.formats.length;
        if (microphone) mountMicrophone({headers: requestHeaders});
        if (!microphone && fileEntry.hidden) showLoadError('This service only supports browser microphone capture.');
    } catch {
        element('formats').textContent = 'Engine unavailable.';
        showLoadError('Check that the Speech Lab service is running, then reload the page.');
    }
}

media.addEventListener('change', () => {
    element('file-name').textContent = media.files[0]?.name ?? 'No file selected.';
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
    status.textContent = 'Transcribing file…';
    try {
        const headers = { ...requestHeaders(), 'Content-Type': 'application/octet-stream', 'X-Audio-Format': format };
        const response = await fetch('/api/v1/transcriptions', { method: 'POST', headers, body: file });
        const result = await response.json();
        if (!response.ok || result.schemaVersion !== 1 || typeof result.text !== 'string') {
            return showError(errors[result.error] ?? 'Transcription failed. Check the diagnostics on this computer.');
        }
        text.value = result.text;
        element('digest').textContent = result.inputSha256;
        const duration = new Intl.NumberFormat('en', { maximumFractionDigits: 1 }).format(result.audioMillis / 1000);
        element('summary').textContent = result.text.trim()
            ? 'English audio · ' + duration + ' s'
            : 'The engine finished processing but returned no text.';
        if (android) {
            text.dataset.transcript = result.text;
            save.href = 'speech-lab://save';
            save.removeAttribute('download');
        } else {
            download = URL.createObjectURL(new Blob([result.text], { type: 'text/plain;charset=utf-8' }));
            save.href = download;
        }
        output.hidden = false;
        status.textContent = 'Transcription complete.';
    } catch {
        showError('The connection to the engine was interrupted.');
    } finally {
        if (output.hidden) status.textContent = '';
        media.disabled = start.disabled = false;
    }
});

element('clear').addEventListener('click', () => {
    clearResult();
    status.textContent = 'The result was cleared.';
    media.focus();
});

initialize();
