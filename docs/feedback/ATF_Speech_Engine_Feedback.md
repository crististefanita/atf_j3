# ATF Speech — tăcere, hardening și alegerea motorului

## Pe scurt

Adaptorul local există: profil pin-uit, PCM canonic, snapshot, hash-uri,
proces mărginit și JSON verificat. Contractele stabile sunt în
[README-ul Speech](../../atf-speech/README.md). Nu mai cerem existența portului
ori a adaptorului; prioritatea este robustețea dincolo de smoke-ul VAD.

## SPEECH-SILENCE-02 — robustețe dincolo de smoke

**Prioritate:** 91/100 = impact 38 + lacună 26 + lucrabil 19 + documentare 8.
**Owner:** politica VAD/ASR în Speech; corpusul și expected-ul în test.

Contractul VAD și limitele smoke-ului sunt în [README-ul Speech](../../atf-speech/README.md)
și în [corpus](../../atf-test-speech/src/test/resources/audio/README.md).

- [ ] Adăugați tăcere lungă, muzică, ventilație și zgomot impulsiv cu referințe independente.
- [ ] Probați falsurile negative VAD pe voci, accente și niveluri distincte; varianta PCM / 8 a aceleiași voci nu certifică toate vocile slabe.
- [ ] Evaluați debut/final de cuvinte și pauze interne, păstrând offset-urile originale și cuantizarea 10 ms.
- [ ] Fixați pragurile pe un set de development; raportați holdout-ul separat, fără tuning după inferență.

**Închidere:** avantajul VAD și limitele sale au probe reprezentative pentru
non-speech și vorbire reală, fără halucinații ascunse ori pierderi tăcute.

## SPEECH-ENGINE-01 — integrarea rămasă după PCM canonic

**Prioritate:** 88/100 = impact 38 + lacună 23 + lucrabil 20 + documentare 7.
**Owner:** `atf-speech`; process-unit fixtures remain in Speech test, while
acoustic oracles and acceptance fixtures remain in the consumer test source set.

- [ ] Extindeți profilul modelului typed înainte de Distil/multilingual: tipul și metadatele așteptate se verifică explicit; nu eliminați verificarea ca să accepte orice JSON.
- [ ] Extindeți mapping-ul temporal de 10 ms demonstrat la viitoare transformări/chunks; nu reutilizați implicit toleranțe sau offset-uri pentru un pipeline diferit.
- [ ] Probați crash/start parțial și eșec de cleanup simultan pe adaptorul complet, cu cauza primară păstrată.
- [ ] Păstrați stdout/stderr parțiale și un receipt structurat de eșec la timeout/output limit, cu buget; actualmente există loguri pentru procese terminate și cauza/calea artifactelor.
  The C2/J9 device investigation also reproduced a broad-run deadline failure
  in the real legacy-charset console probe; its unchanged ten-second gate passed
  in the focused 53-case run. This is not evidence of corrupt Unicode or an
  accepted startup SLA. Retain startup/partial-output diagnostics and repeat
  under declared cold/warm contention before calling the environment stable.
  Do not replace the intended error with an accepted TIMEOUT or raise the gate.
- [ ] Evaluați containment OS pentru descendenți detașați foarte rapid; proba actuală acoperă numai copiii observați. Nu declarați Job Object/kill complet garantat.
- [ ] Documentați și măsurați overshoot-ul monitorizării fișierului JSON; polling-ul nu este o cotă de disc OS.
- [ ] Probați execuția cu egress extern blocat după prefetch și repetați pe un runtime curat; faptul că JUnit nu face download nu înlocuiește această probă.
- [ ] Probați concurrent requests bounded, model/runtime modificate în timpul execuției și politica de retenție/cleanup a artifactelor externe.

**Închidere:** limitele sunt demonstrate pe formatul și lifecycle-ul declarate,
iar dovada efectivă înlocuiește afirmațiile generale.

## SPEECH-ENGINE-CHOICE-02 — default pe holdout

**Prioritate:** 86/100 = impact 33 + lacună 26 + lucrabil 19 + documentare 8.
**Owner:** evaluatorul și manifestul de benchmark.

- [ ] Comparați small.en, Distil și candidatul Sherpa pe development cu speakeri disjuncți de holdout; fixați apoi V2 orb înaintea inferenței. V1 EdAcc este deja văzut și rămâne regresie. Separați schimbarea motorului de model.
- [ ] Raportați WER și erorile critice înaintea latenței, apoi cold/warm, RTF, RAM totală și repetabilitate pe CPU țintă.
- [ ] Înregistrați și candidații respinși. Smoke-ul cu șase fișiere corelate parțial nu declară un câștigător general.
- [ ] Fixați default-ul numai după praguri prestabilite și măsurători; păstrați selecția în portul existent.

Pentru cererea streaming, [comparația locală](../ATF_Speech_Streaming_Decision.md#comparația-externă-inițială-și-condiția-de-adoptare)
separă whisper pe fișier, Nemotron/WebSocket și sherpa/Java/JNI. Candidatele
inițiale nu închideau pragurile smoke. Profilul Kroko EN le trece acum;
[CORPUS-01](ATF_Speech_Quality_Feedback.md#speech-corpus-01--de-la-smoke-la-acceptanță-reprezentativă) deține oracle-ul și V2; STREAM-02 deține acceptanța continuă, fără a dubla aici implementarea. Un profil cu mai puține erori lexicale
poate avea latență mai mare sau un protocol neacceptabil.

## SPEECH-PYTHON-01 — opțiune condiționată de benchmark

**Stare:** opțiune de arhitectură; fără prioritate de defect până la avantaj demonstrat.
**Owner:** adaptorul engine; JVM păstrează scenariile, evaluarea și auditul.

- [ ] Comparați whisper.cpp și faster-whisper pe același checkpoint EN, corpus și normalizare, cu beam/threads/quantization raportate.
- [ ] Separați cold/warm; consumați integral generatorul faster-whisper înaintea opririi cronometrului.
- [ ] Dacă avantajul justifică Python, fixați Python/CTranslate2/PyAV și distribuțiile cu hash-uri într-un mediu izolat.
- [ ] Probați protocolul versionat, crash/restart, cancel, rezultat străin/trunchiat și bugetul de output; workerul nu decide verdictul.

[Decizia de motor](../ATF_Speech_Engine_Decision.md) și
[jurnalul](../ATF_Speech_Implementation_Journal.md) păstrează recomandarea și proba actuală.

## SPEECH-PERFORMANCE-02 — cost repetat și măsurători comparabile

**Prioritate:** 90/100 = impact 37 + lacună 26 + lucrabil 19 + documentare 8.
**Owner:** execuția/proveniența în Speech; bootstrap-ul distribuției în UX-02.

Fiecare apel Whisper reverifică prin SHA runtime-ul și ASR/VAD, lansează version probe
și un proces cu model proaspăt încărcat. Audio-ul poate fi inspectat/hash-uit
în pregătire, recognizer și snapshot. Raportul nu include costul Maven din
launcher. Aceste operații sunt reale; nu sunt încă un benchmark cold/warm.
Sherpa are acum [worker persistent și replay ritmat](../ATF_Speech_Sherpa_Prototype.md),
cu intervale măsurate separat. Comparația robustă și calitatea integrală
rămân deschise; nu mai este un ToDo de simplă existență a workerului.

- [ ] Măsurați separat integritatea, I/O, load, decoder, evaluare, publicare și
  flush conform [metodologiei](../ATF_Speech_Performance.md); declarați cache-ul OS.
- [ ] Comparați sesiune verificată/worker persistent cu proces per apel,
  păstrând identitatea fișierelor, invalidarea și refuzul modificărilor. Nu
  înlocuiți SHA cu mtime și nu rehash-uiți întregul input per fereastră.
- [ ] Limitați concurența după consumul măsurat și verificați cancel/crash/restart.
  Păstrați calitatea, offset-urile și verdicturile, nu doar throughput-ul.

**Închidere:** un benchmark repetabil justifică strategia aleasă și arată
costul end-to-end, resursele și calitatea; nu există o promisiune arbitrară de viteză.
