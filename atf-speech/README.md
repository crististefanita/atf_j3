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

`StrictProfileReader` este boundary-ul comun Whisper/FFmpeg: un singur document,
fără chei duplicate, câmpuri necunoscute, null/missing obligatoriu sau coerciții
scalar/int/float/string. Citește un snapshot de maximum 65.536 bytes, cu un
byte suplimentar numai pentru detectarea overflow-ului; configurația invalidă
produce diagnostic CONFIGURATION înaintea pornirii vreunui runtime.
Profilele canonice și schema lor rămân compatibile; nu există migrare tacită.
[Regresia strictă](src/test/java/atf/speech/configuration/StrictProfileReaderTest.java)
verifică ambele profiluri fără a porni FFmpeg, ASR ori VAD.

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
implicit 10.000 cuvinte pe text și 4.000.000 celule pentru aliniere netrivială.
Tokenurile identice și laturile goale au fast path exact înaintea limitei de
celule; limita de cuvinte rămâne aplicată. `AlignmentBudget` permite resurse
explicite pe apel, fără text trunchiat sau prag relaxat. DP-ul folosește două
rânduri cu șase array-uri primitive reutilizate, fără obiecte per celulă.
[Oracle-ul independent](src/test/java/atf/speech/quality/WordErrorRateOracleTest.java)
compară distanța și S/D/I prin matrice completă și backtracking. [Performanța](../docs/ATF_Speech_Performance.md)
separă memoria rezidentă de churn-ul de alocare și benchmark de smoke.

[Unitățile](src/test/java/atf/speech) probează refuzurile și lifecycle-ul;
[testarea](../docs/ATF_Speech_Testing.md) explică nivelurile.
[Feedback-ul activ](../docs/feedback/ATF_Speech_Engine_Feedback.md) păstrează
extinderile de corpus, timing și hardening. `capture` oferă frame-uri imuabile,
replay și buffer bounded cu overflow explicit; nu pornește un device. Niciun fallback cloud nu este implementat.

Pentru [text în timp real](../docs/ATF_Speech_Streaming_Decision.md), sesiunea
incrementală este un boundary viitor distinct de `SpeechTranscriber` pe fișiere.
Modelul persistent, partial/final, EOF/cancel și coordonatele originale aparțin
Speech. Un experiment JNI sau WebSocket extern nu este încă un adaptor livrat;
rendererul și JUnit nu intră în lifecycle-ul de producție.

## Pregătire media auditată

`PreparedAudio` conține obligatoriu `PreparationEvidence`: mod, format sursă,
bytes, metadata PCM inspectată, primul track și tool pin-uit când există
conversie. `MediaPreparationReceipt` persistă `conversion.json` schema 2,
cu frame-uri/bytes numerice și argumentele procesului. Proiecția map legacy
rămâne disponibilă; rezultatul typed este autoritatea auditului.

WAV-ul deja canonic păstrează identitatea și primește receipt fără a porni
FFmpeg/ASR/VAD. Conversia are timp zero exact în această ramură. Intervalul
`preparationBeforeReceiptWall` exclude scrierea receipt-ului și conține deja
conversia; aceste intervale nu se adună. Serializarea comună aparține
`SpeechJsonWriter`, fără dependență de renderer.

Receipt-ul comenzii operaționale este schema 2; succesul tehnic rămâne INFO,
fără WER inventat. Limitele native ale profilului și LONGFILE-01 rămân deschise
în [cerințe](../docs/ATF_Speech_Requirements.md#limite-deschise).
