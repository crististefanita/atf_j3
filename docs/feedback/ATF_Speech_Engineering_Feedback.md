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
fără fals PASS și fără extinderea artificială a catalogului de opt module.

### Model artifact extensions — reproduced remaining coverage gap

- The relative inventory fix is preserved.
- A separate post-delivery probe on the current compiled inventory placed harmless text at `atf-speech/src/main/resources/runtime/harmless.onnx` plus a `.bin` control inside an owned TMP workspace.
- The `.bin` control is rejected; `.onnx` is not.
- The current forbidden-extension policy covers bin/exe/dll/pyc, while the new runtime actually uses ONNX models.
- This is a policy coverage gap, not evidence that a real model was delivered into the checkout.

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

- `SpeechTranscriptionCommand.execute` compune parsing, configurare, media, recognizer, receipt, publicare și consolă.
- Proiecția și persistența sunt acum separate de starea `SpeechObservation`.
- Pregătirea typed se observă fără ASR.
- Orchestrarea comenzii rămâne boundary-ul de refactorizat înainte de segmentare, fără un context universal.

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

## SPEECH-DIAGNOSTICS-03 — retain failed script-contract evidence

**Priority: 87/100** = impact 35 + gap 24 + actionable 20 + documentation 8.
**Owner:** SpeechDiagnosticScriptsTest and controlled PowerShell fixtures;
collection implementation remains in tools/speech/diagnostics.

- The initial selected reactor executes 505 tests: 478 pass, 26 explicit opt-in skips and one failure.
- The functional diagnostic-script contract exceeds its existing 60-second wrapper budget.
- A separate isolated selection retains a failure at Controlled literal argument child failed, using the existing 10-second child budget.
- These outcomes do not prove an argument-quoting defect or a host ETW failure; the missing phase evidence prevents that conclusion.

- The timeout message contains only a @TempDir log path.
- That directory is removed after JUnit completion.
- The fixture's failing Check also omits the native result, stdout/stderr references and elapsed phase.
- Historical passes do not certify the failed reactor selection; the later isolated 2/2 pass has its own explicit scope.

- [ ] Preserve a bounded failure bundle outside automatic @TempDir cleanup,
  with stage, effective executable/budget, elapsed, exit/timeout state and raw
  diagnostic hashes. Keep synthetic HOST_TRACE_READY markers labelled fixture.
- [ ] Surface the original failing native result before Check throws. Include
  controlled nonzero, timeout and wrapper-timeout paths in the permanent test.
- [ ] Diagnose parent/child startup versus operation cost on the declared
  runtime. Do not inflate thresholds, silently skip the functional branch,
  change ExecutionPolicy or classify a subsequent pass as the first result.
- [ ] Verify owned descendants actually terminate and report incomplete cleanup;
  do not infer their termination solely from the parent exit.

Proof: preflight-build.log and diagnostics-classpath-fixed.log under
j3-host-run-c79f1aaffbba in TMP. An earlier launcher classpath failure is an
operator diagnostic, not a product test result. This review did not start real ETW/capture.

### Documentation and governance follow-through

- The ONNX source-inventory gap in GOVERNANCE-02 remains open; the current extension policy still omits the model type used by Sherpa.
- Do not relist its already delivered relative-path fix as missing.
- The governance README still has a current J8 hash-table label alongside the C2/J10 deployment contract.
- Reconcile that current label without rewriting historical verification rows.
- The feedback index and assessment should retain both the failed reactor and the later isolated pass; neither result overwrites the other.

### DIAGNOSTICS-03 — live selector update and bounded retest

- A concurrent owner change corrects the WPR selector to .Light. This review's read-only profiledetails call accepts it; the old .Light.Memory selector is rejected. No ETW recording is started.
- After reconciling that live change into the owned stage, the same isolated JUnit selection passes 2/2 in 15.266 seconds with all 60 controlled checks. Keep both earlier failures and this passing selection; repeatability and failure-diagnostic retention remain open.
- Add a bounded read-only selector/profile contract where the installed Windows tool is explicitly available. Controlled WPR mocks do not validate the real selector grammar. Do not enable a recording or elevate merely to validate a profile.
- The owner's current journal records a host stop timeout, scoped cancel and recovered partial ETL, without a matched guest probe. Keep the existing host/guest handoff at MICROPHONE-01; a parsed salvage file does not become COLLECTED or a clock/causality proof.

The latest live module, journal and Live Audio feedback are preserved unchanged
by this feedback promotion. Their hashes are retained in the review's
j3-concurrent-live-changes.json. No larger timeout or replay is proposed to
close these criteria.

## J0 producer review — reuse and adoption boundaries

- J0 now owns distinct console-channel and upstream HTTP cancellation findings.
  Speech does not thereby acquire a demonstrated HTTP defect in its device path;
  those generic fixes cannot explain or close HDA discontinuity or ASR quality.
- KIT-UNICODE-PREVIEW-127 reproduces invalid UTF-16 at the 240-unit boundary.
  Adopt a future native Kit correction with a Speech component report, while
  preserving complete evaluation inputs and the effective display limit.
- Keep JUnit property scope and failure-reference support in Kit. Native
  process ownership, PCM/ASR state, WPR policy and production checkpoint recovery
  remain in Speech/tools, without a production dependency on test support.
- Reporting metadata/profile acceptance stays in J0. A Speech CSS override,
  manufactured HTTP exchange or larger preview does not close those gaps.

The canonical maintenance reference is
atf_j0/docs/feedback/ATF_Common_Test_Support_Feedback.md. It is not a local link
or a new dependency of standalone J3 documentation. No binaries are changed.
