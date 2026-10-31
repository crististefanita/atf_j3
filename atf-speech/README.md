# ATF Speech — audio, inferență și evaluare

## Pe scurt

Modulul de producție implementează portul **audio EN → text EN** în Java,
cu whisper.cpp ca proces nativ extern. Configurația, validarea semnalului,
protocolul, proveniența și evaluarea rămân separate de JUnit și Reporting.

| Contract | Comportament |
|---|---|
| `SpeechTranscriber` / `Transcript` | text complet, origine și evidence opțional; constructorul fixture rămâne disponibil |
| `PcmWaveFile` | verifică RIFF, PCM16 mono 16 kHz, bytes/durată, frame-uri și SHA-256 |
| `WhisperSettings` | schemă 2, cu Silero VAD obligatoriu, căi absolute, `transcribe/en`, hash-uri și bugete; fără opțiuni arbitrare |
| `RuntimeIntegrity` | verifică executabilul, DLL-urile adiacente și modelele ASR/VAD înainte de lansare |
| `NativeProcess` | argumente fără shell, stdout/stderr concurente și mărginite, deadline și cleanup al descendenților observați |
| `WhisperJson` | verifică limba, task-ul, modelul și intervalele segmentelor în audio-ul original |
| `WordErrorRate` | distanță minimă S/D/I, rată opțională și bugete explicite |
| `TranscriptAssessment` | evaluare unică a textului complet și pragului; același verdict ajunge la JUnit și renderer |

## Folosire

```java
var settings = WhisperSettings.load(externalConfiguration);
SpeechTranscriber engine = new WhisperCppTranscriber(settings);
Transcript transcript = engine.transcribe(new AudioFile(inputWave));
```

[Scriptul explicit](../tools/speech/README.md) pregătește profilul Windows x64
CPU, whisper.cpp 1.9.5 / b5454 și modelul `base.en`.
Adaptorul inițial acceptă familiile monolingve `tiny/base/small/medium.en`;
Distil și modelele multilingve cer profil/protocol verificat înainte de extindere.

Configurația refuză câmpuri necunoscute și duplicate. Validarea strictă completă
al documentului și al tipurilor rămâne deschis în
[SPEECH-CONFIG-02](../docs/feedback/ATF_Speech_Engine_Feedback.md#speech-config-02--un-document-o-schemă-fără-coerciții-tăcute):
loaderul curent acceptă documente YAML suplimentare și coerciții numerice.

## Refuzuri și evidence

Portul ASR acceptă PCM canonic. Boundary-ul `LocalMediaPreparation` convertește
explicit WAV necanonic/MP3/MP4 prin FFmpeg pin-uit, cu downmix/resampling,
primul track audio și receipt distinct. Nu există clipping implicit. Fiecare apel păstrează în director extern copia inputului, cererea,
JSON-ul brut, logurile proceselor terminate și textul complet acceptat.
Un output invalid păstrează cauza și calea artifactelor în `SpeechFailure`.
Parserul păstrează cuantizarea nativă de 10 ms: endpoint-ul maxim este durata
rotunjită în sus la următorul tick. Nu clamp-ează segmente și nu filtrează text
halucinat. Probele disting durata exactă de ultimul frame parțial.

Duratele de validare/copie, verificare versiune, proces și decodare rezultat
sunt distincte. Procesul include încărcarea rece a modelului; nu este timp pur
de inferență. Totalul adapterului nu include publicarea/flush-ul Reporting.
Deadline-ul de execuție este urmat de cleanup mărginit separat: până la două
secunde pentru terminarea procesului și una pentru închiderea drain-urilor.

Politica WER V1 păstrează punctuația, normalizează NFC și case cu Locale.ROOT,
apoi folosește whitespace ASCII pentru separare. NBSP nu este echivalent cu
un spațiu; la egalitate de cost, algoritmul preferă diagonală, apoi ștergere,
apoi inserție. Acest contract nu se relaxează după inferență. Bugetele sunt
10.000 cuvinte pe text și 4.000.000 celule; două texte de 2001 cuvinte sunt
refuzate chiar dacă sunt identice. [Performanța](../docs/ATF_Speech_Performance.md)
separă memoria rezidentă de churn-ul de alocare și benchmark de smoke.

[Unitățile](src/test/java/atf/speech) probează refuzurile și lifecycle-ul;
[testarea](../docs/ATF_Speech_Testing.md) explică nivelurile.
[Feedback-ul activ](../docs/feedback/ATF_Speech_Engine_Feedback.md) păstrează
extinderile de corpus, timing și hardening. `capture` oferă frame-uri imuabile,
replay și buffer bounded cu overflow explicit; nu pornește un device. Niciun fallback cloud nu este implementat.
