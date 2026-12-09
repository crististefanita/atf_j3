# ATF Speech — guvernanță și responsabilități

## Pe scurt

Catalogul și ownership-ul sunt sănătoase; nu propunem module suplimentare.
Acest feedback deține lipsurile de guvernanță și compoziție. Contractele de
configurație, WER și metadate sunt în README-urile ownerilor.

## SPEECH-GOVERNANCE-02 — un guard verde trebuie să aibă un scope precis

**Prioritate:** 78/100 = impact 31 + lacună 21 + lucrabil 18 + documentare 8.
**Owner:** `atf-tests`; politica runtime neutră are owner Kit/J0.

Ancorele locale, tabelele GFM stricte și disclosures au reguli AST și probe
negative permanente în [contractul ownerului](../../atf-tests/README.md#ancore-tabele-și-disclosures).
Importurile, apelurile FQ, method references și Java assert sunt refuzate în
component/e2e/probe/support fără false positives din comentarii/literali.
Inventarul relativ și protecția bypass-ului target rămân livrate.

- Auditul runtime `TEST_BODY` este activ pentru component/E2E Speech, inclusiv Sherpa.
- Rândul structural actual=0 refuză succesul fără comparație evaluată; setup-ul, observația sau JUnit direct nu sunt dovadă de corp.
- Nativele și regresiile de adaptor păstrează cauza originală, FAIL/SKIP și preview 240.
- Contractele livrate sunt în README-urile Kit și consumerului, fără ToDo duplicat.

- [ ] Legați metadatele declarate disponibile și contractele profilului de
  probe de comportament pozitive/negative; AST-ul nu verifică adevărul prozei.
- [ ] Completați acceptanța pe ramurile de publicare/cleanup și metadatele
  tuturor markerilor nativi. O comparație minimă nu dovedește toate ramurile.
- [ ] Mențineți scope-ul explicit: ancore non-Markdown, Mermaid, URL-uri
  externe și helpers dinamici nu sunt certificate de acest guard. Adăugați
  probe doar când un contract real cere extinderea; fără regex per propoziție.

**Închidere:** contractele factuale rămase au probe negative legate la owner,
fără fals PASS și fără extinderea artificială a catalogului de patru module.

<a id="model-artifact-extensions--reproduced-remaining-coverage-gap"></a>
### Model de extensii de artefact — reproduce decalajul de acoperire rămas

- Se păstrează corecția relativă a inventarului.
- O sondă separată post-delivery din inventarul compilat curent a plasat text inofensiv la `atf-speech/src/main/resources/runtime/harmless.onnx` plus un control `.bin` într-un spațiu de lucru TMP deținut.
- Controlul `.bin` este respins; `.onnx` nu este.
- Politica actuală forbidden-extension acoperă bin/exe/dll/pyc, în timp ce noul timp de execuție utilizează de fapt modele ONNX.
- Acesta este un decalaj de acoperire a politicii, nu o dovadă că un model real a fost livrat în casă.

- [ ] Acoperiți artefactele model utilizate efectiv de J3, inclusiv numele mixed-case ONNX, cu dispozitive
  negative source/resource și controale pozitive generate de rădăcină. Păstrați politica aprobată de
  pereche și dispozitiv audio Reporting.
- [ ] Documentați cu precizie scopul extension-based; nu pretindeți detectarea fiecărui binar redenumit.
  Păstrați excluderile relative-output existente.

Dovada: `audit/live-delivery-verification.json` sub prototipul rădăcină TMP înregistrată în jurnal; calea
sondei și contextul compiled-source sunt reținute.

## SPEECH-OOP-02 — separați noile motive de schimbare înainte de chunking

**Prioritate:** 82/100 = impact 32 + lacună 24 + lucrabil 18 + documentare 8.
**Owner:** pipeline/receipt în `atf-speech/src/main`; proiecție în main-ul consumerului.

- `SpeechTranscriptionCommand.execute` compune parsing, configurare, media, recognizer, receipt, publicare și consolă.
- Proiecția și persistența sunt acum separate de starea `SpeechObservation`.
- Pregătirea typed se observă fără ASR.
- Orchestrarea comenzii rămâne boundary-ul de refactorizat înainte de segmentare, fără un context universal.

- [ ] Introduceți puncte de injecție pentru pregătire, recognizer și publicare; probați orchestrarea fără proces nativ înainte de chunking.
- [ ] Extrageți execuția și publicarea numai pe responsabilități demonstrate,
  cu dependențe injectabile la test. Main rămâne compoziție; JUnit rămâne în test.
- [ ] Reevaluați muchia compile Core din POM-ul consumerului: source-ul său nu
  folosește direct Core. Eliminați dependența numai după build și comandă
  verificate; catalogul de patru module rămâne explicit.

Evaluarea unică, cauza primară, preview 240, refuzul overwrite și INFO
operațional sunt contracte livrate de păstrat, nu TODO-uri de implementare.
Rezultatul typed, receipt-ul și proiecțiile sunt deja separate.

**Închidere:** orchestrarea poate fi testată prin dependențe injectabile,
muchia compile este justificată sau retrasă prin probă, iar extensia pentru
fișiere lungi păstrează rezultatele/proiecțiile separate. Nu extrageți clase doar pentru a crește numărul lor.

[Audit media livrat](../../atf-test-speech/README.md#contractul-raportului) ·
[performanță](../assessment/ATF_Speech_Performance.md) · [index](README.md).

<a id="speech-diagnostics-03--retain-failed-script-contract-evidence"></a>
## SPEECH-DIAGNOSTICS-03 — păstrați dovezile script-contract nereușite

**Prioritate: 87/100** = impact 35 + decalaj 24 + acționabil 20 + documentație 8. **Proprietar:**
SpeechDiagnosticScriptsTest și corpuri de iluminat PowerShell controlate; implementarea colectării rămâne
în tools/speech/diagnostics.

- Reactorul selectat inițial execută 505 teste: 478 de trecere, 26 de ochiuri explicite opt-in și o defecțiune.
- Contractul funcțional diagnostic-script depășește bugetul actual de 60 de secunde.
- O selecție izolată separată reține un eșec la Argumentul literal controlat Child failed, utilizând bugetul copil existent de 10 secunde.
- Aceste rezultate nu dovedesc un defect argument-quoting sau o eroare ETW gazdă; dovezile fazei lipsă împiedică această concluzie.

- Mesajul timeout conține doar o cale de jurnal @TempDir.
- Directorul respectiv este eliminat după finalizarea JUnit.
- Verificarea eșuată a dispozitivului omite, de asemenea, rezultatul nativ, referințele stdout/stderr și faza scursă.
- Trecerile istorice nu certifică selecția reactorului eșuat; trecerea 2/2 izolată ulterioară are propriul său domeniu de aplicare explicit.

- [ ] Păstrați un pachet de eșec limitat în afara curățării automate @TempDir, cu etapă, executable/budget
  efectiv, scurs, stare exit/timeout și hashuri de diagnosticare brute. Păstrați marcajele sintetice
  HOST_TRACE_READY etichetate dispozitiv.
- [ ] Evidențiați rezultatul nativ inițial eșuat înainte de aruncările de verificare. Includeți căile
  controlate non-zero, timeout și wrapper-timeout în testul permanent.
- [ ] Diagnosticați pornirea parent/child în comparație cu costul de funcționare în timpul de rulare
  declarat. Nu umflați praguri, săriți în tăcere ramura funcțională, schimbați ExecutionPolicy sau
  clasificați o trecere ulterioară ca prim rezultat.
- [ ] Verificați că descendenții deținuți chiar încetează și raportați curățarea incompletă; nu deduceți
  încetarea lor numai din ieșirea părintelui.

Dovada: preflight-build.log și diagnostics-classpath-fixed.log sub j3-host-run-c79f1aaffbba în TMP. O
defecțiune anterioară a căii de clasă a lansatorului este un diagnostic al operatorului, nu un rezultat al
testului de produs. Această recenzie nu a început real ETW/capture.

<a id="diagnostics-03--live-selector-update-and-bounded-retest"></a>
### DIAGNOSTICS-03 — actualizare live a selectorului și retestare limitată

- O schimbare simultană a proprietarului corectează selectorul WPR la .Light. Apelul pentru detaliile profil read-only al acestei recenzii îl acceptă; vechiul selector .Light.Memory este respins. Nicio înregistrare ETW nu este începută.
- După reconcilierea acelei modificări live în etapa deținută, aceeași selecție izolată JUnit trece 2/2 în 15.266 secunde cu toate cele 60 de verificări controlate. Păstrați atât eșecurile anterioare, cât și această selecție trecătoare; repetabilitatea și reținerea failure-diagnostic rămân deschise.
- Adăugați un contract read-only selector/profile limitat în care instrumentul Windows instalat este disponibil în mod explicit. Bateriile WPR controlate nu validează gramatica reală a selectorului. Nu activați o înregistrare sau ridicați doar pentru a valida un profil.
- Jurnalul curent al proprietarului înregistrează un timeout de oprire a gazdei, o anulare a domeniului și un ETL parțial recuperat, fără o sondă de invitat potrivită. Păstrați transferul host/guest existent la MICROPHONE-01; un fișier de salvare analizat nu devine COLECTAT sau o dovadă clock/causality.

Cel mai recent modul live, jurnal și feedback Live Audio sunt păstrate neschimbate prin această promovare
de feedback. Hashurile lor sunt păstrate în j3-concurrent-live-changes.json al recenziei. Nu se propune un
timeout mai mare sau reluare pentru a închide aceste criterii.

<a id="j0-producer-review--reuse-and-adoption-boundaries"></a>
## Revizuirea producătorului J0 – limite de reutilizare și adoptare

- J0 deține acum constatări distincte de anulare console-channel și HTTP în amonte. Prin urmare, vorbirea
  nu dobândește un defect HTTP demonstrat în calea dispozitivului său; acele remedieri generice nu pot
  explica sau închide discontinuitatea HDA sau calitatea ASR.
- Perechea Test Kit implementată documentează previzualizarea Unicode-safe în [ghid de utilizare](../../lib/README.TestKit.md). Discursul păstrează intrările complete de evaluare și limita de afișare configurată.
- Păstrați domeniul de aplicare al proprietății JUnit și suportul failure-reference în Kit. Proprietatea
  nativă a procesului, starea PCM/ASR, politica WPR și recuperarea punctului de control al producției
  rămân în Speech/tools, fără o dependență de producție de suportul de testare.
- Acceptarea Reporting metadata/profile rămâne în J0. O modificare CSS Speech, un schimb HTTP fabricat sau
  o previzualizare mai mare nu elimină aceste lacune.

Referința canonică de întreținere este atf_j0/docs/feedback/ATF_Common_Test_Support_Feedback.md. Nu este o
legătură locală sau o nouă dependență a documentației J3 autonome. Nu sunt modificate binare.

## SPEECH-AUDIT-LIVE-04 — compoziția auditului în probele lungi

**Prioritate:** 90/100. **Responsabil:** autorul testului de performanță din proiectul consumator;
Kit păstrează politica neutră și Reporting rămâne la J0.

Testele pentru fișiere lungi grupează verificările prin aserțiunile auditate
ale Test Kit, astfel încât raportul să păstreze fiecare caz și cauza inițială
a eșecului. O verificare locală de guvernanță a găsit un import direct JUnit
`assertAll` într-o versiune nepublicată a fișierului
`LongFilePerformanceE2eTest.java` (80 de verificări, un FAIL și un SKIP).
Validează modificarea care deține fișierul înainte de promovare și publică
dovezi pentru sursele din selecția verificată.
