# ATF Speech — streaming și captură explicită

## Pe scurt

- Microfonul și ieșirea sistemului Windows selectată au un adaptor WASAPI izolat explicit și o compoziție persistent-session.
- [atlasul dispozitivului](../audio/ATF_Speech_Device_Capture.md) deține contracte implementate.
- Continuitatea fizică, calitatea acustică independentă și latența susținută rămân criterii de acceptare separate.
- Testele implicite nu ating dispozitivele; captura eșuată nu devine niciodată o transcriere completă.

## SPEECH-STREAM-02 — sesiune persistentă și text incremental verificabil

**Prioritate:** 94/100 = impact 39 + lacună 27 + lucrabil 20 + documentare 8.
**Owner:** sesiunea/adaptorul în `atf-speech/src/main`; compoziția auditului în
main-ul consumerului; replay, oracole și JUnit în test.

Contractele implementate sunt în [atlasul sherpa](../assessment/ATF_Speech_Sherpa_Prototype.md):
worker persistent izolat, sesiuni independente, partial/final, EOF/cancel,
proveniență, replay accelerat/ritmat și audit Extent/fallback. CONFIG-02 este
rezolvată prin cititorul strict comun; nu mai este prerequisite activă.

- Cele cinci eșecuri corelate ale profilului vechi sunt închise în smoke: Kroko EN 2025-08-06 recunoaște corect cuvintele, iar politica nativă păstrează capitalizarea/punctuația fără un al doilea formatter.
- Raw-ul, referințele, pragurile, politica WER și integritatea granițelor rămân neschimbate.
- Contractele și reproducerea vechi/nou sunt în [atlas](../assessment/ATF_Speech_Sherpa_Prototype.md#formatting-and-refusal-policy).
- Nu mai este ToDo să reparăm `to day` prin rescriere literală sau după expected.

- [atlas de pornire](../assessment/ATF_Speech_Sherpa_Prototype.md#guest-startup-investigation) deține familia de modele schema-3 implementată, copil canonic JSON, termen de schimb absolut și urmă de fază mărginită partajată.
- Adversarii funcționali își pregătesc codecul de control real înainte de READY; nu se livrează nicio încălzire de unică folosință sau reîncercare.
- Paisprezece regresii de conexiune acoperă startup/requests tipizat, fără reluare și depășire de diagnosticare cu întârziere în timpul ÎNCHIS.
- Acele lacune de cod nu mai sunt implementări separate ToDos.

- [ ] Stabiliți pornirea la rece și comportamentul request/cleanup sub presiunea declarată a oaspeților.
  Măsurătorile ABBA model-construction arată o reducere a costurilor explicit-family, nu un SLA universal.
  Prima matrice explicit/YAML înregistrează încă un TIMEOUT de 30000 ms la CREATING_RECOGNIZER; se retine.
  Matricea finală canonical-JSON are 12/12 lucrători PREGĂTIT, șase de calitate și patru session/timing
  PASS per randament. Păstrați acele rezultate finite împreună cu rezultatele de fază, stderr, politica
  CPU și per-case. Nu atribuiți Extent/fallback o sursă sau eșec de pornire a lucrătorului fără dovezi
  cauzale.
- [ ] Închideți diferența anterioară a ciclului de viață pressure-run: o eroare a schimbului a lăsat cazuri
  ulterioare pentru un proprietar invalid; un alt a finalizat comparațiile, dar a eșuat ÎNCHIS. Adaptorul
  păstrează acum incertitudinea de diagnosticare tardivă overflow/termination, dar acea regresie
  deterministă nu este experimentul complet de presiune. Păstrați vizibile eroarea principală, sănătatea
  proprietarului și acceptarea lipsă. Niciun AUDIO/FINISH nesigur nu este retrimis și niciun buget nu este
  mărit.
- [ ] Repetați calitatea și latența împreună pe corpus extins: cuvinte tăiate
  la frontiere, numere/nume/negații, vorbire continuă și pauze lungi. Nu
  extrapolați cele trei replay-uri ritmate la p95/SLA sau microphone.
- [ ] Definiți endpointing/VAD și rotația bounded pentru audio continuu;
  buffer gol nu este EOF, iar resursele nu justifică drop sau replay ascuns.
- [ ] Extindeți probele de presiune pe ingress/pipe blocat, crash JNI,
  concurență refuzată și cleanup simultan, cu containment declarat.
- [ ] Măsurați separat hash/startup, sesiune caldă, backlog, peak RSS și
  publicare/flush. Bugetele operatorului se fixează înaintea inferenței.

**Închidere:** același profil trece împreună calitatea, non-speech,
continuitatea și bugetele declarate. Lifecycle PASS nu compensează calitatea
FAIL. Captura fizică are criterii separate mai jos.

## SPEECH-MICROPHONE-01 — captură și transcript final fără pierderi ascunse

**Prioritate:** 98/100 = impact 40 + gap 29 + acționabil 20 + documentație 9. **Proprietar:** producție
capture/ASR compoziție în Speech principal; proiecție în principal de consum; JUnit, dispozitive de fixare
și oracole independente în test.

Setările implementate, selecția endpoint/direction, conversia partajată, start/STOP/cancel, ingress/pipe
delimitat, diagnosticarea tipărită, curățarea nativă și dovada count/hash aparțin [atlasul
surselor](../../atf-speech/src/main/java/atf/speech/capture/live/README.md). Worker-control și negativele
de proces acoperă ieșirea falsă EOF/zero, primirea defectuoasă, loss/overflow, conductă blocată, expirarea
timpului, eșecul stop/close nativ, întreruperea și STOP cursa unui lucrător eșuat. Acestea nu sunt
physical-device PASS.

<a id="remaining-criteria"></a>
### Criteriile rămase

- [ ] Închideți microfonul și continuitatea loopback-ului în acest oaspete VirtualBox 7.2.22. Prima matrice
  curentă respinge douăsprezece încercări de sursă; opt au observat lacune de intrare Java sub tamponul
  nativ de 100 ms și patru îl depășesc. Un experiment cu sunet Java limitat zero-render/preroll respinge
  în continuare ambele surse și nu este livrat. Noul următor delimitat măsoară Start entry/return și
  primul pachet observat; Timpul host/backend rămâne nemăsurat. [atlasul
  oaspeților](../audio/ATF_Speech_Device_Capture.md#guest-continuity-evidence-beyond-java-scheduling)
  definește următoarea urmărire host/guest-correlated Audio/HDA/timing. Operatorul confirmă gazda Windows
  11 Home 10.0.26300, WASAPI/HostAudioWas, ieșire Realtek, intrare Intel Smart Sound și HDA/STAC9221.
  Rates/buffers și sincronizarea gazdei corelate rămân nemăsurate; operatorul confirmă că VBox.log nu este
  mapat în oaspeți, iar crearea sesiunii ETW pentru invitatul deținut este refuzată; loopback-ul
  invitaților nu este întregul mix de gazdă. Nu revendicați o cauză unică a șoferului, adăugați o politică
  duplex nedovedită, suprimați semnalizările, măriți termenele limită, opriți încărcăturile de lucru care
  nu au legătură sau redați un prefix. Matricea finală este înregistrată separat în jurnal; livrare finită
  izolată nu este o acceptare continuă a continuității. Testele de microfon din 2026-11-08 au reprodus
  discontinuitatea nativă la tampon de 100 și 250 ms. Încercarea larger-buffer a atins secvența de pachete
  36 și a respins prefixul, chiar dacă căderile de coadă au fost zero. Nu promovați schimbarea tamponului.
  Utilizați pozițiile de pachete native reținute și valorile ceasului pentru a alinia o nouă urmărire
  host/guest înainte de a încerca o remediere. O proaspătă sondă guest-only a respins pachetul 20 cu
  tampon implicit de 100 ms. Decalajul maxim observat de intrare a fost de 49,864 ms, iar scăderile în
  coadă au fost zero. Exportul de metadate este pregătit. Asociați o nouă lansare invitată cu o fereastră
  WPR gazdă folosind ID-ul partajat înainte de încheierea colecției, apoi verificați acoperirea markerului
  și incertitudinea clock-offset înainte de a atribui discontinuitatea sau de a încerca o remediere
  nativă.
- [ ] Finalizați comparația de programare preparation/native-open și host/guest părinte. [atlas de
  sincronizare a
  pachetelor](../audio/ATF_Speech_Device_Capture.md#packet-timing-investigation-and-inaccessible-host-evidence)
  deține acum Start entry/return, întârzierea primului pachet, pachetul respins brut delimitat, apelurile
  event/clock-service divizate și diagnosticarea Extent/fallback în linie. Acestea sunt mecanisme livrate,
  nu implementare deschisă ToDos. Urmărirea divizată separă o așteptare lungă de eveniment de serviciul de
  ceas scurt; un ceas ABBA - prima variantă încă se defectează și nu este livrat. O chitanță nativă a
  terminalului reținută după un timeout de transport este acum context secundar cu proiecția JSON; patru
  negative interzic înlocuirea TIMEOUT sau acceptarea unui prefix. Pornirile ETW pentru invitați sunt
  refuzate și gazda VBox.log nu este mapată în invitat; păstrați acest decalaj de dovezi explicit. [pachet
  de diagnostic gazdă](../../tools/speech/diagnostics/README.md) furnizează acum colecția WPR/VBox,
  recuperarea interrupted-owner și exportul explicit pentru invitați metadata-only. Se livrează validarea
  Preparation/profile și teste de ciclu de viață controlat; colectați de fapt pe gazdă, examinați ETL
  loss/coverage, stabiliți incertitudinea clock-offset și corelați o nouă încercare unchanged-gate J3. Nu
  redeschideți pregătirea scriptului ca implementare ToDo și nu marcați gazda acquisition/causality
  finalizată. Contextul de fază Sherpa și dovada sursă READY/count/hash/STOP își păstrează propriile
  porți. Numai READY_PUBLISHED nu dovedește primirea la timp a părinților. Experimentele anterioare de
  sondare, programare, cronometru și dispatcher-cache nu au stabilit nicio soluție generală. Un timeout de
  pornire nu este măsurat pierderea PCM sau un defect de redare.
- [x] Corelați eșecul sursei cu sesiunea sa ASR înainte de primul parțial. Artefactul de eșec în timp real
  înregistrează acum identitatea expusă după DESCHIS, mostre confirmate și URI-ul de primire a
  terminalului și SHA-256 atunci când sunt disponibile. Eșecul înainte de PCM și după un parțial, ambele
  păstrează eroarea sursă inițială și anulează aceeași sesiune. Legăturile artefactelor existente și
  exportul invitaților transportă metadatele eșecului.
- [ ] Demonstrați calitatea acustică a microfonului cu vorbire independentă, atestată, comparație
  pauses/noise și complete-text. Fumul de livrare a microfonului fizic finit a trecut, dar nu certifică
  inteligibilitatea. Sondele de redare controlate pentru ambele surse păstrează referința sintetică
  originală și WER maxim 0,15; defectarea sursei împiedică un rezultat de calitate în loc să inventeze
  PASS. O sondă de microfon necesită o cale reală speaker-to-microphone; atestă rutarea Java
  Sound/default-output înainte de a atribui o transcriere goală sau greșită exclusiv ASR. Această sondă
  sintetică finită nu înlocuiește vorbirea umană transcrisă independent și rezistența reprezentativă.
- [ ] Extindeți probele fizice la refuzul permisiunii, format neacceptat, dispozitiv removal/change,
  suspendare, tăcere lungă și rapid stop/cancel. Acoperirea tip binding/fixture nu este experimentul fizic
  corespunzător.
- [ ] Măsurați pornirea cold/warm, stop tail, întârzierea source-to-caption, vârful RSS și ambele surse
  independente aflate în conflict declarat CPU. Regresiile QPC rămân raw/unreliable, nu marcajele de timp
  reparate. Fumul finit scurt și bugetul separat de 1000 ms ASR-final nu sunt un p95/SLA. Alte
  implementări deținute pot rula simultan pe această gazdă; niciun proces care nu are legătură nu poate fi
  oprit pentru a trece la un etalon de referință.
- [ ] Adăugați rotația endpointing/utterance delimitată și reținerea operatorului pentru utilizare
  continuă. Ambele tipuri de sursă sunt acceptate ca proprietari separati, fără amestecare implicită,
  anulare a ecoului, separarea difuzoarelor sau revendicări all-output.

#### Handoff către implementarea VM — captura host/guest din 2026-11-01

**Constatare fermă:** pregătirea J3 a trecut, iar WPR a pornit după corectarea
selectorului de profil din `.Light.Memory` în `.Light`. Fereastra host de 180 s
a ajuns la `HOST_WINDOW_END`; statusul WPR a raportat 0 evenimente pierdute.
O probă guest nu a fost confirmată în acea fereastră, deci run-ul nu demonstrează
continuitatea sau cauza audio din VM.

**Defect de închidere:**

- `wpr -stop` a depășit deadline-ul nativ de 60 s; colectorul a anulat numai instanța proprie și a păstrat starea `FAILED`.
- ETL-ul principal nu este o captură completă.
- Fișierele temporare au permis un merge recuperat și parsarea a 1.810.819 evenimente cu 0 pierdute pe 190 s.
- Rezultatul rămâne salvage diagnostic și nu schimbă verdictul receipt-ului.

**Acțiuni pentru ownerul VM:**

- Pregătește în VM configurația și o singură probă device deja compilată înainte
  de fereastra host; nu construi și nu descărca modele în fereastra de măsurare.
- Pornește proba după `ATF_HOST_TRACE_READY`, apoi exportă directorul exact cu
  același `ATF_CORRELATION_ID`. Atașează artefactul guest și receipt-ul host
  împreună; nu deduce corelarea din timestamp-uri aproximative.
- Repară calea de stop astfel încât salvarea să se încheie în deadline-ul
  documentat, sau propune un deadline măsurat și explicit bounded. Timeout-ul,
  cancelul ori ETL-ul doar recuperat trebuie să rămână `FAILED/PARTIAL`.
- Închide handoff-ul numai cu receipt `COLLECTED`, ETL final parsabil, status
  de pierderi verificat, snapshot-uri VBox înainte/după și probă guest exportată
  pe același ID. Abia apoi se evaluează offsetul/driftul ceasurilor și cauzalitatea.

Detaliile și hash-ul ETL-ului recuperat sunt în [jurnalul implementării](../execution/ATF_Speech_Implementation_Journal.md).

**Închidere:** aceleași profile declarate trec continuitate fizică, calitate independentă, porți complete
tail/cleanup și resource/latency împreună. Un raport de captură negativ demonstrează respingerea sinceră,
transcrierea live neacceptată. Creșterea concomitentă Kroko/native-text a închis fostele cinci defecțiuni
de fum; captura nu redeschide acel criteriu rezolvat.

## SPEECH-SPEAKER-01 — schimbarea vocii și segment nou

**Prioritate:** 86/100 = impact 37 + lacună 29 + lucrabilitate 12 + documentare 8.
**Owner:** segmentarea locală în `atf-speech`; fixture-uri/oracole multi-vorbitor
și probe component/E2E în `atf-test-speech/src/test`. Cerința este deschisă.

Scopul este să detectăm o schimbare suficient de sigură a vocii și să începem
un nou segment de vorbitor pentru textul incremental EN. Nu deducem identitatea
reală a persoanei și nu tratăm limita de vorbitor drept punct sau final de
propoziție. Acestea sunt decizii diferite. Păstrăm inferența locală; înainte
de a adăuga un runtime, comparăm opțiuni pretrained existente și costul lor.
Nu antrenăm un model nou în acest increment.

- [ ] Separă regulile de segmentare de recunoașterea lexicală și de punctuație.
  O decizie incertă nu inventează eticheta unei persoane și nu pierde cuvinte.
- [ ] Component-test cu dovezi mocked: aceeași voce fără limită falsă;
  schimbare clară cu limită nouă; apoi tăcere, vorbire scurtă, suprapunere,
  zgomot și rezultate ambigue. Aceste probe validează logica, nu calitatea
  acustică a detectorului.
- [ ] Califică pe audio EN multi-vorbitor cu turnuri adnotate independent și
  split orb disjunct. Înregistrează precision/recall/F1 pentru schimbări,
  limite ratate și false, întârzierea limitei și WER pe segmente. Măsoară
  latența, CPU și RAM împreună cu pragurile declarate înainte de test.
- [ ] Include vorbitori non-nativi, timbre apropiate, pauze în mijlocul
  propoziției, aceeași persoană cu intonație schimbată și vorbire simultană.
  Nu relaxa pragurile după inspectarea blind-ului.

**Închidere:** limita de vorbitor trece poarta pe holdout independent și nu
degradează lexical WER, latența sau bugetele; jurnalul păstrează cazurile
false-positive și false-negative.

## SPEECH-SOURCE-LIVE-03 — acceptanță YouTube live

**Prioritate:** 99/100 = impact 40 + lacună 30 + lucrabil 20 + documentare 9.
**Owner:** achiziția în Speech; referințe/replay în test; fără schimbări Reporting.

Preview-ul direct folosește extractor pin-uit, FFmpeg pe pipe și o sesiune
Sherpa. [Ghidul de lansare](../execution/ATF_Speech_Source_Workflows.md#youtube-direct--preview-incremental)
deține contractul de cancel, EOF neconfirmat și receipt parțial. Proba locală
cu metadate sintetice a demonstrat PCM înainte de ultimul segment HLS și
refuzul unui input marcat ca nelive înaintea transferului media.

- [ ] Repetați probele pe ferestre EN de vorbire delimitate și referențiate.
  Primul broadcast public a produs preview; o a doua fereastră cu PCM
  nevid nu a produs text. Deno și timpii locali sunt deja în contract.
  Stabiliți dacă fereastra fără text conține vorbire înainte de a atribui
  cauza modelului, selecției pistei sau conținutului.
- [ ] Definiți identitatea segmentelor, expirarea URL-ului, reconnect și
  discontinuități. Fără replay după o acceptare incertă ori drop tăcut.
- [ ] Corelați ceasul sursei cu PCM și textul pentru live edge și pierderile
  din amonte. Timpii locali și confirmarea eșantioanelor nu acoperă această
  măsură. Separați pornirea rece a workerului de resolver și testați
  distribuțiile rece/cald pe mai multe ferestre.
- [ ] Extindeți proba HLS la playlist glisant și segmente lipsă/duplicate.
  Pentru WER, transcrieți independent exact PCM-ul ferestrei YouTube
  înainte de a deschide ipoteza Sherpa. Sursa verificată oferea subtitrări
  automate, fără o referință EN independentă pentru PCM-ul reținut.
  Replay-ul controlat pentru arhiva NASA a oferit o referință publicată și
  WER 45,45% pe 33 de cuvinte. Clipul QA selectat a oferit doar subtitrări
  automate. Ferestrele VOD confirmă măsurarea locală și integritatea PCM.
  Rămân deschise WER pe o fereastră live și cauza lipsei textului în a doua
  fereastră de broadcast. Păstrați separat zgomotul și vorbirea modernă
  într-un lot de referințe suficient pentru o decizie asupra modelului.
- [ ] Definiți o limită de segment dovedită înaintea publicării unui FINAL.
  Păstrați distincte STOP, pierderea transportului și sfârșitul sursei.

**Închidere:** dovezi distincte de achiziție, continuitate, latență și calitate
pe sursa declarată, fără a extinde implicit certificarea fișierelor locale.

<a id="stream-02--long-session-revision-cost"></a>
### STREAM-02 — costul reviziei long-session

- JSONL și IPC actuale păstrează instantanee de text complet revizuibile.
- Costul lor cumulat crește atât cu numărul de cadre, cât și cu lungimea textului; bugetele explicite resping depășirea corect, dar nu dovedesc debitul hour-long.
- Analizați această cale înainte de adoptarea long-session.
- Delta de revizuire reconstructivă sau rotația de enunț mărginită trebuie să păstreze fiecare revizuire auditabilă și text final, fără trunchiere silențioasă, presupunerea append-only sau reluare incertă.

## Holdout și folosire practică

- [Pilotul EN](../audio/ATF_Speech_Holdout.md) este acum executat și roșu; nu mai este un ToDo să construim micro-WER sau să fixăm prima selecție.
- Calitatea și alinierea oracle-ului rămân la CORPUS-01.
- [Ghidul surselor](../execution/ATF_Speech_Source_Workflows.md) separă file replay, prototipul Windows, transcrierea nativă Teams/Windows și preview-ul direct din URL.
- Incrementul holdout nu a pornit capturi fizice/de ședință; probele agentului device sunt documentate separat.

<a id="review-of-the-host-improvement-handoff--scope-and-missing-evidence"></a>
### Revizuirea transferului de îmbunătățire a gazdei — domeniul de aplicare și dovezi lipsă

- Corecția curentă a selectorului și încercarea gazdă în jurnal sunt dovezi utile. COLLECTED este încă
  nedovedit: oprirea a depășit 60 de secunde, anularea scoped a reușit și este raportat doar un ETL
  parțial recuperat.
- Un timeout măsurat propus nu este acceptat sub poarta de oprire actuală neschimbată de 60 de secunde.
  Diagnosticați separat fazele stop/merge/storage; un buget mai mare nu poate închide retroactiv această
  rulare sau poarta sarcinii curente.
- Jurnalul raportează zero evenimente pierdute în datele analizate. Numai asta nu dovedește acoperirea
  marker/window, nicio suprascriere memory-ring sau audio pentru invitați potrivit.
- Înainte de o nouă încercare coordonată, precompilați exact o sondă per sursă în afara ferestrei de
  măsurare. Legați pregătirea, artefactul explicit al invitatului și chitanța gazdei la un singur ID;
  inspectați ceasul offset/drift și urmăriți acoperirea înainte de a deduce cauzalitatea. Nu reda o
  captură incertă.
- Evaluarea anterioară nu a inspectat independent ETL-ul gazdă față de acest oaspete. Păstrați dovezile
  journal/operator distincte de artefactele brute citite local.

Nicio implementare a VM, backend audio, politică WPR, prag sau captură nu este modificată de această
revizuire. Următoarea dovadă sigură este o încercare capture/trace delimitată, pereche; nu este un alt
punct de referință ASR sau o pretenție de acceptare audio repetabilă.
