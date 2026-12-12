# Controale executabile pentru testele workspace-ului

Controlul comun J0 citește aceste înregistrări legate de sursă. [Registrul istoric J3](ATF_Test_Changes_Baseline.md) păstrează comenzile și dovezile originale.


## J3-DOC-GOVERNANCE-PACKAGES-20261210

```yaml
testChanges:
  - id: J3-DOC-GOVERNANCE-PACKAGES-20261210-EN
    status: VERIFIED
    evidenceSha256: 62702717d939c48808742aa16d783f14c146f07fe89d65203c127be15fe900a6
    allowDelete: true
    base: 80a23e3f4a28a0ec2734d41a461e2dddddce0e19
    expires: 2027-03-09
    reason: Apply the published J0 budget to the J3 documentation and workspace-governance Java packages.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=SpeechWorkspaceGovernanceTest,SpeechProtectedTestChangesTest,MarkdownStructureRulesTest,MarkdownAnchorRulesTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/pom.xml
      - atf-tests/src/test/java/atf/speech/governance/MarkdownAnchorRulesTest.java
      - atf-tests/src/test/java/atf/speech/governance/MarkdownFixture.java
      - atf-tests/src/test/java/atf/speech/governance/MarkdownStructureRulesTest.java
      - atf-tests/src/test/java/atf/speech/governance/SpeechWorkspaceGovernanceTest.java
      - atf-tests/src/test/java/atf/speech/governance/documentation/MarkdownAnchorRulesTest.java
      - atf-tests/src/test/java/atf/speech/governance/documentation/MarkdownFixture.java
      - atf-tests/src/test/java/atf/speech/governance/documentation/MarkdownStructureRulesTest.java
      - atf-tests/src/test/java/atf/speech/governance/layout/SpeechProtectedTestChangesTest.java
      - atf-tests/src/test/java/atf/speech/governance/layout/WorkspaceDirectoryBudget.java
      - config/atf-governance-tools/atf-governance-kit-1.0.0-g19.pom
      - config/test-change-paths.txt
      - pom.xml
  - id: J3-DOC-GOVERNANCE-PACKAGES-20261210-RO
    status: VERIFIED
    evidenceSha256: 22b541ae57c7ef63a39705a817574f3370bd8c3ad4d683fdf6c0bba6311af6f3
    allowDelete: true
    base: a1ddc5b7e55aa57f74df8ff834d0646e70ab4495
    expires: 2027-03-09
    reason: Aplică pragul publicat în J0 documentației și pachetelor Java de guvernanță din J3.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=SpeechWorkspaceGovernanceTest,SpeechProtectedTestChangesTest,MarkdownStructureRulesTest,MarkdownAnchorRulesTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/pom.xml
      - atf-tests/src/test/java/atf/speech/governance/MarkdownAnchorRulesTest.java
      - atf-tests/src/test/java/atf/speech/governance/MarkdownFixture.java
      - atf-tests/src/test/java/atf/speech/governance/MarkdownStructureRulesTest.java
      - atf-tests/src/test/java/atf/speech/governance/SpeechWorkspaceGovernanceTest.java
      - atf-tests/src/test/java/atf/speech/governance/documentation/MarkdownAnchorRulesTest.java
      - atf-tests/src/test/java/atf/speech/governance/documentation/MarkdownFixture.java
      - atf-tests/src/test/java/atf/speech/governance/documentation/MarkdownStructureRulesTest.java
      - atf-tests/src/test/java/atf/speech/governance/layout/SpeechProtectedTestChangesTest.java
      - atf-tests/src/test/java/atf/speech/governance/layout/WorkspaceDirectoryBudget.java
      - config/atf-governance-tools/atf-governance-kit-1.0.0-g19.pom
      - config/test-change-paths.txt
      - pom.xml
```


## J3-SPEECH-PACKAGES-20261212

```yaml
testChanges:
  - id: J3-SPEECH-PACKAGES-20261212-EN
    status: VERIFIED
    evidenceSha256: bd56e73123ed7cb64f768db05cc741d1667a1933ec768671f75e7e6fa985d8ac
    allowDelete: true
    base: c5ea0d4c888997f1d49c2611235979dd32ae4ef5
    expires: 2027-03-09
    reason: Apply the published J0 budget to all J3 Maven source sets and regroup the existing speech tests.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=SpeechWorkspaceGovernanceTest,SpeechProtectedTestChangesTest,MarkdownStructureRulesTest,MarkdownAnchorRulesTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-speech/src/test/java/atf/speech/capture/live/CaptureIngressTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/CapturePacketTraceTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/CaptureWireTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/CaptureWorkerLifecycleTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/FakeBinaryCaptureWorker.java
      - atf-speech/src/test/java/atf/speech/capture/live/FakeCaptureWorker.java
      - atf-speech/src/test/java/atf/speech/capture/live/RenderSilenceFormatTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/WindowsPcmSourceTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/wasapi/RenderSilenceFormatTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/CaptureIngressTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/CapturePacketTraceTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/CaptureWireTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/CaptureWorkerLifecycleTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/FakeBinaryCaptureWorker.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/FakeCaptureWorker.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/WindowsPcmSourceTest.java
      - atf-speech/src/test/java/atf/speech/sherpa/SherpaFinalTextProfileTest.java
      - atf-speech/src/test/java/atf/speech/sherpa/SherpaSettingsTest.java
      - atf-speech/src/test/java/atf/speech/sherpa/SherpaTestProfiles.java
      - atf-speech/src/test/java/atf/speech/sherpa/text/SherpaFinalTextProfileTest.java
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/CorpusCoverageTest.java
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/CorpusObservationTest.java
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/corpus/CorpusCoverageTest.java
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/corpus/CorpusObservationTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/CanonicalPreparationComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/CaptionInferenceEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/CaptionReferenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/DeviceCaptureComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/LiveCaptureContractComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/LivePartialFeedComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/MediaFileComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/PcmFileComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechBrowserEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechReferenceAuditComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechReferenceControlComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechSilenceGuardComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechStudyContractComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/StreamingMediaComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/capture/DeviceCaptureComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/capture/LiveCaptureContractComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/capture/LivePartialFeedComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/capture/SpeechSilenceGuardComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/evidence/CaptionInferenceEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/evidence/CaptionReferenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/evidence/SpeechBrowserEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/media/CanonicalPreparationComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/media/MediaFileComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/media/PcmFileComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/media/StreamingMediaComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/LiveCaptureE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/LoopbackSpeechE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/MicrophoneSpeechE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/SpeechHoldoutE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/SpeechStudyE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/capture/LiveCaptureE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/capture/LoopbackSpeechE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/capture/MicrophoneSpeechE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/BlindStudyGate.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/BlindStudyGateTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/ControlledNoise.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/FrozenHoldout.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/FrozenStudy.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/FrozenStudyTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/HoldoutPreparation.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/OriginalReferenceAuthority.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/OriginalReferenceAuthorityTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/PcmPayloadAudit.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/PcmPayloadAuditTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/StudyPreparation.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/StudyReviewPackage.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/reference/OriginalReferenceAuthority.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/reference/OriginalReferenceAuthorityTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/reference/PcmPayloadAudit.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/reference/PcmPayloadAuditTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/study/FrozenStudy.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/study/FrozenStudyTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/study/StudyPreparation.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/study/StudyReviewPackage.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/LiveCaptureSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/SherpaFileE2eSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/SpeechFileComponentSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/SpeechFileE2eSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/SpeechWebComponentSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/StreamingMediaSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/capture/LiveCaptureSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/file/SherpaFileE2eSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/file/SpeechFileComponentSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/file/SpeechFileE2eSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/ControlledDeviceSpeechRuns.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/ControlledSpeechPlayback.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/NativeCaptureRuns.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/capture/ControlledDeviceSpeechRuns.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/capture/ControlledSpeechPlayback.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/capture/NativeCaptureRuns.java
      - atf-tests/src/test/java/atf/speech/governance/SpeechWorkspaceGovernanceTest.java
      - atf-tests/src/test/java/atf/speech/governance/layout/WorkspaceDirectoryBudget.java
  - id: J3-SPEECH-PACKAGES-20261212-RO
    status: VERIFIED
    evidenceSha256: 4654acd4f37aab9a54514e484b99b2c1ccaed5fe55cd23470aab8571f3a5765a
    allowDelete: true
    base: 7fafea0521b41e4ce5db248c688de0d2b4c4212f
    expires: 2027-03-09
    reason: Aplică pragul publicat în J0 tuturor surselor Maven din J3 și grupează testele speech existente.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=SpeechWorkspaceGovernanceTest,SpeechProtectedTestChangesTest,MarkdownStructureRulesTest,MarkdownAnchorRulesTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-speech/src/test/java/atf/speech/capture/live/CaptureIngressTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/CapturePacketTraceTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/CaptureWireTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/CaptureWorkerLifecycleTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/FakeBinaryCaptureWorker.java
      - atf-speech/src/test/java/atf/speech/capture/live/FakeCaptureWorker.java
      - atf-speech/src/test/java/atf/speech/capture/live/RenderSilenceFormatTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/WindowsPcmSourceTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/wasapi/RenderSilenceFormatTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/CaptureIngressTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/CapturePacketTraceTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/CaptureWireTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/CaptureWorkerLifecycleTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/FakeBinaryCaptureWorker.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/FakeCaptureWorker.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/WindowsPcmSourceTest.java
      - atf-speech/src/test/java/atf/speech/sherpa/SherpaFinalTextProfileTest.java
      - atf-speech/src/test/java/atf/speech/sherpa/SherpaSettingsTest.java
      - atf-speech/src/test/java/atf/speech/sherpa/SherpaTestProfiles.java
      - atf-speech/src/test/java/atf/speech/sherpa/text/SherpaFinalTextProfileTest.java
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/CorpusCoverageTest.java
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/CorpusObservationTest.java
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/corpus/CorpusCoverageTest.java
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/corpus/CorpusObservationTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/CanonicalPreparationComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/CaptionInferenceEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/CaptionReferenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/DeviceCaptureComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/LiveCaptureContractComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/LivePartialFeedComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/MediaFileComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/PcmFileComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechBrowserEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechReferenceAuditComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechReferenceControlComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechSilenceGuardComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechStudyContractComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/StreamingMediaComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/capture/DeviceCaptureComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/capture/LiveCaptureContractComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/capture/LivePartialFeedComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/capture/SpeechSilenceGuardComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/evidence/CaptionInferenceEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/evidence/CaptionReferenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/evidence/SpeechBrowserEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/media/CanonicalPreparationComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/media/MediaFileComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/media/PcmFileComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/media/StreamingMediaComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/LiveCaptureE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/LoopbackSpeechE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/MicrophoneSpeechE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/SpeechHoldoutE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/SpeechStudyE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/capture/LiveCaptureE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/capture/LoopbackSpeechE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/e2e/capture/MicrophoneSpeechE2eTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/BlindStudyGate.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/BlindStudyGateTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/ControlledNoise.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/FrozenHoldout.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/FrozenStudy.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/FrozenStudyTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/HoldoutPreparation.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/OriginalReferenceAuthority.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/OriginalReferenceAuthorityTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/PcmPayloadAudit.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/PcmPayloadAuditTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/StudyPreparation.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/StudyReviewPackage.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/reference/OriginalReferenceAuthority.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/reference/OriginalReferenceAuthorityTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/reference/PcmPayloadAudit.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/reference/PcmPayloadAuditTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/study/FrozenStudy.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/study/FrozenStudyTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/study/StudyPreparation.java
      - atf-test-speech/src/test/java/atf/speech/tests/holdout/study/StudyReviewPackage.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/LiveCaptureSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/SherpaFileE2eSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/SpeechFileComponentSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/SpeechFileE2eSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/SpeechWebComponentSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/StreamingMediaSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/capture/LiveCaptureSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/file/SherpaFileE2eSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/file/SpeechFileComponentSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/file/SpeechFileE2eSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/ControlledDeviceSpeechRuns.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/ControlledSpeechPlayback.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/NativeCaptureRuns.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/capture/ControlledDeviceSpeechRuns.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/capture/ControlledSpeechPlayback.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/capture/NativeCaptureRuns.java
      - atf-tests/src/test/java/atf/speech/governance/SpeechWorkspaceGovernanceTest.java
      - atf-tests/src/test/java/atf/speech/governance/layout/WorkspaceDirectoryBudget.java
```
