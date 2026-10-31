# ATF Speech — audio, inferență și evaluare

## Pe scurt

Modulul de producție implementează portul **audio EN → text EN** în Java,
cu whisper.cpp ca proces nativ extern. Configurația, validarea semnalului,
protocolul, proveniența și evaluarea rămân separate de JUnit și Reporting.

| Contract | Comportament |
|---|---|
| `SpeechTranscriber` / `Transcript` | text complet, origine și evidence opțional; constructorul fixture rămâne disponibil |
| `PcmWaveFile` | verifică RIFF, PCM16 mono 16 kHz, bytes/durată, frame-uri și SHA-256 |
| `WhisperSettings` | schemă 1 strictă, căi absolute, `transcribe/en`, hash-uri și bugete; fără opțiuni arbitrare |
| `RuntimeIntegrity` | verifică executabilul, DLL-urile adiacente și modelul înainte de lansare |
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

## Refuzuri și evidence

Se refuză formatele neacceptate; nu există resampling, downmix sau decoder MP3
implicit. Fiecare apel păstrează în director extern copia inputului, cererea,
JSON-ul brut, logurile proceselor terminate și textul complet acceptat.
Un output invalid păstrează cauza și calea artifactelor în `SpeechFailure`.
Parserul actual permite cel mult 20 ms peste durata audio la capătul segmentelor;
politica de cuantizare și probele de limită rămân de consolidat în feedback.

Duratele de validare/copie, verificare versiune, proces și decodare rezultat
sunt distincte. Procesul include încărcarea rece a modelului; nu este timp pur
de inferență. Totalul adapterului nu include publicarea/flush-ul Reporting.
Deadline-ul de execuție este urmat de cleanup mărginit separat: până la două
secunde pentru terminarea procesului și una pentru închiderea drain-urilor.

[Unitățile](src/test/java/atf/speech) probează refuzurile și lifecycle-ul;
[testarea](../docs/ATF_Speech_Testing.md) explică nivelurile.
[Feedback-ul activ](../docs/feedback/ATF_Speech_Engine_Feedback.md) păstrează
lacunele de tăcere, formate, timing și hardening. Niciun fallback cloud nu este implementat.
