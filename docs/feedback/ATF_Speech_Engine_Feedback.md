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
**Responsabil:** `atf-speech`. Datele de test unitar pentru procese rămân în testele Speech.
Referințele acustice și datele de acceptanță rămân în sursele de test ale consumatorului.

- [ ] Extindeți profilul modelului typed înainte de Distil/multilingual: tipul și metadatele așteptate se verifică explicit; nu eliminați verificarea ca să accepte orice JSON.
- [ ] Extindeți mapping-ul temporal de 10 ms demonstrat la viitoare transformări/chunks; nu reutilizați implicit toleranțe sau offset-uri pentru un pipeline diferit.
- [ ] Probați crash/start parțial și eșec de cleanup simultan pe adaptorul complet, cu cauza primară păstrată.
- [ ] Păstrați stdout/stderr parțiale și un receipt structurat de eșec la timeout/output limit, cu buget; actualmente există loguri pentru procese terminate și cauza/calea artifactelor.
  Investigația C2/J9 a reprodus depășirea termenului în rularea extinsă a probei reale de consolă cu set de caractere vechi. În rularea restrânsă de 53 de cazuri, proba a trecut cu același prag de zece secunde. Rezultatul nu dovedește coruperea textului Unicode și nici acceptarea unui SLA de pornire. Păstrează diagnosticele de pornire și ieșirea parțială și repetă proba în condițiile declarate de concurență, la pornire la rece și la cald, înainte de a declara mediul stabil.
  Păstrează eroarea așteptată și pragul existent. Un rezultat TIMEOUT rămâne un eșec al probei.
- [ ] Evaluați containment OS pentru descendenți detașați foarte rapid; proba actuală acoperă numai copiii observați. Nu declarați Job Object/kill complet garantat.
- [ ] Documentați și măsurați overshoot-ul monitorizării fișierului JSON; polling-ul nu este o cotă de disc OS.
- [ ] Probați execuția cu egress extern blocat după prefetch și repetați pe un runtime curat; faptul că JUnit nu face download nu înlocuiește această probă.
- [ ] Probați concurrent requests bounded, model/runtime modificate în timpul execuției și politica de retenție/cleanup a artifactelor externe.

### Checkpoint proces — rezultat complet și rezultat izolat

- Reactorul implicit din auditul de referințe a oprit în Speech: patru FAIL și un ERROR în `NativeProcessTest`, cu bugetele existente de cinci secunde.
- Trei repetări ale overflow-ului au primit TIMEOUT în loc de OUTPUT_LIMIT; proba stdout/stderr a expirat, iar PID-ul probei de interrupt nu a fost observat la timp.
- Aceeași clasă, nemodificată, a trecut separat 14/14.
- Aceste rezultate nu demonstrează singure o cauză de mediu sau un SLA stabil.

- [ ] Capturați cold/warm, disponibilitatea CPU și fazele de startup/readiness
  pentru aceleași probe, înainte de clasificarea cauzei. Păstrați logul
  complet eșuat și rularea izolată; nu acceptați TIMEOUT în loc de overflow
  și nu măriți bugetul ca să obțineți verde.
- [ ] Separați acest startup de copil JVM de exchange deadline-ul Sherpa
  după 22/48 evaluări development. Nu sunt aceeași fază și nu justifică
  replay automat sau comparația WER a unui corpus incomplet.

- Reverificarea controlului JFK pe sursa reconciliată are două PASS și un startup TIMEOUT la BASELINE; prima selecție avea 3/3 în fiecare renderer.
- Worker stderr păstrează încărcarea encoder/decoder/joiner, iar adaptorul încadrează cauza în startup, cu bugetul existent 30 s.
- Mesajul interior generic „exchange deadline” nu trebuie interpretat automat ca request AUDIO de 5 s.
- Probe permanente pentru delimitarea READY/AUDIO/FINISH și diagnostice cu faza, bugetul efectiv și elapsed rămân necesare înainte de o concluzie de stabilitate.

**Închidere:** limitele sunt demonstrate pe formatul și lifecycle-ul declarate,
iar dovada efectivă înlocuiește afirmațiile generale.

<a id="speech-engine-choice-02--default-pe-holdout"></a>
## SPEECH-ENGINE-CHOICE-02 — reținere pe implicită

**Prioritate:** 98/100 = impact 40 + lacună 30 + lucrabil 20 + documentare 8.
**Owner:** evaluatorul și manifestul de benchmark.

- [ ] Comparați small.en, Distil și candidatul Sherpa pe development cu speakeri disjuncți de holdout; fixați apoi V2 orb înaintea inferenței. V1 EdAcc este deja văzut și rămâne regresie. Separați schimbarea motorului de model.
- [ ] Raportați WER și erorile critice înaintea latenței, apoi cold/warm, RTF, RAM totală și repetabilitate pe CPU țintă.
- [ ] Înregistrați și candidații respinși. Smoke-ul cu șase fișiere corelate parțial nu declară un câștigător general.
- [ ] Fixați default-ul numai după praguri prestabilite și măsurători; păstrați selecția în portul existent.

- [Development-ul disjunct](../assessment/ATF_Speech_Reference_Study.md) este pregătit și executat pentru trei valori EOF.
- Niciuna nu justifică adoptarea: două au 48/48 quality FAIL, a treia pierde 26 evaluări după deadline.
- Păstrați aceste rezultate respinse; nu comparați o rată 22/48 cu una 48/48.
- Nu mai este un ToDo de simplă creare a corpusului, micro-WER-ului sau separării V2.

- [ ] Preregistrați următorul decoder/model și criteriile pe development-ul
  existent: aceleași audio/referințe, 48/48 rezultate, zero erori tehnice,
  WER per clip și pe condiție, negații/numere și cost CPU/RSS. Separați o
  îmbunătățire reală de schimbarea normalizării sau a tokenurilor oracle.
- [ ] Extindeți diagnosticul EOF numai pe finaluri independente și cazuri
  development justificate. Controlul JFK trece deja toate cele trei valori
  la 0,15, inclusiv ultimul token; nu demonstrează remedierea erorilor EdAcc.
  T=141/chunk=128 rămâne o ipoteză, fără retry sau adoptare după rata parțială.
- [ ] Abia după review-ul referințelor fixați profilul și evidence-ul ales,
  apoi deschideți V2 prin gate-ul explicit. Nu folosiți V2 ca development.

- Pentru cererea streaming, [comparația locală](../assessment/ATF_Speech_Streaming_Decision.md#comparația-externă-inițială-și-condiția-de-adoptare) separă whisper pe fișier, Nemotron/WebSocket și sherpa/Java/JNI.
- Candidatele inițiale nu închideau pragurile smoke.
- Profilul Kroko EN le trece acum; [CORPUS-01](ATF_Speech_Quality_Feedback.md#speech-corpus-01--de-la-smoke-la-acceptanță-reprezentativă) deține oracle-ul și V2; STREAM-02 deține acceptanța continuă, fără a dubla aici implementarea.
- Un profil cu mai puține erori lexicale poate avea latență mai mare sau un protocol neacceptabil.

## SPEECH-PYTHON-01 — opțiune condiționată de benchmark

**Stare:** opțiune de arhitectură; fără prioritate de defect până la avantaj demonstrat.
**Owner:** adaptorul engine; JVM păstrează scenariile, evaluarea și auditul.

- [ ] Comparați whisper.cpp și faster-whisper pe același checkpoint EN, corpus și normalizare, cu beam/threads/quantization raportate.
- [ ] Separați cold/warm; consumați integral generatorul faster-whisper înaintea opririi cronometrului.
- [ ] Dacă avantajul justifică Python, fixați Python/CTranslate2/PyAV și distribuțiile cu hash-uri într-un mediu izolat.
- [ ] Probați protocolul versionat, crash/restart, cancel, rezultat străin/trunchiat și bugetul de output; workerul nu decide verdictul.

[Decizia de motor](../assessment/ATF_Speech_Engine_Decision.md) și
[jurnalul](../execution/ATF_Speech_Implementation_Journal.md) păstrează recomandarea și proba actuală.

## SPEECH-PERFORMANCE-02 — cost repetat și măsurători comparabile

**Prioritate:** 90/100 = impact 37 + lacună 26 + lucrabil 19 + documentare 8.
**Owner:** execuția/proveniența în Speech; bootstrap-ul distribuției în UX-02.

- Fiecare apel Whisper reverifică prin SHA runtime-ul și ASR/VAD, lansează version probe și un proces cu model proaspăt încărcat.
- Audio-ul poate fi inspectat/hash-uit în pregătire, recognizer și snapshot.
- Raportul nu include costul Maven din launcher.
- Aceste operații sunt reale; nu sunt încă un benchmark cold/warm.
- Sherpa are acum [worker persistent și replay ritmat](../assessment/ATF_Speech_Sherpa_Prototype.md), cu intervale măsurate separat.
- Comparația robustă și calitatea integrală rămân deschise; nu mai este un ToDo de simplă existență a workerului.

- [ ] Măsurați separat integritatea, I/O, load, decoder, evaluare, publicare și
  flush conform [metodologiei](../assessment/ATF_Speech_Performance.md); declarați cache-ul OS.
- [ ] Comparați sesiune verificată/worker persistent cu proces per apel,
  păstrând identitatea fișierelor, invalidarea și refuzul modificărilor. Nu
  înlocuiți SHA cu mtime și nu rehash-uiți întregul input per fereastră.
- [ ] Limitați concurența după consumul măsurat și verificați cancel/crash/restart.
  Păstrați calitatea, offset-urile și verdicturile, nu doar throughput-ul.

**Închidere:** un benchmark repetabil justifică strategia aleasă și arată
costul end-to-end, resursele și calitatea; nu există o promisiune arbitrară de viteză.

<a id="speech-process-boundary-03--terminal-structured-output-budget"></a>
## SPEECH-PROCESS-BOUNDARY-03 — bugetul terminalului structured-output

**Prioritate: 88/100** = impact 37 + decalaj 25 + acționabil 18 + documentație 8. **Proprietar:**
BoundedProcess în Speech, cu regresiile sale native/process.

- BoundedProcess actual verifică dimensiunea structured-file înainte de waitFor, dar se întrerupe după ieșirea din proces și scurgerea completă fără o verificare finală a dimensiunii.
- Un copil real controlat creează 4.096 de octeți între ultima verificare a dimensiunii și ieșire; bugetul structurat declarat este de 64 de octeți și rulează returnează ieșirea 0.
- Cusătura ceasului existentă package-local fixează această ordine; nu este o măsurare a performanței.
- Nu a fost pornit niciun model ASR sau dispozitiv audio.

- Ulterior, WhisperJson respinge independent ieșirea supradimensionată.
- Prin urmare, această dovadă demonstrează o încălcare a contractului process-boundary, nu un PASS de recunoaștere fals observat.
- Păstrați protecția din aval.

- [ ] Revalidați rezultatul structurat al terminalului înainte de a reveni cu succes, păstrând în același
  timp eșecul original stdout/stderr și semantica de curățare deținută.
- [ ] Adăugați cazuri deterministe creation/growth-at-exit, exact-boundary, nonzero-exit și simultane
  diagnostic-failure. Nu măriți bugetele și nu încercați din nou.
- [ ] Indicați cu precizie domeniul de sondare: o verificare finală nu poate garanta o cotă de disc al
  sistemului de operare sau nu poate preveni orice depășire tranzitorie în timpul execuției copil.

Dovada: structured-race.log sub j3-host-run-c79f1aaffbba în TMP; Sursă de vorbire compilată curentă, copil
real, cusătură de ceas configurată, fără modificări de sursă.
