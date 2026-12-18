# ATF Speech — folosire reală și incrementalitate

## Pe scurt

Comanda pentru fișiere acoperă transcrierea locală și publicarea. Clipurile din corpusul fixat susțin verificări repetabile ale traseului. Măsoară separat calitatea recunoașterii față de o referință independentă.

## SPEECH-UX-02 — distribuție, publicare și operare reproductibilă

**Prioritate:** 92/100 = impact 38 + lacună 27 + lucrabil 19 + documentare 8.
**Owner:** normalizare, comandă și TXT/JSON în `atf-speech`; adaptorul
Reporting opțional în `atf-test-speech/src/main`; launcher în `tools/speech`.

Comanda cerută în SPEECH-UX-01 este livrată în [ghidul operațional](../execution/ATF_Speech_Usage.md).
Aici rămân distribuția, publicarea și operarea dincolo de acel smoke.

### Restanțe și îmbunătățiri verificate

În J1, observația rămâne disponibilă chiar dacă o verificare ulterioară eșuează. J4 compară informațiile documentate cu implementarea. J7 califică punctele de intrare ale platformelor într-un spațiu de lucru izolat. În J3, verificarea urmărește lansarea izolată și recuperarea ieșirilor deja scrise după un eșec ulterior. [Punctele de control J1](https://github.com/crististefanita/atf_j1/blob/816d18d30d35f67820ec8022676e10acd39babfd/atf-test-practice-shop/docs/journeys/README.md) · [Verificările factuale J4](https://github.com/crististefanita/whist/blob/7729f1a9dea222c62aef12660b67ca668a78ce43/docs/game/README.md) · [Ghidurile de execuție J7](https://github.com/crististefanita/chess/blob/b7e02dc7a32403ca54ce3980194127d761de176c/docs/testing/execution/README.md)

- [ ] Livrați un launcher Java preconstruit/verificat: bootstrap-ul curent cere JDK 21 și Maven și construiește izolat la fiecare lansare; măsurați pornirea rece și cache-ul validat după hash-ul surselor.
- [ ] Închideți [SPEECH-LONGFILE-01](#speech-longfile-01--durată-fără-plafon-arbitrar): lungimea clipului nu devine plafon de produs; segmentarea este internă, adaptată resurselor și fără clipping.
- [ ] Mapați explicit PTS/start delay/edit lists pentru track-urile video; segmentele actuale sunt relative la WAV-ul normalizat, nu la timeline-ul video original.
- [ ] Adăugați selecția track-ului și explicați filmele cu mai multe limbi/track-uri; profilul actual selectează primul track audio și EN.
- [ ] Probați fișiere foarte mari, disk-full, antivirus/file locks și schimbarea sursei în timpul capturii; succesul conversiei mici nu certifică aceste ramuri.
- [x] Construiește launcherele izolate pentru fișiere, Web și corpus din reactorul Maven actual și afișează căile ieșirilor finalizate înainte ca o etapă ulterioară să poată eșua.
- [ ] Stabilește dacă TXT, JSON și HTML au nevoie de un contract comun de publicare. Contractul actual publică fiecare fișier separat.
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
- Profilul Whisper generat stabilește un buget de 7.200 s pentru recunoaștere, o durată audio maximă de 7.200 s și o intrare de cel mult 512.000.000 de octeți. [Generatorul profilului](../../tools/speech/Prepare-SpeechRuntime.ps1)
- Motorul aplică limitele declarate fiecărei invocări. Limitele profilului și stocarea PCM/JSON în memorie încă restrâng procesarea fișierelor lungi. [Configurația Whisper](../../atf-speech/src/main/java/atf/speech/whisper/WhisperSettings.java)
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

<a id="longfile-01--recovery-boundary-needs-an-explicit-contract"></a>
## LONGFILE-01 — limita de recuperare necesită un contract explicit

Checkpoint/resume este o cerință de proiectare, nu o revendicare de recuperare implementată. Clarificați-l
înainte de a combina planificarea long-file cu sesiunile persistente real-time.

- O graniță recuperabilă trebuie să identifice octeții sursă imutabili, model/profile, intervalele de
  mostre, segmentele FINALE angajate și chitanțele lor durabile. Un model încărcat în memorie nu este un
  punct de control recognizer/session persistent.
- Reluarea între segmentele comise curate este diferită de retransmiterea unui AUDIO a cărui confirmare
  lipsește. O sesiune activă incertă rămâne partial/failed; nu îl re-enter în tăcere sub același ID de
  rulare cu succes.
- O politică new-run/recovery pentru lucrări incerte necesită proiectare explicită și teste separate.
  Mostrele de dispozitiv lipsă nu pot fi recreate citindu-le din nou.
- Suprapunerea controlată a segmentării, dacă este adoptată, necesită boundary-word independente,
  deduplicare și oracole de marcare temporală. Nu poate ascunde o lacună sau nu poate autoriza o
  reîncercare incertă. Păstrați fiecare segment final exact o dată în rezultatul final.
- Păstrați protocolul planner/checkpoint în vorbire. Reporting publică testele capturate status/references
  și Kit Scopes; nici unul nu reconstruiește starea de recunoaștere.

Această clarificare nu ridică nicio durată, latență sau prag de calitate, nu permite reluarea implicită și
nici nu declară LONGFILE-01 livrat.

<a id="speech-report-tmp-context-17--stable-reader-context-in-component-comparisons"></a>
## SPEECH-REPORT-TMP-CONTEXT-17 — context stabil de citire în compararea componentelor

**Prioritate: P2 — proprietar:** adaptorul pentru raportul de vorbire și dovezile componentei în J3.

Auditul de randare J17 al CanonicalPreparationComponentTest arată căi TMP volatile complete în titlurile
afirmațiilor și ambele coloane de comparație. Ambalarea funcționează, dar directorul de execuție domină
contractul pe care un cititor trebuie să-l evalueze.

- [ ] Utilizați o etichetă de scop stabilă și o identitate logică source/receipt în comparația primară;
  explicați relația canonical-source/prepared-copy.
- [ ] Păstrați oracolul original al egalității full-path și previzualizarea de 240 de caractere. Dacă se
  păstrează căile tehnice exacte, plasați contextul delimitat sub o dezvăluire denumită clar; nu înlocuiți
  o aserțiune cu o legătură de cale.
- [ ] Adăugați o regresie a consumatorului cu o rădăcină lungă și o țintă incorectă: raportul rămâne
  lizibil și oracolul independent neschimbat eșuează în continuare.

Aceasta se referă la dovezile caller-supplied, nu la lățimea tabelului din JAR Reporting. [contract de
navigatie](../governance/libraries/ATF_Large_Report_Navigation.md) separă această constatare de acceptarea PCM și
recunoașterea acustică.
