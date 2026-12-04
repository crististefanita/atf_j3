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

`StrictProfileReader` este boundary-ul comun Whisper/FFmpeg/sherpa: un singur document,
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
compară distanța și S/D/I prin matrice completă și backtracking. [Performanța](../docs/assessment/ATF_Speech_Performance.md)
separă memoria rezidentă de churn-ul de alocare și benchmark de smoke.

[Unitățile](src/test/java/atf/speech) probează refuzurile și lifecycle-ul;
[testarea](../docs/execution/ATF_Speech_Testing.md) explică nivelurile.
[Feedback-ul activ](../docs/feedback/ATF_Speech_Engine_Feedback.md) păstrează
extinderile de corpus, timing și hardening. `capture` oferă frame-uri imuabile,
replay și buffer bounded cu overflow explicit; `capture.live` owns explicit Windows devices, without default/background capture. Niciun fallback cloud nu este implementat.

[Prototipul sherpa](../docs/assessment/ATF_Speech_Sherpa_Prototype.md) are un port incremental
distinct de `SpeechTranscriber`: worker persistent, partial revizuibil, final
doar prin finish, cancel și coordonate originale. Pachetele
[streaming](src/main/java/atf/speech/streaming/README.md) și
[sherpa](src/main/java/atf/speech/sherpa/README.md) formează atlasul de contracte.
JNI este izolat în copil; SDK-ul JVM pin-uit este dependență compile, iar
modelele/nativele rămân externe. Profilul Kroko/native-text trece smoke-ul
sintetic la pragurile originale; pilotul conversațional EdAcc rămâne roșu,
deci nu este un default ASR acceptat pentru conversație generală. Rendererul/JUnit rămân în afara
lifecycle-ului de producție.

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
în [cerințe](../docs/architecture/ATF_Speech_Requirements.md#limite-deschise).

## Incremental local media

[Media streaming](src/main/java/atf/speech/media/streaming/README.md) connects
eight pinned FFmpeg demuxers directly to the persistent PCM session. It keeps
the verified finite source snapshot, avoids a full intermediate canonical WAV,
publishes replaceable partials and validates decoder exit before ASR finish.
This is distinct from `LocalMediaPreparation`, which completes a canonical
file for the existing Whisper command. Neither boundary acquires YouTube URLs.
Quality still uses independent original references and unchanged thresholds.

## Final text din Sherpa

Profilul pregătit folosește Kroko EN 2025-08-06 cu punctuație/capitalizare
native. `SherpaTextFormatter` nu reaplică modelul vechi pe text deja punctuat;
`FinalTextIntegrity` păstrează granițele și cantitățile. Schema 2 are mod explicit
și pinuri exacte; schema 1 rămâne compatibilă. [Atlasul](../docs/assessment/ATF_Speech_Sherpa_Prototype.md)
separă smoke-ul trecut de holdout și de sursele continue încă necertificate.

## Micro-WER pe corpus

`CorpusWordErrorRate` agregă rezultate WER deja evaluate, cu contoare long și overflow refuzat. Rata este suma S/D/I împărțită la suma cuvintelor referinței; nu este media procentelor. Empty-reference nu capătă denominator artificial, iar inserțiile pe tăcere rămân separate. Totalul nu înlocuiește gate-ul fiecărui clip.

Probe: ponderare 101 cuvinte versus media simplă, empty-reference, totaluri peste int și contoare imposibile/overflow. Selecția și augmentarea sunt numai în test-ul consumerului; rendererul primește proiecții. [Pilotul EN](../docs/audio/ATF_Speech_Holdout.md) păstrează rezultatele roșii și limitele de interpretare.

## Explicit Windows device sources

The [live capture atlas](src/main/java/atf/speech/capture/live/README.md)
maps microphone and selected render loopback. The child owns STA/native handles,
a native zero render keepalive, nonblocking ingress, strict STOP/cancel and
delivery receipts. `LiveSpeechTranscriber` verifies source proof before finish
and writes composite FINAL only after cleanup. A worker-internal device port
separates COM from control/queue lifecycle, without a runtime fake-device switch.
Renderer, JUnit, oracle and cloud fallback remain outside this boundary.
[Native acceptance](../docs/audio/ATF_Speech_Device_Capture.md) has separate limits.

## Device capture boundary

[The device atlas](src/main/java/atf/speech/capture/live/README.md) records
producer/writer ownership, the bounded native worker wire, parent JSON audit,
startup phase diagnostics and unchanged loss/deadline gates. The current
VirtualBox guest is the declared live target; file quality and controlled
protocol PASS do not certify continuous microphone/loopback transcription.

## Sherpa startup profile

The [Sherpa atlas](src/main/java/atf/speech/sherpa/README.md) distinguishes
operator YAML/JSON from canonical child JSON and records the schema-3 explicit
model family. Preparation emits the validated two-thread guest profile with
unchanged hashes and limits. Speech owns the shared bounded startup trace,
absolute exchange deadlines and cleanup diagnostics; Reporting owns rendering.

## Capture timing ownership

The [capture atlas](src/main/java/atf/speech/capture/live/README.md#bounded-packet-timing-diagnostics)
separates strict native delivery from a bounded, terminal-only packet timing
trace. Production Speech owns raw device facts; the consumer owns their
optional report projection. A diagnostic row is not source or quality PASS.
