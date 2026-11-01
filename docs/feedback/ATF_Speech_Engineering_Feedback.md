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

Auditul runtime `TEST_BODY` este activ pentru component/E2E Speech, inclusiv
Sherpa. Rândul structural actual=0 refuză succesul fără comparație evaluată;
setup-ul, observația sau JUnit direct nu sunt dovadă de corp. Nativele și
regresiile de adaptor păstrează cauza originală, FAIL/SKIP și preview 240.
Contractele livrate sunt în README-urile Kit și consumerului, fără ToDo duplicat.

- [ ] Legați metadatele declarate disponibile și contractele profilului de
  probe de comportament pozitive/negative; AST-ul nu verifică adevărul prozei.
- [ ] Completați acceptanța pe ramurile de publicare/cleanup și metadatele
  tuturor markerilor nativi. O comparație minimă nu dovedește toate ramurile.
- [ ] Mențineți scope-ul explicit: ancore non-Markdown, Mermaid, URL-uri
  externe și helpers dinamici nu sunt certificate de acest guard. Adăugați
  probe doar când un contract real cere extinderea; fără regex per propoziție.

**Închidere:** contractele factuale rămase au probe negative legate la owner,
fără fals PASS și fără extinderea artificială a catalogului de opt module.

### Model artifact extensions — reproduced remaining coverage gap

The relative inventory fix is preserved. A separate post-delivery probe on
the current compiled inventory placed harmless text at
`atf-speech/src/main/resources/runtime/harmless.onnx` plus a `.bin` control
inside an owned TMP workspace. The `.bin` control is rejected; `.onnx` is not.
The current forbidden-extension policy covers bin/exe/dll/pyc, while the new
runtime actually uses ONNX models. This is a policy coverage gap, not evidence
that a real model was delivered into the checkout.

- [ ] Cover the model artifacts actually used by J3, including mixed-case
  ONNX names, with negative source/resource fixtures and positive generated-
  root controls. Preserve the approved Reporting pair and audio fixture policy.
- [ ] Document the extension-based scope precisely; do not claim detection
  of every renamed binary. Keep the existing relative-output exclusions.

Proof: `audit/live-delivery-verification.json` under the prototype TMP root
recorded in the journal; the probe path and compiled-source context are retained.

## SPEECH-OOP-02 — separați noile motive de schimbare înainte de chunking

**Prioritate:** 82/100 = impact 32 + lacună 24 + lucrabil 18 + documentare 8.
**Owner:** pipeline/receipt în `atf-speech/src/main`; proiecție în main-ul consumerului.

`SpeechTranscriptionCommand.execute` compune parsing, configurare, media,
recognizer, receipt, publicare și consolă. Proiecția și persistența sunt acum separate de starea `SpeechObservation`.
Pregătirea typed se observă fără ASR. Orchestrarea comenzii rămâne boundary-ul
de refactorizat înainte de segmentare, fără un context universal.

- [ ] Introduceți puncte de injecție pentru pregătire, recognizer și publicare; probați orchestrarea fără proces nativ înainte de chunking.
- [ ] Extrageți execuția și publicarea numai pe responsabilități demonstrate,
  cu dependențe injectabile la test. Main rămâne compoziție; JUnit rămâne în test.
- [ ] Reevaluați muchia compile Core din POM-ul consumerului: source-ul său nu
  folosește direct Core. Eliminați dependența numai după build și comandă
  verificate; catalogul de șapte module rămâne explicit.

Evaluarea unică, cauza primară, preview 240, refuzul overwrite și INFO
operațional sunt contracte livrate de păstrat, nu TODO-uri de implementare.
Rezultatul typed, receipt-ul și proiecțiile sunt deja separate.

**Închidere:** orchestrarea poate fi testată prin dependențe injectabile,
muchia compile este justificată sau retrasă prin probă, iar extensia pentru
fișiere lungi păstrează rezultatele/proiecțiile separate. Nu extrageți clase doar pentru a crește numărul lor.

[Audit media livrat](../../atf-test-speech/README.md#contractul-raportului) ·
[performanță](../ATF_Speech_Performance.md) · [index](README.md).

## Platforma comună — contracte livrate

Core C2 este bibliotecă externă comună J1/J2/J3, cu implementarea și nativele
în J0. Mock și Validation folosesc parserul complet comun; precizia numerică
este probată local pe perechea binară nouă.

- Documentele incomplete și duplicatele sunt refuzate pentru decizii; null păstrează politica fiecărui caller.
- Matching-ul Mock păstrează decimalele exacte, nominalele și răspunsul original.
- Reporting J9 păstrează tokenurile și multiplicitatea dovezilor JSON, fără schimbarea preview-ului 240.

[Contractul distribuției](../ATF_Core_Consumer.md) deține regula stabilă.
GOVERNANCE-02 păstrează numai fidelitatea factuală și limitele guard-urilor;
aceste probe nu certifică implicit ASR sau un serviciu extern.
