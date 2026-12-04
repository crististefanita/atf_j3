# ATF Speech — folosire reală și incrementalitate

## Pe scurt

Feedback-ul utilizatorului pentru `tes1.mp4` a separat lipsa unei comenzi
operaționale de limitele recognizerului. Exemplul din acel test este context
furnizat de utilizator; proba reproductibilă a acestui increment folosește
clipuri mici generate din corpusul fixat, fără a pretinde rerularea acelui fișier.

## SPEECH-UX-02 — distribuție, publicare și operare reproductibilă

**Prioritate:** 92/100 = impact 38 + lacună 27 + lucrabil 19 + documentare 8.
**Owner:** normalizare, comandă și TXT/JSON în `atf-speech`; adaptorul
Reporting opțional în `atf-test-speech/src/main`; launcher în `tools/speech`.

Comanda cerută în SPEECH-UX-01 este livrată în [ghidul operațional](../execution/ATF_Speech_Usage.md).
Aici rămân distribuția, publicarea și operarea dincolo de acel smoke.

### Restanțe care nu trebuie mascate de un smoke verde

- [ ] Livrați un launcher Java preconstruit/verificat: bootstrap-ul curent cere JDK 21 și Maven și construiește izolat la fiecare lansare; măsurați pornirea rece și cache-ul validat după hash-ul surselor.
- [ ] Închideți [SPEECH-LONGFILE-01](#speech-longfile-01--durată-fără-plafon-arbitrar): lungimea clipului nu devine plafon de produs; segmentarea este internă, adaptată resurselor și fără clipping.
- [ ] Mapați explicit PTS/start delay/edit lists pentru track-urile video; segmentele actuale sunt relative la WAV-ul normalizat, nu la timeline-ul video original.
- [ ] Adăugați selecția track-ului și explicați filmele cu mai multe limbi/track-uri; profilul actual selectează primul track audio și EN.
- [ ] Probați fișiere foarte mari, disk-full, antivirus/file locks și schimbarea sursei în timpul capturii; succesul conversiei mici nu certifică aceste ramuri.
- [ ] Consolidați publicarea unui set TXT/JSON/HTML la eșec parțial. Publicarea curentă este fără overwrite, per fișier; un eșec de raport nu invalidează retroactiv TXT-ul deja publicat.
- [ ] Definiți retenția și cleanup-ul artifactelor externe; păstrarea diagnosticului nu justifică acumularea nelimitată de audio operațional.
- [ ] Probați mutarea rezultatului pe alt host și referințele `file:` în browser; o pagină servită prin HTTP poate restricționa deschiderea lor, de aceea calea completă rămâne inspectabilă.

**Închidere:** o comandă documentată, cu rezultate și erori previzibile,
funcționează pe fișierele și hosturile declarate; limitele sunt măsurate și
vizibile, fără afirmații de streaming sau acuratețe generală.

## SPEECH-LONGFILE-01 — durată fără plafon arbitrar

- **Prioritate:** 95/100 = impact 40 + lacună 28 + lucrabil 19 + documentare 8.
- **Owner:** planificarea, resursele și îmbinarea în `atf-speech/src/main`; corpusul, benchmark-ul și probele negative în `atf-test-speech/src/test`.
- Reporting prezintă politica și rezultatele, fără să decidă dimensiunea segmentelor.
- Nu este necesar un modul nou.

- Cerință explicită: nu impuneți o durată maximă arbitrară clipului; limita unei ferestre nu limitează durata totală.
- Segmentați intern când motorul ori resursele o cer.
- Profilul generat implicit este 120 s audio / 8.000.000 bytes / timeout 120 s.
- Guard-urile maxime din constructor (1800 s / 64.000.000 bytes), timeout-ul de proces și acumularea PCM/JSON în memorie sunt datorie tehnică observată în cod, nu comportament acceptat pentru fișiere lungi.
- Nu le eliminați orbește înaintea unui pipeline mărginit pe resurse.

- [ ] Introduceți un plan de procesare typed: probe media, RAM/VRAM și disc utilizabile, headroom, model, threads/concurență și estimare de throughput. Măsurați consumul real și adaptați concurența; nu presupuneți că durata determină singură memoria.
- [ ] Citiți și convertiți incremental și procesați ferestre cu memorie bounded; păstrați modelul încărcat dacă benchmark-ul justifică workerul persistent. Evitați recitirea/hash-uirea/încărcarea întregului fișier per segment.
- [ ] Preferați frontiere VAD când sunt adecvate, cu overlap controlat; reconciliați duplicările, cuvintele de la margine și offset-urile pe un timeline unic. Nu pierdeți tăcerea ori finalul clipului și nu tăiați prin `-t`.
- [ ] Înlocuiți timeout-ul global arbitrar cu cancel explicit, watchdog de lipsă de progres și bugete per etapă/segment bazate pe profilul măsurat. O limită cerută explicit de operator rămâne configurabilă și apare în receipt.
- [ ] La resurse insuficiente, reduceți fereastra/concurența sau folosiți spill pe disc în buget. Refuzați explicit numai când nu există plan fezabil ori o limită de resurse a operatorului este atinsă; fără rezultat complet aparent dintr-un prefix.
- [ ] Adăugați checkpoint/resume versionat și progres observabil; marcați rezultatele parțiale. Receipt-ul păstrează identitatea sursei, configurația, segmentele, încercările, lipsurile și motivul de oprire.
- [ ] Comparați pe același host/model cold/warm, RTF, throughput, peak RAM/VRAM, disc, latența primului text și WER/erori de frontieră pentru batch, ferestre și worker persistent. Alegeți după măsurători, fără promisiuni de performanță nedemonstrate.
- [ ] Probați clipuri peste limita actuală și ore de audio, ultimul chunk incomplet, vorbire la frontieră, pauze lungi, low-memory/disk-full/cancel și reluare; fixture-urile mari se generează în TMP, nu se adaugă în Git. Refolosiți planificarea pentru viitorul microfon, cu politică distinctă de latență/backpressure.

**Închidere:** o durată lungă nu produce singură refuz, trunchiere ori pierderi;
planul se adaptează resurselor, îmbinarea păstrează conținutul/timpul, iar
benchmark-ul documentează alegerea și costurile. Până atunci, limitarea actuală
este vizibilă în [cerințe](../architecture/ATF_Speech_Requirements.md), nu declarată rezolvată.

## Pregătire media pentru prototipul incremental

Sesiunea și decodarea locală sunt disponibile prin API Java, cu profile externe.
UX-02 păstrează distribuția/CLI-ul preconstruit: extrageți pregătirea FFmpeg
comună pentru a evita descărcarea unui model Whisper numai pentru sherpa/media.
Unificați ulterior comanda operațională prin porturi, cu INFO fără oracle,
refuzul overwrite și aceleași receipt-uri; nu creați un launcher paralel care
ascunde quality FAIL sau dublează publicarea TXT/JSON.

## LONGFILE-01 — recovery boundary needs an explicit contract

Checkpoint/resume is a design requirement, not a claim of implemented recovery.
Clarify it before combining long-file planning with persistent real-time sessions.

- A recoverable boundary must identify immutable source bytes, model/profile,
  sample ranges, committed FINAL segments and their durable receipts. A model
  loaded in memory is not a persisted recognizer/session checkpoint.
- Resume between clean committed segments is distinct from retransmitting an
  AUDIO whose acknowledgement is missing. An uncertain active session remains
  partial/failed; do not silently re-enter it under the same successful run ID.
- A new-run/recovery policy for uncertain work needs separate explicit design
  and tests. Missing device samples cannot be recreated by reading them again.
- Controlled segmentation overlap, if adopted, needs independent boundary-word,
  deduplication and timestamp oracles. It cannot hide a gap or authorize an
  uncertain retry. Preserve every final segment exactly once in the final result.
- Keep the planner/checkpoint protocol in Speech. Reporting publishes captured
  status/references and Kit scopes tests; neither reconstructs recognizer state.

This clarification does not raise any duration, latency or quality threshold,
permit implicit replay, or declare LONGFILE-01 delivered.

## SPEECH-REPORT-TMP-CONTEXT-17 — stable reader context in component comparisons

**Priority: P2 — owner:** the speech report adapter and component evidence in J3.

The J17 rendering audit of CanonicalPreparationComponentTest shows complete
volatile TMP paths in assertion titles and both comparison columns. Wrapping
works, but the execution directory dominates the contract a reader must assess.

- [ ] Use a stable purpose label and logical source/receipt identity in the
      primary comparison; explain the canonical-source/prepared-copy relation.
- [ ] Keep the original full-path equality oracle and 240-character preview.
      If exact technical paths are retained, place bounded context under a
      clearly named disclosure; do not replace an assertion with a path link.
- [ ] Add a consumer regression with a long staging root and an incorrect target:
      the report stays readable and the unchanged independent oracle still fails.

This concerns caller-supplied evidence, not table widths in the Reporting JAR.
The [navigation contract](../libraries/ATF_Large_Report_Navigation.md) separates this finding
from PCM acceptance and acoustic recognition.
