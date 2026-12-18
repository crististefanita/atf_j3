# Controale executabile pentru testele workspace-ului

Controlul comun J0 citește aceste înregistrări legate de sursă. [Registrul istoric J3](ATF_Test_Changes_Baseline.md) păstrează comenzile și dovezile originale.

<a id="test-change-review"></a>

## Revizuirea unei schimbări

[Fluxul de revizie protejată](../../.github/workflows/test-change-review.yml) primește SHA-ul complet al strămoșului revizuit. Pentru calificarea unui control activ, completează **record_control** cu identificatorul său și **owner_feedback** cu calea fișierului Markdown urmărit de Git. Fluxul păstrează raportul Surefire original de trecere și respingerea originală a aceluiași test într-un checkout izolat din care a fost scos controlul responsabilului. J0 le leagă de domeniul pregătit și publică **j3-test-change-receipts**.

Pentru reluarea unui control verificat, folosește aceeași bază de revizie și identificatorul rulării producătoare în **receipt_run_id**. Rulează revizia pe ediția care deține controlul. După calificare, mută controlul în acest registru împreună cu digestul recepției și păstrează baza, căile și selecția de teste. Când primește o arhivă, revizia cere un control verificat pentru acea bază. [Recepții native verificate](#native-receipt-controls)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Revizuirea unei schimbări de test
    accDescr: Baza și calea aleg controlul. Proba nativă susține intrarea din registru.
    Scope["Diferență revizuită"] -->|alege| Control["Control local"]
    Control -->|indică| Proof["Probă JUnit"]
    Proof -->|susține| Record["Registru"]
```

<details>
<summary><strong>Legendă — domeniu, probă și registru</strong></summary>

- Profilul J3 stabilește căile protejate. Transmite verificării SHA-ul complet al bazei revizuite.
- Un control activ admite modificarea selectată în vederea calificării. Un control verificat cere arhiva recepțiilor native originale.
- Arhiva păstrează deciziile anterioare. Calificarea pe dispozitiv și probele acustice au propriile dovezi.

</details>

<details>
<summary><strong>Referințe — domeniu și verificare</strong></summary>

- [Domeniul căilor protejate](../../config/test-change-paths.txt)
- [Proba nativă](../../atf-tests/src/test/java/atf/speech/governance/layout/SpeechProtectedTestChangesTest.java)
- [Feedbackul responsabilului](../feedback/README.md)
- [Registrul bibliotecii J0](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/governance/ATF_Test_Changes_Baseline.md)

</details>

<details>
<summary><strong>Rulează local revizia protejată</strong></summary>

Setează `$base` la SHA-ul complet al strămoșului revizuit și `$archive` la directorul extern al recepțiilor. Pentru admiterea controalelor active, transmite `-` ca arhivă.

```powershell
$classpath = Join-Path $env:TEMP ("j3-review-" + [guid]::NewGuid() + ".txt")
mvn -B -ntp -pl atf-tests -am validate org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath "-Dmdep.outputFile=$classpath" "-Dmdep.includeScope=test"
if ($LASTEXITCODE -ne 0) { throw "Cannot resolve the review classpath" }
$resolved = (Get-Content -Raw -LiteralPath $classpath).Trim()
java '-Dfile.encoding=UTF-8' -cp $resolved tools/governance/CheckProtectedTestChanges.java . $base $archive
```

</details>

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


## J3-GOVERNED-WIP-20261212

```yaml
testChanges:
  - id: J3-GOVERNED-WIP-20261212-EN
    status: VERIFIED
    evidenceSha256: 61399e1829694e4ee6fa5822109031ef7ff79c224b001eae9899550fb2b395f1
    allowDelete: true
    base: dd48db7ec4b481860f9ac7b26c9fa7ea615579bd
    expires: 2027-03-09
    reason: Qualify the J3 workspace increment with the published J0 package and protected-test controls.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=MarkdownAnchorRulesTest,MarkdownStructureRulesTest,PlatformLibraryContractTest,PlatformLibraryIntegrityTest,ProjectReferenceGovernanceTest,SpeechAssertionSourceRulesTest,SpeechBuildFactsTest,SpeechCorpusGovernanceTest,SpeechDiagnosticScriptsTest,SpeechProtectedTestChangesTest,SpeechWorkspaceGovernanceTest,SpeechWorkspaceInventoryTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-speech/src/test/java/atf/speech/capture/live/CaptureSettingsTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/wasapi/WasapiPacketReaderTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/CaptureIngressTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/CapturePacketTraceTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/CaptureWireTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/CaptureWorkerLifecycleTest.java
      - atf-speech/src/test/java/atf/speech/quality/WordErrorRateOracleTest.java
      - atf-speech/src/test/java/atf/speech/sherpa/SherpaSessionTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/capture/LiveMicrophoneFlowComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/capture/LongLiveCaptureComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/corpus/AmiDialogueCorpusComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/corpus/CosmosDialogueCorpusComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/corpus/ElephantsDreamDialogueCorpusComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/corpus/FilmDialogueCorpusComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/corpus/LibriSpeechCorpusComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/corpus/SintelFullDialogueCorpusComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/corpus/SpriteFrightDialogueCorpusComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/evidence/CaptionInferenceEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/evidence/CaptionReferenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/evidence/FilmDialogueInferenceEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/evidence/LibriSpeechInferenceEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/evidence/WhisperCppDialogueInferenceEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/FilmDialogueComponentSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/LibriSpeechComponentSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/capture/LiveCaptureSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/captions/CaptionTrack.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/captions/FilmDialogueCorpus.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/corpora/LibriSpeechCorpus.java
      - atf-test-speech/src/test/java/atf/speech/web/SpeechWebComponentTest.java
      - atf-test-speech/src/test/js/browser-microphone-sanity.cjs
      - atf-test-speech/src/test/js/browser-session.test.mjs
      - atf-test-speech/src/test/js/browser-wasm-sanity.cjs
      - atf-test-speech/src/test/js/microphone-interruption.test.mjs
      - atf-test-speech/src/test/js/pcm-worklet.test.mjs
      - atf-test-speech/src/test/js/speech-text.test.mjs
      - atf-test-speech/src/test/js/wasm-evidence.cjs
      - atf-test-speech/src/test/js/wasm-evidence.test.mjs
      - atf-test-speech/src/test/resources/audio/ami-dialogue/ami-complete-handoff.wav
      - atf-test-speech/src/test/resources/audio/ami-dialogue/ami-overlapping-introductions.wav
      - atf-test-speech/src/test/resources/audio/ami-dialogue/ami-short-context.wav
      - atf-test-speech/src/test/resources/audio/ami-dialogue/ami-short-handoff.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/cosmos-dialogue-2m19_8-to-2m39_8.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/ed-clockwork-warning.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/ed-eyes-command.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/ed-left-right-dialogue.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/ed-safety-interruption.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/sintel-dragonlands-turn.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/sintel-long-pause.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/sprite-fright-distress-run.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/sprite-fright-fast-banter.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/sprite-fright-interruption.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/sprite-fright-snail-intro.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/sprite-fright-sprite-exchange.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/tos-dialogue-opening.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/tos-fast-captain-barley.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/tos-fast-celia-thom.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/tos-same-speaker-continuation.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/tos-scene-call-interrupt.wav
      - atf-test-speech/src/test/resources/audio/librispeech/116-288048-0000.wav
      - atf-test-speech/src/test/resources/audio/librispeech/2035-147960-0000.wav
      - atf-test-speech/src/test/resources/audio/librispeech/2086-149220-0023.wav
      - atf-test-speech/src/test/resources/audio/librispeech/2277-149896-0000.wav
      - atf-test-speech/src/test/resources/audio/librispeech/3660-172183-0000.wav
      - atf-test-speech/src/test/resources/audio/librispeech/8288-274150-0003.wav
      - atf-test-speech/src/test/resources/audio/librispeech/manifest.json
      - atf-test-speech/src/test/resources/captions/TOS-en.srt
      - atf-test-speech/src/test/resources/captions/ami/ES2002a.A.words.xml
      - atf-test-speech/src/test/resources/captions/ami/ES2002a.B.words.xml
      - atf-test-speech/src/test/resources/captions/ami/ES2002a.C.words.xml
      - atf-test-speech/src/test/resources/captions/ami/ES2002a.D.words.xml
      - atf-test-speech/src/test/resources/captions/ami/es2002a-development.json
      - atf-test-speech/src/test/resources/captions/cosmos-laundromat-dialogue.json
      - atf-test-speech/src/test/resources/captions/cosmos-laundromat-en-dialogue.srt
      - atf-test-speech/src/test/resources/captions/elephants-dream-dialogue.json
      - atf-test-speech/src/test/resources/captions/elephants-dream-en.srt
      - atf-test-speech/src/test/resources/captions/sintel-full-dialogue.json
      - atf-test-speech/src/test/resources/captions/sintel-full-en.srt
      - atf-test-speech/src/test/resources/captions/sintel-smoke.json
      - atf-test-speech/src/test/resources/captions/sprite-fright-dialogue.json
      - atf-test-speech/src/test/resources/captions/sprite-fright-en-source.srt
      - atf-test-speech/src/test/resources/captions/tears-of-steel-dialogue.json
      - atf-tests/src/test/java/atf/speech/governance/SpeechCorpusGovernanceTest.java
      - pom.xml
  - id: J3-GOVERNED-WIP-20261212-RO
    status: VERIFIED
    evidenceSha256: 062a2a98b6ebb7163a3bd51243bcfb05e7cecbd7d6e5535e509a6ddcf180a301
    allowDelete: true
    base: 3d6f5326cc0c730683ce3750e83ad6ccf6ebf119
    expires: 2027-03-09
    reason: Califică incrementul J3 prin regulile J0 pentru pachete și pentru modificarea testelor protejate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=MarkdownAnchorRulesTest,MarkdownStructureRulesTest,PlatformLibraryContractTest,PlatformLibraryIntegrityTest,ProjectReferenceGovernanceTest,SpeechAssertionSourceRulesTest,SpeechBuildFactsTest,SpeechCorpusGovernanceTest,SpeechDiagnosticScriptsTest,SpeechProtectedTestChangesTest,SpeechWorkspaceGovernanceTest,SpeechWorkspaceInventoryTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-speech/src/test/java/atf/speech/capture/live/CaptureSettingsTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/wasapi/WasapiPacketReaderTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/CaptureIngressTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/CapturePacketTraceTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/CaptureWireTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/windows/CaptureWorkerLifecycleTest.java
      - atf-speech/src/test/java/atf/speech/quality/WordErrorRateOracleTest.java
      - atf-speech/src/test/java/atf/speech/sherpa/SherpaSessionTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/capture/LiveMicrophoneFlowComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/capture/LongLiveCaptureComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/corpus/AmiDialogueCorpusComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/corpus/CosmosDialogueCorpusComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/corpus/ElephantsDreamDialogueCorpusComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/corpus/FilmDialogueCorpusComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/corpus/LibriSpeechCorpusComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/corpus/SintelFullDialogueCorpusComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/corpus/SpriteFrightDialogueCorpusComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/evidence/CaptionInferenceEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/evidence/CaptionReferenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/evidence/FilmDialogueInferenceEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/evidence/LibriSpeechInferenceEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/evidence/WhisperCppDialogueInferenceEvidenceComponentTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/FilmDialogueComponentSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/LibriSpeechComponentSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/suites/capture/LiveCaptureSuite.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/captions/CaptionTrack.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/captions/FilmDialogueCorpus.java
      - atf-test-speech/src/test/java/atf/speech/tests/support/corpora/LibriSpeechCorpus.java
      - atf-test-speech/src/test/java/atf/speech/web/SpeechWebComponentTest.java
      - atf-test-speech/src/test/js/browser-microphone-sanity.cjs
      - atf-test-speech/src/test/js/browser-session.test.mjs
      - atf-test-speech/src/test/js/browser-wasm-sanity.cjs
      - atf-test-speech/src/test/js/microphone-interruption.test.mjs
      - atf-test-speech/src/test/js/pcm-worklet.test.mjs
      - atf-test-speech/src/test/js/speech-text.test.mjs
      - atf-test-speech/src/test/js/wasm-evidence.cjs
      - atf-test-speech/src/test/js/wasm-evidence.test.mjs
      - atf-test-speech/src/test/resources/audio/ami-dialogue/ami-complete-handoff.wav
      - atf-test-speech/src/test/resources/audio/ami-dialogue/ami-overlapping-introductions.wav
      - atf-test-speech/src/test/resources/audio/ami-dialogue/ami-short-context.wav
      - atf-test-speech/src/test/resources/audio/ami-dialogue/ami-short-handoff.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/cosmos-dialogue-2m19_8-to-2m39_8.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/ed-clockwork-warning.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/ed-eyes-command.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/ed-left-right-dialogue.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/ed-safety-interruption.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/sintel-dragonlands-turn.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/sintel-long-pause.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/sprite-fright-distress-run.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/sprite-fright-fast-banter.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/sprite-fright-interruption.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/sprite-fright-snail-intro.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/sprite-fright-sprite-exchange.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/tos-dialogue-opening.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/tos-fast-captain-barley.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/tos-fast-celia-thom.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/tos-same-speaker-continuation.wav
      - atf-test-speech/src/test/resources/audio/film-dialogue/tos-scene-call-interrupt.wav
      - atf-test-speech/src/test/resources/audio/librispeech/116-288048-0000.wav
      - atf-test-speech/src/test/resources/audio/librispeech/2035-147960-0000.wav
      - atf-test-speech/src/test/resources/audio/librispeech/2086-149220-0023.wav
      - atf-test-speech/src/test/resources/audio/librispeech/2277-149896-0000.wav
      - atf-test-speech/src/test/resources/audio/librispeech/3660-172183-0000.wav
      - atf-test-speech/src/test/resources/audio/librispeech/8288-274150-0003.wav
      - atf-test-speech/src/test/resources/audio/librispeech/manifest.json
      - atf-test-speech/src/test/resources/captions/TOS-en.srt
      - atf-test-speech/src/test/resources/captions/ami/ES2002a.A.words.xml
      - atf-test-speech/src/test/resources/captions/ami/ES2002a.B.words.xml
      - atf-test-speech/src/test/resources/captions/ami/ES2002a.C.words.xml
      - atf-test-speech/src/test/resources/captions/ami/ES2002a.D.words.xml
      - atf-test-speech/src/test/resources/captions/ami/es2002a-development.json
      - atf-test-speech/src/test/resources/captions/cosmos-laundromat-dialogue.json
      - atf-test-speech/src/test/resources/captions/cosmos-laundromat-en-dialogue.srt
      - atf-test-speech/src/test/resources/captions/elephants-dream-dialogue.json
      - atf-test-speech/src/test/resources/captions/elephants-dream-en.srt
      - atf-test-speech/src/test/resources/captions/sintel-full-dialogue.json
      - atf-test-speech/src/test/resources/captions/sintel-full-en.srt
      - atf-test-speech/src/test/resources/captions/sintel-smoke.json
      - atf-test-speech/src/test/resources/captions/sprite-fright-dialogue.json
      - atf-test-speech/src/test/resources/captions/sprite-fright-en-source.srt
      - atf-test-speech/src/test/resources/captions/tears-of-steel-dialogue.json
      - atf-tests/src/test/java/atf/speech/governance/SpeechCorpusGovernanceTest.java
      - pom.xml
```

<a id="native-receipt-controls"></a>
## Controale cu recepții native

Arhivele originale conțin testul Surefire selectat și respingerea lui pentru aceeași schimbare protejată după scoaterea controlului responsabilului dintr-un checkout izolat. Controalele păstrează digesturile folosite de J0. [Rularea producătoare EN](https://github.com/crististefanita/atf_j3/actions/runs/50327604778) · [Rularea producătoare RO](https://github.com/crististefanita/atf_j3/actions/runs/50327609357)

```yaml
testChanges:
  - id: J3-NATIVE-RECEIPT-REVIEW-EN
    status: VERIFIED
    evidenceSha256: 61195eefdede608aad72e87fa11863ffff39e9c002951e73559a4cf857fe9c16
    base: e9391baa403e90f074cdf3671855e933df9661c2
    expires: 2027-03-19
    reason: Allow the native J3 admission test to validate receipts through the shared J0 evidence property.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=atf.speech.governance.layout.SpeechProtectedTestChangesTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/speech/governance/layout/SpeechProtectedTestChangesTest.java
  - id: J3-NATIVE-RECEIPT-REVIEW-RO
    status: VERIFIED
    evidenceSha256: 1d13b80c1b28a50171b7ca47735c97e4b1d6d4acbbe8d04482ce0345c3142b6c
    base: 38b56389ebdbfa67d94580bf4e170ba86c24c406
    expires: 2027-03-19
    reason: Permite testului nativ J3 de admitere să valideze recepții prin proprietatea comună J0.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=atf.speech.governance.layout.SpeechProtectedTestChangesTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/speech/governance/layout/SpeechProtectedTestChangesTest.java
```
