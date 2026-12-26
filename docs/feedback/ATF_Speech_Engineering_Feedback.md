<a id="atf-speech--guvernanță-și-responsabilități"></a>
# ATF Speech — governance and responsibilities

<a id="pe-scurt"></a>
## In short

Catalog and ownership are healthy; we do not offer additional modules. This feedback owns the lacks of
governance and composition. Configuration contracts, WER and metadata are in the owners README.

<a id="speech-governance-02--un-guard-verde-trebuie-să-aibă-un-scope-precis"></a>
## SPEECH-GOVERNANCE-02 — a green guard must have a precise scope

**Priority:** 78/100 = impact 31 + gap 21 + workable 18 + documentation 8. **Owner:** `atf-tests`; the
neutral runtime policy has owner Kit/J0.

Local anchors, strict GFM tables, and dispositions have AST rules and permanent negatives in [the owner's
contract](../../atf-tests/README.md#ancore-tabele-și-disclosures). Imports, FQ calls, method references, and
Java asserts are denied in component/e2e/probe/support with no false positions in comentarii/literali.
Relative inventory and protection bypass target remains delivered.

- The `TEST_BODY` runtime audit is active for component/E2E Speech, including Sherpa.
- Current struct row=0 denies success without evaluated comparison; setup, observedion or JUnit directly are not body proof.
- Natives and adapter regressions keep the original cause, FAIL/SKIP and preview 240.
- Contracts delivered are in README Kit and to the consumer, without duplicate ToDo.

- [ ] Tape the declared metadata available and profile contracts
  positive and negative behavior samples. Use [strategia de
  testing](../execution/ATF_Speech_Testing_Strategy.md#potrivește-schimbarea-cu-proba) to choose the level
  that observes the defect and specify the exact selection.
- [ ] Complete acceptance on publicare/cleanup branches and metadata
  A minimum comparison does not prove all branches.
- [ ] Maintain -ul explicit: non-Markdown Anchors, Mermaid, URLs
  external and dynamic helpers are not certified by this guard. Add evidence only when a real contract
  requires expansion; no regex per sentence.

**Closing:** The remaining factual contracts have negative proofs linked to the owner, no fake PASS and no
artificial expansion of the catalog of four modules.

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

<a id="speech-oop-02--separați-noile-motive-de-schimbare-înainte-de-chunking"></a>
## SPEECH-OOP-02 — separate new change reasons before chunking

**Priority: ** 82/100 = 32 + 24 + workable 18 + documentation 8. **Owner: ** pipeline/receipt in
`atf-speech/src/main`; projection in main to the consumer.

- `SpeechTranscriptionCommand.execute` consists of parsing, configuration, media, recognizer, receipt, publishing and console.
- Projection and persistence are now separated by the `SpeechObservation` state.
- Typed preparation is observed without ASR.
- Command orchestration remains boundary to be refactored before segmentation without a universal context.

- [ ] Enter preparation, recognizer, and publish injection points; try orchestration without native process before chunking.
- [ ] Extract execution and publishing only on demonstrated responsibilities, with test-injectable
  dependencies. Main remains composition; JUnit remains in test.
- [ ] Re-evaluate the Core compile edge in the consumer POM: its source does not use Core directly. Remove
  dependency only after verified build and command; the catalog of four modules remains explicit.

Single evaluation, root cause, preview 240, deny overwrite, and operational INFO are delivered contracts
to keep, not TODOs to implement. The typed result, receipt, and the projections are already separated.

**Closing:** orchestration can be tested via injectable dependencies, the compile edge is justified or
retracted via sample, and the long file extension keeps results/projections separate. Don't extract
classes just to increase their numbers.

[Media audit delivered](../../atf-test-speech/README.md#contractul-raportului) ·
[performance](../assessment/ATF_Speech_Performance.md) · [index](README.md).

## SPEECH-DIAGNOSTICS-03 — retain failed script-contract evidence

**Priority: 87/100** = impact 35 + gap 24 + actionable 20 + documentation 8.
**Owner:** SpeechDiagnosticScriptsTest and controlled PowerShell fixtures;
collection implementation remains in tools/speech/diagnostics.

- The initial selected reactor executes 505 tests: 478 pass, 26 explicit opt-in skips and one failure.
- The functional diagnostic-script contract exceeded its 60-second wrapper budget in that run.
- A separate isolated selection retains a failure at Controlled literal argument child failed, using the existing 10-second child budget.
- These outcomes do not prove an argument-quoting defect or a host ETW failure; the missing phase evidence prevents that conclusion.

- The original timeout pointed to a log under JUnit's temporary directory.
  The failed child assertion also lacked the process outcome and phase timing.

- [x] Retain a bounded failure receipt outside JUnit cleanup with the stage,
  executable, budgets, outcome, and hashes of the retained stream bytes.
- [x] Write the child phase before calling it and retain its result before
  evaluating the contract. The tests cover nonzero exit, child timeout, and
  wrapper timeout.
- [x] Verify termination of the wrapper's observed descendants and retain
  their process identities and any unfinished cleanup in the receipt.
- [ ] Diagnose parent/child startup versus operation cost on the declared
  runtime. Do not inflate thresholds, silently skip the functional branch,
  change ExecutionPolicy or classify a subsequent pass as the first result.

[Execution and receipt evidence](../execution/ATF_Speech_Implementation_Journal.md#diagnostic-failures-and-report-categories) · [Windows fixture selection](../execution/ATF_Speech_Testing.md#diagnostic-script-evidence)

```yaml
testChanges:
  - id: J3-DIAGNOSTIC-EVIDENCE-EN
    status: ACTIVE
    base: 9463965793cacf17dfa4a4e8230ae157e18dc8e2
    expires: 2027-01-26
    reason: Verify retained diagnostic evidence, child outcomes and observed process cleanup.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DiagnosticScriptInvocationTest,SpeechDiagnosticScriptsTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/speech/governance/SpeechDiagnosticScriptsTest.java
      - atf-tests/src/test/java/atf/speech/governance/diagnostics/DiagnosticScriptInvocation.java
      - atf-tests/src/test/java/atf/speech/governance/diagnostics/DiagnosticScriptInvocationTest.java
      - atf-tests/src/test/powershell/SpeechDiagnostics.Contract.Tests.ps1
```

Proof: preflight-build.log and diagnostics-classpath-fixed.log under
j3-host-run-c79f1aaffbba in TMP. An earlier launcher classpath failure is an
operator diagnostic, not a product test result. This review did not start real ETW/capture.

### DIAGNOSTICS-03 — live selector update and bounded retest

- A concurrent owner change corrects the WPR selector to .Light. This review's read-only profiledetails call accepts it; the old .Light.Memory selector is rejected. No ETW recording is started.
- After reconciling the selector change, the isolated JUnit selection passed 2/2 in 15.266 seconds with 60 controlled checks. Repeatability under reactor load remains open.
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
- The deployed Test Kit pair documents Unicode-safe preview in its [usage guide](../../lib/README.TestKit.md). Speech keeps the complete evaluation inputs and the configured display limit.
- Keep JUnit property scope and fault -reference support in Kit. Native process ownship, PCM/ASR state, WPR
  policy and production checkpoint recovery remain in Speech/tools, without a production dependence on test
  support.
- Reporting metadata/profile acceptance stays in J0. A Speech CSS override,
  manufactured HTTP exchange or larger preview does not close those gaps.

The canonical maintenance reference is
atf_j0/docs/feedback/ATF_Common_Test_Support_Feedback.md. It is not a local link
or a new dependency of standalone J3 documentation. No binaries are changed.

<a id="speech-audit-live-04--compoziția-auditului-în-probele-lungi"></a>
## SPEECH-AUDIT-LIVE-04 — audit composition in long samples

**Priority:** 90/100. **Owner:** the author of the performance test in the consumer; Kit keeps policy
neutral and Reporting stays at J0.

Long-file tests compose checks through audited Test Kit assertions so that each
case and the original failure cause reach the report. A local governance run
found a direct JUnit `assertAll` import in an unpublished
`LongFilePerformanceE2eTest.java` (80 checks, one FAIL and one SKIP). Validate
the owning change before promotion and publish evidence for the selected source
scope.

The 18 November in the Stage corpus: `assertAll` rule remains the sole fault of government running (47 PASS
/ 1 FAIL in 48 tests); Markdown checks, source assessment and pinning-ul The new corpus pass. Failuire belongs
to parallel file above and remains open to his owner.

The 18 November verification on the reconciled snapshot found 20/20 Markdown anchor checks, 18/18 structural checks, corpus governance
4/5 and workspace 5/5; total 47/48. Singurul FAIL is still the rule SpeechAssertionSourceRules asupra
LongFilePerformanceE2eTest.java unversioned, importing assertAll. Incrementul LibriSpeech not modified file,
not u-a included in the promotion and does not claim that l-a The test Owner keeps this backlog.
