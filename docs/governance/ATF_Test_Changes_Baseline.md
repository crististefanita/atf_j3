<a id="registrul-schimbărilor-de-teste-j3"></a>
# J3 Test Change Log

<a id="pe-scurt"></a>
## Overview

The tests for transcription, audio capture, corpora, metrics and Validation belong to this project. J0 maintains [common libraries](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/governance/ATF_Governance_Library.md) and [their test record](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/governance/ATF_Test_Changes_Baseline.md).

[Speech Governance](../../atf-tests/README.md) checks the reactor, corpora and documentation. The Git revision records the baseline and evidence for each test change.

The review requires an immutable Git baseline, compliance with the rules, exact paths and local verification in TMP. Historical controls covering other projects are consulted in [the original register](https://github.com/crististefanita/atf_j3/blob/e7d829c17724edf63eb330fba2fea724cd8f8d13/docs/ATF_Test_Changes_Baseline.md).

<a id="controale-tehnice-verificate"></a>
## Technical controls verified

<details>
<summary><strong>Local controls with the Git base, paths and proofs</strong></summary>

```yaml
testChanges:
  - id: SPEECH-INVENTORY-J3
    status: CLOSED
    base: 64364270459bde03888c2aaca163e7a64dac3326
    expires: 2026-11-30
    reason: Close the target substring bypass with a J3-relative inventory and declared output directories. Reuse Core discovery unchanged. Verify binaries and Markdown in checkouts with target in their name using positive and negative checks. Retain the eight modules, the physical J8 artifact and the 240-character preview.
    proof: 'mvn -B -ntp -pl atf-tests -am "-Dtest=SpeechWorkspaceInventoryTest,SpeechWorkspaceGovernanceTest,SpeechCorpusGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-tests/pom.xml
      - atf-tests/src/test/java/atf/speech/governance/SpeechWorkspaceInventoryTest.java
      - atf-tests/src/test/java/atf/speech/governance/SpeechWorkspaceGovernanceTest.java
      - atf-tests/src/test/java/atf/speech/governance/SpeechCorpusGovernanceTest.java

  - id: SHERPA-QUALITY-J3
    status: VERIFIED
    base: 64364270459bde03888c2aaca163e7a64dac3326
    expires: 2026-11-30
    reason: Use a pinned Sherpa Kroko profile, explicit final-text policies and strict schema 1 migration. Avoid duplicate punctuation while preserving words, corpus, expected text, WER and its thresholds, eight modules, J8 and the 240-character preview. Negative checks cover mode, pins and text. Metadata declares the applied policy.
    proof: 'mvn -B -ntp test'
    paths:
      - atf-speech/src/test/java/atf/speech/sherpa/SherpaFinalTextProfileTest.java
      - atf-speech/src/test/java/atf/speech/sherpa/FakeSherpaWorker.java
      - atf-speech/src/test/java/atf/speech/sherpa/SherpaWorkerConnectionTest.java
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/StreamingObservationTest.java

  - id: SHERPA-HOLDOUT-J3
    status: VERIFIED
    base: c44d7550c303720a8dd472cbae92769d9b87ca01
    expires: 2026-11-30
    reason: Preregister the English holdout and use exact micro-WER with provenance, noise, replay and audit checks. Preserve references, the 0.15 threshold, WER policy and the 240-character preview with seven modules plus the Core binary. Keep acoustic failures in the result and freeze the selection before execution.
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

  - id: REFERENCE-STUDY-J3
    status: VERIFIED
    base: 9f5cd2f75a46f930d39f8fdaa8e1d765c8f71d48
    expires: 2026-11-30
    reason: >
      Audit original STM/PCM, disjoint development and V2 conversations, and an independent JFK control. Retain the 0.15 threshold and V1 WER.
      Report actual coverage and reproducible preparation for seven modules plus the Core binary and a 240-character preview.
      The existing capture fixture receives formatting changes only. Preserve expected values and the Reporting runtime.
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

  - id: REPORT-J20-ADOPTION-J3-20261104
    status: VERIFIED
    base: b287f5217f1b58fe0cf450f88ee73b488c190843
    expires: 2026-11-30
    reason: Adopt the verified J20 pair without Reporting source or harness; retain local scope and Core C3.
    proof: mvn -B -pl atf-test-speech,atf-tests -am "-Dtest=SpeechReportRunObservationTest,PreparationReportTest,SpeechWorkspaceGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - pom.xml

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

  - id: LIVE-MEASUREMENT-J3
    status: VERIFIED
    base: 255e164fded548f72acabd5f9375dacc65b07562
    expires: 2026-11-30
    reason: Reject a changed Deno pin before launch, reconcile the failing packet with the retained trace, and bound the STOP fixture to its intended four packets.
    proof: 'mvn -B -ntp -pl atf-test-speech -am -Dtest=LivePcmPipeTest,CaptureWorkerLifecycleTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-speech/src/test/java/atf/speech/media/live/LivePcmPipeTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/CaptureWorkerLifecycleTest.java

  - id: SPEECH-WEB-ADAPTER-J3
    status: VERIFIED
    base: 57a822aa1756a29088a4df0710b191d76dd7582c
    expires: 2026-11-30
    reason: Verify files and microphone input over HTTP, including origin, key, limits, PCM ordering, revisions, stopping and cancellation.
    proof: 'mvn -B -ntp -pl atf-test-speech -am -Dtest=SpeechWebComponentTest,SpeechWebComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-speech/src/test/java/atf/speech/web/SpeechWebComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/SpeechWebComponentSuite.java
      - atf-test-speech/src/test/js/pcm-worklet.test.mjs
      - atf-test-speech/src/test/js/browser-microphone-sanity.cjs

  - id: SPEECH-WEB-WASM-J3
    status: VERIFIED
    base: 73e43ca3d8bf4d0029c9243450883a6dbe02074e
    expires: 2026-11-30
    reason: Add Sherpa worker component checks, a smoke check with actual WASM inference and a Java audit for reference, WER, revisions, STOP and TXT. Physical microphone acceptance is separate.
    proof: 'node --test atf-test-speech/src/test/js/*.test.mjs; browser-wasm-sanity.cjs; mvn -pl atf-test-speech -am -Dtest=SpeechBrowserEvidenceComponentTest test with an explicit receipt'
    paths:
      - atf-test-speech/src/test/js/browser-session.test.mjs
      - atf-test-speech/src/test/js/browser-wasm-sanity.cjs
      - atf-test-speech/src/test/js/browser-microphone-sanity.cjs
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechBrowserEvidenceComponentTest.java

  - id: SPEECH-CAPTION-WEB-J3
    status: VERIFIED
    base: 07389525751bad610a77e8067eef818fccfcda9e
    expires: 2026-11-30
    reason: Add five component checks for references and opt-in audit of actual WASM inference. Preserve WER and the 240-character preview. Two receipts pass and C remains FAIL. The evidence covers neither physical capture nor Romanian recognition.
    proof: 'node --test atf-test-speech/src/test/js/*.test.mjs; mvn -pl atf-test-speech -am -Dtest=SpeechWebComponentSuite test; explicit CaptionInferenceEvidenceComponentTest audit: 2 PASS / 1 FAIL / 0 ERROR'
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

<details>
<summary><strong>Checked control for navigating the Speech documentation</strong></summary>

```yaml
testChanges:
  - id: J3-DOCUMENTATION-OWNERS-20261204
    status: VERIFIED
    base: e7d829c17724edf63eb330fba2fea724cd8f8d13
    expires: 2026-12-29
    reason: Regroup Speech documentation and update the links used by the build facts test while retaining its build oracles and local inventory.
    proof: mvn -B -pl atf-tests -am "-Dtest=SpeechBuildFactsTest,SpeechWorkspaceGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/speech/governance/SpeechBuildFactsTest.java
```

</details>
