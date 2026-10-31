# ATF Speech — tăcere, hardening și alegerea motorului

## Pe scurt

Adaptorul local există: configurație strictă, PCM canonic, snapshot, hash-uri,
proces mărginit și JSON verificat. Contractele stabile sunt în
[README-ul Speech](../../atf-speech/README.md). Nu mai cerem existența portului
ori a adaptorului; prioritatea este lacuna acustică observată pe tăcere.

## SPEECH-SILENCE-01 — output invalid pe tăcere reală

**Prioritate:** 96/100 = impact 40 + lacună 29 + lucrabil 20 + documentare 7.
**Owner:** profilul de inferență și protocolul din `atf-speech`; corpus/acceptanță
în `atf-test-speech`.

### Dovada reproductibilă

whisper.cpp 1.9.5 / b5454, `base.en` SHA-256
`a03779c86df3323075f5e796cb2ce5029f00ec8869eee3fdfb897afe36c6d002`,
CPU, patru fire, beam/best-of 1, temperature 0, fără GPU/fallback.
`silence.wav` are 32000 frame-uri mono / 16000 Hz, deci 2000 ms.

Output-ul nativ este `[BLANK_AUDIO]`, cu segment 0–10000 ms.
`WhisperJson` îl refuză ca `INVALID_OUTPUT`; E2E-ul rămâne ERROR/FAIL în ambele
renderere verificate. Componenta de refuz verde nu închide această problemă.

### Criterii de închidere

- [ ] Stabiliți separat vorbirea, evenimentele non-speech ale modelului și textul halucinat; păstrați output-ul brut și politica versionată.
- [ ] Evaluați un boundary VAD/speech-presence real pe tăcere, zgomot și vorbire slabă; probați și falsurile negative, nu doar PCM zero.
- [ ] Investigați intervalele modelului pe padding/window; nu clamp-ați 10000 la 2000 ms pentru a produce un PASS aparent.
- [ ] Nu ștergeți tokenuri/text prin regex ca substitut pentru o politică explicată și probe independente. Orice cuvânt inventat rămâne observabil.
- [ ] Păstrați parserul strict pentru intervale imposibile și output străin; un eveniment fără poziție validă nu primește un timestamp inventat.
- [ ] După corecție, toate cele trei fișiere din E2E trebuie să treacă individual și prin suită, cu zero inserții pe tăcere.
- [ ] Mutați guard-ul parserului pe output determinist invalid când pinul acustic nu mai reproduce defectul; nu conservați un test care cere ca motorul să rămână defect.
- [ ] Extindeți proba cu tăcere lungă, pauze, zgomot și muzică, păstrând distincția între lipsa vorbirii și lipsa unui denominator WER.

**Închidere:** tăcerea este tratată corect acustic și semantic; JSON invalid
este în continuare refuzat, iar raportul arată output-ul real și politica aplicată.

## SPEECH-ENGINE-01 — integrarea rămasă după PCM canonic

**Prioritate:** 88/100 = impact 38 + lacună 23 + lucrabil 20 + documentare 7.
**Owner:** `atf-speech`; oracolele și fixture-urile rămân în consumer.

- [ ] Adăugați decodare/resampling/downmix ca boundary explicit pentru formatele cerute, cu hash-ul original, pașii de transformare și coordonatele temporale păstrate.
- [ ] Extindeți profilul modelului typed înainte de Distil/multilingual: tipul și metadatele așteptate se verifică explicit; nu eliminați verificarea ca să accepte orice JSON.
- [ ] Separați load, decoder/inference și output; timpul procesului rece actual nu poate deveni timp pur de inferență.
- [ ] Justificați și probați politica de cuantizare a timestamp-urilor: parserul curent permite 20 ms terminali peste durata audio. Fixați unitățile și cazurile de limită, fără toleranțe mărite pentru un rezultat verde.
- [ ] Probați crash/start parțial și eșec de cleanup simultan pe adaptorul complet, cu cauza primară păstrată.
- [ ] Păstrați stdout/stderr parțiale și un receipt structurat de eșec la timeout/output limit, cu buget; actualmente există loguri pentru procese terminate și cauza/calea artifactelor.
- [ ] Evaluați containment OS pentru descendenți detașați foarte rapid; proba actuală acoperă numai copiii observați. Nu declarați Job Object/kill complet garantat.
- [ ] Documentați și măsurați overshoot-ul monitorizării fișierului JSON; polling-ul nu este o cotă de disc OS.
- [ ] Probați execuția cu egress extern blocat după prefetch și repetați pe un runtime curat; faptul că JUnit nu face download nu înlocuiește această probă.
- [ ] Probați concurrent requests bounded, model/runtime modificate în timpul execuției și politica de retenție/cleanup a artifactelor externe.

**Închidere:** limitele sunt demonstrate pe formatul și lifecycle-ul declarate,
iar dovada efectivă înlocuiește afirmațiile generale.

## SPEECH-ENGINE-CHOICE-02 — default pe holdout

**Prioritate:** 86/100 = impact 33 + lacună 26 + lucrabil 19 + documentare 8.
**Owner:** evaluatorul și manifestul de benchmark.

- [ ] Comparați small.en, Distil și un candidat sherpa-onnx/Parakeet pe același holdout; separați schimbarea motorului de schimbarea modelului.
- [ ] Raportați WER și erorile critice înaintea latenței, apoi cold/warm, RTF, RAM totală și repetabilitate pe CPU țintă.
- [ ] Înregistrați și candidații respinși. Smoke-ul base.en cu două clipuri corecte nu declară un câștigător general.
- [ ] Fixați default-ul numai după praguri prestabilite și măsurători; păstrați selecția în portul existent.

## SPEECH-PYTHON-01 — numai după avantaj demonstrat

**Prioritate:** 72/100 = impact 25 + lacună 22 + lucrabil 18 + documentare 7.
**Owner:** adaptorul engine; JVM păstrează scenariile, evaluarea și auditul.

- [ ] Comparați whisper.cpp și faster-whisper pe același checkpoint EN, corpus și normalizare, cu beam/threads/quantization raportate.
- [ ] Separați cold/warm; consumați integral generatorul faster-whisper înaintea opririi cronometrului.
- [ ] Dacă avantajul justifică Python, fixați Python/CTranslate2/PyAV și distribuțiile cu hash-uri într-un mediu izolat.
- [ ] Probați protocolul versionat, crash/restart, cancel, rezultat străin/trunchiat și bugetul de output; workerul nu decide verdictul.

[Decizia de motor](../ATF_Speech_Engine_Decision.md) și
[jurnalul](../ATF_Speech_Implementation_Journal.md) păstrează recomandarea și proba actuală.
