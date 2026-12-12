# J3 test-change register

<a id="atf-j3--controale-de-modificare-a-testelor"></a>

<a id="pe-scurt"></a>

## Overview

Local tests and controls belong to J3. J0 maintains the shared rules and libraries.

Start here to review protected test changes, from the affected path to the native result and the history of the controls.

<a id="test-change-review"></a>

## Reviewing a change

1. Compare the change with the reviewed Git base. Use the [protected path profile](../../config/test-change-paths.txt) to determine which paths require review.
2. Find the control for the same base and path in the [executable controls](ATF_Workspace_Test_Controls.md#test-change-review). Declare a new change in [owner feedback](../feedback/README.md).
3. Run the selection required by the control and retain the native result. The [JUnit check](../../atf-tests/src/test/java/atf/speech/governance/layout/SpeechProtectedTestChangesTest.java) reads the J3 controls and feedback.

For a completed review, consult the [historical controls](#verified-technical-controls) and the [implementation journal](../execution/ATF_Speech_Implementation_Journal.md) for the results and limits of each proof.

[Speech governance](../../atf-tests/README.md) · [J0 library register](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md)

[Original register](https://github.com/crististefanita/atf_j3/blob/e7d829c17724edf63eb330fba2fea724cd8f8d13/docs/ATF_Test_Changes_Baseline.md)

## Verified technical controls

<details>
<summary><strong>Control tehnic verificat — CONTRACTS-J3-96</strong></summary>

```yaml
testChanges:
  - id: CONTRACTS-J3-96
    status: VERIFIED
    base: cc70d0729a8544a7c143d59c16f22786cfafd94b
    expires: 2026-11-30
    reason: Correct the strictly typed profiles, the media proof without ASR and WER with exact explicit resources; keep 8 modules, preview 240, independent oracles and native verdicts. Integrate Validation contracts and numerical tolerance in Kit.
    proof: 'mvn -B -ntp test'
    paths:
      - atf-speech/src/test/java/atf/speech/configuration/StrictProfileReaderTest.java
      - atf-speech/src/test/java/atf/speech/media/MediaEvidenceTest.java
      - atf-speech/src/test/java/atf/speech/quality/WordErrorRateOracleTest.java
      - atf-speech/src/test/java/atf/speech/quality/WordErrorRateTest.java
      - atf-test-kit/src/test/java/atf/testkit/assertions/AuditedAssertionsTest.java
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/PreparationObservationTest.java
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/PreparationReportTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/CanonicalPreparationComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/MediaFileComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/SpeechFileComponentSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/CanonicalPreparationFixture.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/SpeechComponentExtension.java
      - atf-validation/src/test/java/atf/validation/JsonPresenceContractTest.java
      - atf-validation/src/test/java/atf/validation/JsonSchemaContractTest.java
      - atf-validation/src/test/java/atf/validation/scalar/JsonScalarEqualityContractTest.java
```

</details>

<details>
<summary><strong>Verified control — MIME-CORE-J3</strong></summary>

```yaml
testChanges:
  - id: MIME-CORE-J3
    status: VERIFIED
    base: cc70d0729a8544a7c143d59c16f22786cfafd94b
    expires: 2026-11-30
    reason: Use Core MIME classification in the owner and consumers while retaining literal containment. Core tests distinguish before and after dispatch at 10 ms using a controlled clock, a snapshot, cancellation, and the original diagnostic cause. Core, Reporting, the modules, and preview 240 are unchanged.
    proof: 'mvn -B -ntp -pl atf-core,atf-validation -am "-Dtest=ApiDiagnosticIsolationTest,ApiTerminalExecutionEvidenceTest,JsonMediaTypeContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-validation/src/test/java/atf/validation/media/JsonMediaTypeContractTest.java
      - atf-core/src/test/java/atf/core/http/diagnostics/ApiDiagnosticIsolationTest.java
      - atf-core/src/test/java/atf/core/http/execution/ApiTerminalExecutionEvidenceTest.java
```

</details>


<details>
<summary><strong>Verified control — MIME-LIVE-J3</strong></summary>

```yaml
testChanges:
  - id: MIME-LIVE-J3
    status: VERIFIED
    base: ce860d15695b0cf7635b09abbf45442ce086ff3b
    expires: 2026-11-30
    reason: Revalidates the same MIME changes and Core samples after live competing -ul committings; verified sources are unchanged. Keeps historical controls at original bases without Reporting source or new generic tests.
    proof: 'mvn -B -ntp -pl atf-core,atf-validation,atf-tests -am "-Dtest=ApiDiagnosticIsolationTest,ApiTerminalExecutionEvidenceTest,JsonMediaTypeContractTest,SpeechWorkspaceGovernanceTest,SpeechCorpusGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-validation/src/test/java/atf/validation/media/JsonMediaTypeContractTest.java
      - atf-core/src/test/java/atf/core/http/diagnostics/ApiDiagnosticIsolationTest.java
      - atf-core/src/test/java/atf/core/http/execution/ApiTerminalExecutionEvidenceTest.java
```

</details>

<details>
<summary><strong>Verified control — SPEECH-INVENTORY-J3</strong></summary>

```yaml
testChanges:
  - id: SPEECH-INVENTORY-J3
    status: CLOSED
    base: 64364270459bde03888c2aaca163e7a64dac3326
    expires: 2026-11-30
    reason: Close the substring target bypass with a J3-relative inventory and declared outputs. Reuse Core discovery unchanged. Protect binaries and Markdown in checkouts with target in their names using positive and negative cases. Keep 8 modules, the physical J8 checkout, and preview 240.
    proof: 'mvn -B -ntp -pl atf-tests -am "-Dtest=SpeechWorkspaceInventoryTest,SpeechWorkspaceGovernanceTest,SpeechCorpusGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-tests/pom.xml
      - atf-tests/src/test/java/atf/speech/governance/SpeechWorkspaceInventoryTest.java
      - atf-tests/src/test/java/atf/speech/governance/SpeechWorkspaceGovernanceTest.java
      - atf-tests/src/test/java/atf/speech/governance/SpeechCorpusGovernanceTest.java
```

</details>

<details>
<summary><strong>Control tehnic — SHERPA-J3-PROTOTYPE-01</strong></summary>

Base remains `cc70d0729a8544a7c143d59c16f22786cfafd94b`, with the reconciled
dirty live snapshot recorded in the owned TMP manifest. New unit tests cover
strict protocol/configuration, worker lifecycle, exact PCM frames, final-write
failure and consumer projections. New opt-in native tests are
`SherpaSessionComponentTest`, `SherpaFileE2eTest` and `SherpaFileE2eSuite`.
No original corpus bytes, references, thresholds or WER policy changed.

Intermediate lifecycle before the later live reconciliation: 739 discovered, 730 PASS and nine explicit opt-in SKIP,
zero FAIL/ERROR. Native sherpa per renderer: seven PASS, three strict quality
FAIL, zero ERROR/SKIP, required non-zero Maven exit. These are distinct claims;
the prototype is not declared acoustically accepted.

</details>

<details>
<summary><strong>Final SHERPA-J3-PROTOTYPE-01 — reconciled J8 snapshot</strong></summary>

Default: 820 discovered, 807 PASS, 13 explicit opt-in SKIP, zero FAIL/ERROR.
Native sherpa/media: 23 cases per renderer, 18 PASS and five unchanged quality
FAIL, zero ERROR/SKIP. Whisper baseline: eight PASS per renderer. Later focused
source failure/partial methods and fixture projections were rerun after
decoder-request metadata completion. No fixture bytes, reference, WER policy,
threshold or original codec-padding tolerance was relaxed.

New test scope: `atf-speech` PCM/sherpa/media-streaming unit packages;
`StreamingObservationTest`; `SherpaSessionComponentTest`, `SherpaFileE2eTest`,
`StreamingMediaComponentTest`, `StreamingMediaE2eTest`; suites and test-only
support/fixture provenance. Common inventory and J8 changes were consumed
from current live source and retain their owner's controls above.

</details>

The control of SPEECH-INVENTORY-J3 remains historically verified, with the basis, paths and evidence
unchanged. The CLOSED status records it after explicit taking-over of the paths by DOC-AUDIT-J3 on the same
basis; the competing Sherpa controls remain intact.


<details>
<summary><strong>Verified control — DOC-AUDIT-J3</strong></summary>

```yaml
testChanges:
  - id: DOC-AUDIT-J3
    status: VERIFIED
    base: 64364270459bde03888c2aaca163e7a64dac3326
    expires: 2026-11-30
    reason: CommonMark/GFM governance for anchors, tables and details; audit TEST BODY at each component/E2E invoicing. Cumulative refurbishment on the same basis as the already verified inventory; archive previous control without re-basing. Keep 8 modules, preview 240 and J8 physically.
    proof: 'mvn -B -ntp test'
    paths:
      - atf-test-kit/src/test/java/atf/testkit/assertions/TestBodyAssertionRequirementTest.java
      - atf-test-kit/src/test/java/atf/testkit/assertions/TestBodyAssertionRequirementComponentTest.java
      - atf-tests/pom.xml
      - atf-tests/src/test/java/atf/speech/governance/SpeechCorpusGovernanceTest.java
      - atf-tests/src/test/java/atf/speech/governance/SpeechWorkspaceGovernanceTest.java
      - atf-tests/src/test/java/atf/speech/governance/SpeechWorkspaceInventoryTest.java
      - atf-tests/src/test/java/atf/speech/governance/MarkdownFixture.java
      - atf-tests/src/test/java/atf/speech/governance/MarkdownAnchorRulesTest.java
      - atf-tests/src/test/java/atf/speech/governance/MarkdownStructureRulesTest.java
      - atf-tests/src/test/java/atf/speech/governance/SpeechAssertionSourceRulesTest.java
      - atf-test-speech/pom.xml
      - atf-test-speech/src/test/java/atf/speech/tests/support/SpeechComponentExtension.java
      - atf-test-speech/src/test/java/atf/speech/tests/probe/SpeechMissingAssertionProbe.java
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/SpeechAssertionRequirementTest.java
```

</details>


<details>
<summary><strong>Verified control — SHERPA-QUALITY-J3</strong></summary>

```yaml
testChanges:
  - id: SHERPA-QUALITY-J3
    status: VERIFIED
    base: 64364270459bde03888c2aaca163e7a64dac3326
    expires: 2026-11-30
    reason: Sherpa Kroko pin-uit profile and explicit final policies with 1 migration strict; prevents double punctuation without lexical rewrites. Keep the corpus, expected, WER/praguri, 8 modules, J8 and preview 240. Negative samples for mode, pins and text; metadata declares real policy.
    proof: 'mvn -B -ntp test'
    paths:
      - atf-speech/src/test/java/atf/speech/sherpa/SherpaFinalTextProfileTest.java
      - atf-speech/src/test/java/atf/speech/sherpa/FakeSherpaWorker.java
      - atf-speech/src/test/java/atf/speech/sherpa/SherpaWorkerConnectionTest.java
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/StreamingObservationTest.java
```

</details>

<details>
<summary><strong>Control VERIFIED — Kit assertion requirement</strong></summary>

```yaml
testChanges:
  - id: KIT-REQUIREMENT-COHESION-ATF-J3
    status: VERIFIED
    base: 64364270459bde03888c2aaca163e7a64dac3326
    expires: 2026-11-30
    reason: Semantically separate the regression assessment requirement through the public Test Kit API, keeping the ten cases and the negative fixtures controlled by Launcher. The eighth threshold is not relaxed; the names of the classes and the final selections remain stable.
    proof: mvn -B -pl atf-test-kit -am test
    paths:
      - atf-test-kit/src/test/java/atf/testkit/assertions/requirements/TestBodyAssertionRequirementTest.java
      - atf-test-kit/src/test/java/atf/testkit/assertions/requirements/TestBodyAssertionRequirementComponentTest.java
```

</details>
<details>
<summary><strong>Verified control — SHERPA-HOLDOUT-J3</strong></summary>

```yaml
testChanges:
  - id: SHERPA-HOLDOUT-J3
    status: VERIFIED
    base: c44d7550c303720a8dd472cbae92769d9b87ca01
    expires: 2026-11-30
    reason: Holdout EN pre-recorded, micro- WER exact and samples of provenance, noise, replica and audit. Keep references, 0.15 threshold, WER policy and preview 240; 7 modules plus Core binary. Acoustical failure remains failure, without selection after result.
    proof: 'mvn -B -ntp -pl atf-speech,atf-test-speech,atf-tests -am "-Dtest=CorpusWordErrorRateTest,CorpusObservationTest,ControlledNoiseTest,FrozenHoldoutTest,*GovernanceTest,Markdown*Test,SpeechAssertionSourceRulesTest,SpeechWorkspaceInventoryTest" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-speech/src/test/java/atf/speech/quality/CorpusWordErrorRateTest.java
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/CorpusObservationTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechHoldoutComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechHoldoutPacingComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/SpeechHoldoutE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/ControlledNoise.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/ControlledNoiseTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/FrozenHoldout.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/FrozenHoldoutTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/HoldoutPreparation.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/SpeechHoldoutSuite.java
      - atf-test-speech/src/test/resources/holdout/edacc-en-v1.json
      - atf-test-speech/src/test/resources/holdout/edacc-en-v1-pins.json
```

</details>

<details>
<summary><strong>Control tehnic verificat — REFERENCE-STUDY-J3</strong></summary>

```yaml
testChanges:
  - id: REFERENCE-STUDY-J3
    status: VERIFIED
    base: 9f5cd2f75a46f930d39f8fdaa8e1d765c8f71d48
    expires: 2026-11-30
    reason: >
      Original STM/PCM, development/V2 without common conversation and independent JFK control; 0.15 and WER V1 threshold intact.
      Explicit copage without false completeness; reproducible training, 7 modules plus Core binary, preview 240.
      Format-only in fixture-ul existing capture; without expected change-urilor sau a runtime-ului Reporting.
    proof: 'mvn -B -ntp -pl atf-speech,atf-test-speech,atf-tests -am "-Dtest=CorpusWordErrorRateTest,CorpusObservationTest,CorpusCoverageTest,SupportingArtifactObservationTest,FrozenStudyTest,BlindStudyGateTest,OriginalReferenceAuthorityTest,PcmPayloadAuditTest,*GovernanceTest,Markdown*Test,SpeechAssertionSourceRulesTest,SpeechWorkspaceInventoryTest" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/CorpusCoverageTest.java
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/SupportingArtifactObservationTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/LiveCaptureContractComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechReferenceAuditComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechReferenceControlComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechStudyContractComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/SpeechHoldoutE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/SpeechStudyE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/BlindStudyGate.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/BlindStudyGateTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/FrozenStudy.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/FrozenStudyTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/OriginalReferenceAuthority.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/OriginalReferenceAuthorityTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/PcmPayloadAudit.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/PcmPayloadAuditTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/StudyPreparation.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/StudyReviewPackage.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/SpeechStudyAuditSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/SpeechStudySuite.java
      - atf-test-speech/src/test/resources/study/edacc-original-authority.json
      - atf-test-speech/src/test/resources/study/edacc-study-v2-pins.json
      - atf-test-speech/src/test/resources/study/edacc-study-v2.json
```

</details>

<details>
<summary><strong>Verified control — REPORT-J20-ADOPTION-J3-20261104</strong></summary>

```yaml
testChanges:
  - id: REPORT-J20-ADOPTION-J3-20261104
    status: VERIFIED
    base: b287f5217f1b58fe0cf450f88ee73b488c190843
    expires: 2026-11-30
    reason: Adopt the verified J20 pair without Reporting source or harness; retain local scope and Core C3.
    proof: mvn -B -pl atf-test-speech,atf-tests -am "-Dtest=SpeechReportRunObservationTest,PreparationReportTest,SpeechWorkspaceGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - pom.xml
```

Reporting J20 acceptance (historical execution record).

</details>


<details>
<summary><strong>CONSOLE-MOCK-LIBRARIES-J3 — source ownership and binary acceptance</strong></summary>

```yaml
testChanges:
  - id: CONSOLE-MOCK-LIBRARIES-J3
    status: VERIFIED
    base: efc47bc1202d803523f516302cf73958f864398c
    expires: 2026-11-30
    reason: Centralize identical Console and Mock implementation/native tests in J0; retain independent source/JAR oracles, physical CodeSource, negative integrity checks and consumer-specific governance. Native consumer deletions retain the complete matching J0 catalog and TMP recovery copies.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=PlatformLibraryContractTest,PlatformLibraryIntegrityTest -Dsurefire.failIfNoSpecifiedTests=false test'
    allowDelete: true
    paths:
      - atf-console/pom.xml
      - atf-console/src/test/java/atf/console/AtfConsoleConfigurationLoaderTest.java
      - atf-console/src/test/java/atf/console/AtfConsoleReporterTest.java
      - atf-console/src/test/java/atf/console/ConsoleLifecycleStateTest.java
      - atf-console/src/test/java/atf/console/capture/AtfConsoleOutputCaptureTest.java
      - atf-console/src/test/java/atf/console/junit/AtfConsoleMessagePolicyTest.java
      - atf-console/src/test/java/atf/console/junit/AtfConsoleTestExtensionIntegrationTest.java
      - atf-console/src/test/java/atf/console/junit/AtfConsoleTestLifecycleTest.java
      - atf-console/src/test/java/atf/console/junit/AtfReportPathLifecycleIntegrationTest.java
      - atf-console/src/test/java/atf/console/junit/AtfReportPathOptInTest.java
      - atf-console/src/test/java/atf/console/junit/NestedConsoleContextIntegrationTest.java
      - atf-mock/pom.xml
      - atf-mock/src/test/java/atf/mock/AtfMockTransportTest.java
      - atf-mock/src/test/java/atf/mock/MockMediaTypeContractTest.java
      - atf-mock/src/test/java/atf/mock/MockRequestBodyModeTest.java
      - atf-mock/src/test/java/atf/mock/MockRouteIdentityTest.java
      - atf-mock/src/test/java/atf/mock/fixtures/MockTransportTestFixtures.java
      - atf-mock/src/test/java/atf/mock/json/MockJsonCatalogComponentTest.java
      - atf-mock/src/test/java/atf/mock/json/MockJsonFixtureComponentTest.java
      - atf-mock/src/test/java/atf/mock/json/MockNumericContractComponentTest.java
      - atf-tests/pom.xml
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
      - atf-tests/src/test/java/atf/speech/governance/SpeechWorkspaceGovernanceTest.java
      - pom.xml
```

Package verification retains the complete native source/JAR gates and independent consumer results, including unresolved J1 UI/layer findings. Historical controls keep their original bases.

</details>


<details>
<summary><strong>LIBRARY-OWNERSHIP-RADME-J3 - dedicated documentation and joint owner</strong></summary>

```yaml
testChanges:
  - id: LIBRARY-OWNERSHIP-README-J3
    status: VERIFIED
    base: 4425658da3bd70f9c70e3fa67748be1d0fc5a3a9
    expires: 2026-11-30
    reason: Require exactly four flat JAR/POM pairs plus the dedicated README and J0 ownership of library source and feedback; preserve physical binary identity, independent negative oracles and consumer acceptance.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=PlatformLibraryContractTest,PlatformLibraryIntegrityTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
      - atf-tests/src/test/java/atf/speech/governance/SpeechWorkspaceGovernanceTest.java
```

Negative controls reject README, additional documents, a director instead of README and the assignment
of the code or feedback to a consumer. Distributed libraries retain their coordinates and hashes.

</details>


<details>
<summary><strong>Library guides - short index and guides per library</strong></summary>

```yaml
testChanges:
  - id: LIBRARY-USAGE-GUIDES-J3
    status: VERIFIED
    base: 00eaf0402cf92c05825d95cf621d6fe2e9bb353d
    expires: 2026-11-30
    reason: Keep the exact flat binary inventory and require only the index plus four named usage guides; retain independent missing, directory and extra-file negatives, physical CodeSource and source/feedback ownership.
    proof: 'mvn -B -ntp -Dtest=PlatformLibraryContractTest,PlatformLibraryIntegrityTest,LibraryDocumentationExampleTest test'
    paths:
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
```

Examples are extracted from READMEs and checked on physical JARs. Change retains published pairs and existing
oracles.

</details>

<details>
<summary><strong>LIVE-INPUT-J3 — incremental preview, capture integrity and build facts</strong></summary>

```yaml
testChanges:
  - id: LIVE-INPUT-J3
    status: VERIFIED
    base: 255e164fded548f72acabd5f9375dacc65b07562
    expires: 2026-11-30
    reason: Reject unconfirmed source completion before FINAL, verify PCM and failure receipt identity at the ASR boundary, and reconcile documented build facts with the POM.
    proof: 'mvn -B -ntp -pl atf-test-speech,atf-tests -am -Dtest=LivePcmPipeTest,LiveSpeechTranscriberTest,LivePartialFeedComponentTest,LiveCaptureContractComponentTest,SpeechBuildFactsTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-speech/src/test/java/atf/speech/media/live/LivePipeChild.java
      - atf-speech/src/test/java/atf/speech/media/live/LivePcmPipeTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/LiveSpeechTranscriberTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/LivePartialFeedComponentTest.java
      - atf-tests/src/test/java/atf/speech/governance/SpeechBuildFactsTest.java
```

The native decoder probe needs an explicit pinned FFmpeg profile via `atf.speech.live.decoder.config`. It uses local PCM. The component controls use neither a model nor a device.

</details>

<details>
<summary><strong>LIVE-MEASUREMENT-J3 — pinned JS runtime and packet identity</strong></summary>

```yaml
testChanges:
  - id: LIVE-MEASUREMENT-J3
    status: VERIFIED
    base: 255e164fded548f72acabd5f9375dacc65b07562
    expires: 2026-11-30
    reason: Reject a changed Deno pin before launch, reconcile the failing packet with the retained trace, and bound the STOP fixture to its intended four packets.
    proof: 'mvn -B -ntp -pl atf-test-speech -am -Dtest=LivePcmPipeTest,CaptureWorkerLifecycleTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-speech/src/test/java/atf/speech/media/live/LivePcmPipeTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/CaptureWorkerLifecycleTest.java
```

</details>

<details>
<summary><strong>DIRECT-MICROPHONE-J3 — ordered startup and verified finalization</strong></summary>

```yaml
testChanges:
  - id: DIRECT-MICROPHONE-J3
    status: VERIFIED
    base: 57a822aa1756a29088a4df0710b191d76dd7582c
    expires: 2026-11-30
    reason: Exercise the direct device entry point with explicit STOP, failed ASR OPEN, failed device start, native discontinuity, overflow, timeout, PCM hash mismatch and canonical gap or overlap.
    proof: 'mvn -B -ntp -pl atf-test-speech -am -Dtest=LiveCaptureSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-speech/src/test/java/atf/speech/tests/component/LiveMicrophoneFlowComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/LiveCaptureSuite.java
```

</details>

<details>
<summary><strong>GUEST- QPC- J3 - local anchor for catch diagnosis</strong></summary>

```yaml
testChanges:
  - id: GUEST-QPC-J3
    status: VERIFIED
    base: 57a822aa1756a29088a4df0710b191d76dd7582c
    expires: 2026-11-30
    reason: Verify the QPC anchor and retain the absolute accepted PCM offset in the bounded trace, including rejected rows and omitted prefixes.
    proof: 'mvn -B -ntp -pl atf-speech -am -Dtest=CapturePacketTraceTest,CaptureWorkerLifecycleTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-speech/src/test/java/atf/speech/capture/live/CapturePacketTraceTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/CaptureWorkerLifecycleTest.java
```

</details>

<details>
<summary><strong>WASAPI-PACKET-LEASE-J3 - isolated copy and native release</strong></summary>

```yaml
testChanges:
  - id: WASAPI-PACKET-LEASE-J3
    status: VERIFIED
    base: 57a822aa1756a29088a4df0710b191d76dd7582c
    expires: 2026-11-30
    reason: Verify snapshot ownership, reject changing process buffers, and preserve a primary copy failure when zero-frame release also fails.
    proof: 'mvn -B -ntp -pl atf-speech -am -Dtest=WasapiPacketReaderTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-speech/src/test/java/atf/speech/capture/live/WasapiPacketReaderTest.java
```

</details>

<details>
<summary><strong>LONG-FILE-PERFORMANCE-J3 — external corpus and bounded transport</strong></summary>

```yaml
testChanges:
  - id: LONG-FILE-PERFORMANCE-J3
    status: VERIFIED
    base: 57a822aa1756a29088a4df0710b191d76dd7582c
    expires: 2026-11-30
    reason: Measure long local replay and independent PCM and WER, and reproduce PCM publication backpressure with a controlled sink.
    proof: 'mvn -B -ntp -pl atf-test-speech -am -Dtest=CaptureIngressTest,LongFilePerformanceE2eTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-speech/src/test/java/atf/speech/capture/live/CaptureIngressTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/LongFilePerformanceE2eTest.java
```

</details>

<details>
<summary><strong>LONG-LIVE-CAPTURE-J3 — capture and evaluation limits</strong></summary>

```yaml
testChanges:
  - id: LONG-LIVE-CAPTURE-J3
    status: VERIFIED
    base: 57a822aa1756a29088a4df0710b191d76dd7582c
    expires: 2026-11-30
    reason: Exercise long mock capture, a short tail, late faults, exact reconstruction of compact revisions, and WER under the existing work limit.
    proof: 'mvn -B -ntp -pl atf-test-speech -am -Dtest=LongLiveCaptureComponentTest,CaptureIngressTest,SherpaSessionTest,WordErrorRateOracleTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-speech/src/test/java/atf/speech/tests/component/LongLiveCaptureComponentTest.java
      - atf-speech/src/test/java/atf/speech/sherpa/SherpaSessionTest.java
```

</details>


<details>
<summary><strong>SPEECH-WEB-ADAPTER-J3 — contractul HTTP local</strong></summary>

```yaml
testChanges:
  - id: SPEECH-WEB-ADAPTER-J3
    status: VERIFIED
    base: 57a822aa1756a29088a4df0710b191d76dd7582c
    expires: 2026-11-30
    reason: Check files and microphone via HTTP, including origin, key, limits, order PCM, revisions, shutdown and cancellation.
    proof: 'mvn -B -ntp -pl atf-test-speech -am -Dtest=SpeechWebComponentTest,SpeechWebComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-speech/src/test/java/atf/speech/web/SpeechWebComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/SpeechWebComponentSuite.java
      - atf-test-speech/src/test/js/pcm-worklet.test.mjs
      - atf-test-speech/src/test/js/browser-microphone-sanity.cjs
```

</details>

<details>
<summary><strong>SPEECH-WEB-WASM-J3 - browser inference and reception audit</strong></summary>

```yaml
testChanges:
  - id: SPEECH-WEB-WASM-J3
    status: VERIFIED
    base: 73e43ca3d8bf4d0029c9243450883a6dbe02074e
    expires: 2026-11-30
    reason: Add components for Sherpa, real WASM inference sanity and Java reference audit, WER, revisions, STOP and TXT. The physical microphone remains separate.
    proof: 'node --test atf-test-speech/src/test/js/*.test.mjs; browser-wasm-sanity.cjs; mvn -pl atf-test-speech -am -Dtest=SpeechBrowserEvidenceComponentTest test with an explicit receipt'
    paths:
      - atf-test-speech/src/test/js/browser-session.test.mjs
      - atf-test-speech/src/test/js/browser-wasm-sanity.cjs
      - atf-test-speech/src/test/js/browser-microphone-sanity.cjs
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechBrowserEvidenceComponentTest.java
```

</details>

<details>
<summary><strong>SPEECH-CAPTION-WEB-J3 - independent references and endpoint</strong></summary>

```yaml
testChanges:
  - id: SPEECH-CAPTION-WEB-J3
    status: VERIFIED
    base: 07389525751bad610a77e8067eef818fccfcda9e
    expires: 2026-11-30
    reason: Add five components for references and audit oci-in of real WASM inference. WER and preview 240 remain unchanged; two passes, C remains FAIL. It is not physical acceptance or RO.
    proof: 'node --test atf-test-speech/src/test/js/*.test.mjs; mvn -pl atf-test-speech -am -Dtest=SpeechWebComponentSuite test; audit explicit CaptionInferenceEvidenceComponentTest: 2 PASS / 1 FAIL / 0 ERROR'
    paths:
      - atf-test-speech/src/test/js/browser-session.test.mjs
      - atf-test-speech/src/test/js/speech-text.test.mjs
      - atf-test-speech/src/test/js/offline-wasm-sanity.cjs
      - atf-test-speech/src/test/java/atf/speech/tests/support/captions/CaptionTrack.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/CaptionReferenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/CaptionInferenceEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/SpeechWebComponentSuite.java
      - atf-test-speech/src/test/resources/captions/sintel-en.vtt
      - atf-test-speech/src/test/resources/captions/sintel-smoke.json
```

</details>
