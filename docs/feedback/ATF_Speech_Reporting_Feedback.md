<a id="atf-speech--audit-și-matricea-rămasă"></a>
# ATF Speech — audit and remaining matrix

<a id="pe-scurt"></a>
## In short

The library publishes typed remarks for fields, bodies, and references in Extent and fallback. Assertions
use full-text unique evaluation; preview 240 does not change the verdict. Contracts are in
[acceptance](../../atf-test-speech/README.md) and [operational guide](../execution/ATF_Speech_Usage.md).

<a id="speech-audit-01--robustețe-și-măsurare-dincolo-de-smoke"></a>
## SPEECH-AUDIT-01 — robustness and measurement beyond smoke

**Priority:** 85/100 = impact 37 + gap 22 + workable 19 + documentation 7. **Owner:** composition in
consumer main; renderer/regresii generic to J0.

- [ ] Measure publish artifacts and flush without stacking them over ranges that already contain them. Load/decoder are owned by [SPEECH-PERFORMANCE-02](ATF_Speech_Engine_Feedback.md#speech-performance-02--cost-repetat-și-măsurători-comparabile).
- [ ] Extend numerical coverage/partial logs Whisper to all interrupts. Sherpa and incremental decoder have receipts scheme 1 terminals with numeric samples and timings; consumer observation remains scheme 3 and operational receipt scheme 2. Do not confuse schemes or their samples.
- [ ] Try setup incomplet/container failure, crash and cleanup failed simultaneously. Simple abort and receipt persistence failure now keep original metadatele/cauza; they do not certify all combinations.
- [ ] Complete the individual/suite and render matrix for publish errors, disk-full and actual teardown. Do not craft an empty TEARDOWN phase.
- [ ] Define operational retention/redaction and portable access to references. A HTTP browser may block file links; The complete URI remains inspectable.
- [ ] Extend samples to temporal transformations metadata; Original PTS of a video is not mapped from WAV.
- [x] `SpeechReportRun` labels the assertion step `Component assertions` or
  `E2E assertions` according to the scenario category. Extent and fallback
  retain the same expected value, actual value and verdict.
  [Category evidence](../execution/ATF_Speech_Implementation_Journal.md#diagnostic-failures-and-report-categories)

Summary completeness and audit inventory now have contracts in [reference
atlas](../assessment/ATF_Speech_Reference_Study.md#coverage-și-rapoarte). Incomplete summary and
references URI/SHA for full texts have delivered contracts. The open criterion above concerns portable
access to those references.

**Closing:** each verdict and measurement is traced back to input, configuration, and expected
independently, on declared branches. An existing HTML does not self-certify rendering or execution.

[Observed array](../execution/ATF_Speech_Testing.md#matricea-observată) ·
[journal](../execution/ATF_Speech_Implementation_Journal.md).

[Test contract](../execution/ATF_Speech_Testing.md#holdout-edacc-v1) holds the sample for the full
transcript and preview of 240. The active pair and scope of the binary acceptance are in [the origin of
the consumer](../../library-provenance.json). Warning geometry and error matrix have separate tolerances.

## DOC-REPORTING-HISTORY-01 — readable historical acceptance

The release-note cleanup exposed pre-existing prose-governance findings in historical Speech documents and their owner README files. Their dated execution facts remain valid records; narrative cleanup is a J3 documentation task, separate from Reporting library publication.

- [ ] Refine [assessment](../assessment/ATF_Speech_Assessment.md), [device capture](../audio/ATF_Speech_Device_Capture.md) and the [implementation journal](../execution/ATF_Speech_Implementation_Journal.md) and their linked owner README files using the existing prose rules: at most three sentences per rapid-scan paragraph and no consecutive dense narrative blocks.
- [ ] Restore missing README orientation and canonical Mermaid edge/legend formatting while retaining the original meaning.
- [ ] Keep dates, unsuccessful attempts, original limits and independent device/ASR acceptance; move durable requirements to owner contracts and place detailed history under explicit disclosure.
- [ ] Verify the affected documents with the unchanged prose, style, link and anchor governance in TMP; do not recreate per-release Reporting notes in docs or claim a fresh runtime execution.

## Reporting package selection

```yaml
testChanges:
  - id: J3-REPORT-ASSERTION-CATEGORY-EN
    status: ACTIVE
    base: 9463965793cacf17dfa4a4e8230ae157e18dc8e2
    expires: 2027-01-26
    reason: Verify the component and E2E assertion step labels in both Speech report formats.
    proof: 'mvn -B -ntp -pl atf-test-speech -am -Dtest=SpeechReportRunObservationTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/SpeechReportRunObservationTest.java
```

```yaml
testChanges:
  - id: J3-REPORTING-J35-EN
    status: ACTIVE
    base: 954b870cd7224ad1e3a5d0f1102eff8b6e55a6d8
    expires: 2027-01-16
    reason: Select the original producer-qualified Reporting pair and verify Speech report publication.
    proof: 'mvn -B -ntp -pl atf-tests,atf-test-speech -am -Dtest=SpeechReportRunObservationTest,PreparationReportTest,SpeechWorkspaceGovernanceTest#deliveredReportingMatchesCurrentProvenance,SpeechProtectedTestChangesTest#protectedChangesHaveAnEligibleControl -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml
  - id: J3-REPORTING-J35-RO
    status: ACTIVE
    base: f3bf7148b9073455e382db64b90a1a39915855aa
    expires: 2027-01-16
    reason: Select the original producer-qualified Reporting pair and verify Speech report publication.
    proof: 'mvn -B -ntp -pl atf-tests,atf-test-speech -am -Dtest=SpeechReportRunObservationTest,PreparationReportTest,SpeechWorkspaceGovernanceTest#deliveredReportingMatchesCurrentProvenance,SpeechProtectedTestChangesTest#protectedChangesHaveAnEligibleControl -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml
```
