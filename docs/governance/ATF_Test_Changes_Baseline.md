# Registrul schimbărilor de teste J3

## Pe scurt

Testele și controalele locale aparțin proiectului J3. J0 întreține regulile și bibliotecile comune.

Pornește de aici pentru revizuirea testelor protejate, de la calea schimbată la rezultatul nativ și la istoricul controalelor.

<a id="test-change-review"></a>

## Revizuirea unei schimbări

1. Compară schimbarea cu baza Git revizuită. Consultă [profilul căilor protejate](../../config/test-change-paths.txt) pentru a stabili ce intră în revizie.
2. Caută controlul pentru aceeași bază și cale în [controalele executabile](ATF_Workspace_Test_Controls.md#test-change-review). O schimbare nouă se declară în [feedbackul responsabilului](../feedback/README.md).
3. Rulează selecția cerută de control și păstrează rezultatul nativ. [Verificarea JUnit](../../atf-tests/src/test/java/atf/speech/governance/layout/SpeechProtectedTestChangesTest.java) citește controalele și feedbackul J3.

Pentru o revizie încheiată, consultă [controalele istorice](#controale-tehnice-verificate) și [jurnalul de implementare](../execution/ATF_Speech_Implementation_Journal.md) pentru rezultatele și limitele probelor.

[Guvernanța Speech](../../atf-tests/README.md) · [Registrul bibliotecii J0](https://github.com/crististefanita/atf_j0/blob/main_RO/docs/governance/ATF_Test_Changes_Baseline.md)

[Registrul original](https://github.com/crististefanita/atf_j3/blob/e7d829c17724edf63eb330fba2fea724cd8f8d13/docs/ATF_Test_Changes_Baseline.md)

## Controale tehnice verificate

<details>
<summary><strong>Controale locale cu baza Git, căi și dovezi</strong></summary>

```yaml
testChanges:
  - id: SPEECH-INVENTORY-J3
    status: CLOSED
    base: 64364270459bde03888c2aaca163e7a64dac3326
    expires: 2026-11-30
    reason: Închide bypass-ul substring target cu inventar relativ la J3 și output-uri declarate; reutilizează descoperirea Core fără modificarea ei. Protejează binarele și Markdown în checkout-uri cu target în nume, cu nominale și probe negative; păstrează 8 module, J8 fizic și preview 240.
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
    reason: Profil Sherpa Kroko pin-uit și politici finale explicite, cu migrare schema 1 strictă; previne punctuația dublă fără rescrieri lexicale. Păstrează corpusul, expected, WER/praguri, 8 module, J8 și preview 240. Probe negative pentru mod, pinuri și text; metadatele declară politica reală.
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
    reason: Holdout EN preregistrat, micro-WER exact și probe de proveniență, zgomot, replay și audit. Păstrează referințele, pragul 0.15, politica WER și preview 240; 7 module plus Core binar. Eșecul acustic rămâne eșec, fără selecție după rezultat.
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
      Audit original STM/PCM, development/V2 fără conversații comune și control JFK independent; prag 0.15 și WER V1 intacte.
      Coverage explicit fără false completitudine; pregătire reproductibilă, 7 module plus Core binar, preview 240.
      Format-only în fixture-ul capture existent; fără schimbarea expected-urilor sau a runtime-ului Reporting.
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
    reason: Adoptă perechea J20 verificată și păstrează scopul local și Core C3. Sursele și infrastructura de test Reporting rămân la producător.
    proof: mvn -B -pl atf-test-speech,atf-tests -am "-Dtest=SpeechReportRunObservationTest,PreparationReportTest,SpeechWorkspaceGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - pom.xml

  - id: LIBRARY-OWNERSHIP-README-J3
    status: VERIFIED
    base: 4425658da3bd70f9c70e3fa67748be1d0fc5a3a9
    expires: 2026-11-30
    reason: Cere exact patru perechi JAR/POM la același nivel și fișierul README dedicat. J0 răspunde de sursele bibliotecilor și de feedback. Păstrează identitatea binarelor, oracolele negative independente și acceptanța consumatorului.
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
    reason: Păstrează inventarul exact al binarelor la același nivel și cere doar indexul și cele patru ghiduri nominale. Păstrează controalele negative independente pentru fișiere lipsă, directoare și fișiere suplimentare, originea fizică CodeSource și responsabilitatea pentru surse și feedback.
    proof: 'mvn -B -ntp -Dtest=PlatformLibraryContractTest,PlatformLibraryIntegrityTest,LibraryDocumentationExampleTest test'
    paths:
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java

  - id: LIVE-INPUT-J3
    status: VERIFIED
    base: 255e164fded548f72acabd5f9375dacc65b07562
    expires: 2026-11-30
    reason: Refuză finalizarea neconfirmată a sursei înainte de FINAL, verifică PCM și identitatea recepției de eșec la limita ASR și aliniază proprietățile de compilare documentate cu POM-ul.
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
    reason: Refuză înainte de lansare o versiune Deno diferită de cea fixată, corelează pachetul eșuat cu trasarea păstrată și limitează datele de test STOP la cele patru pachete prevăzute.
    proof: 'mvn -B -ntp -pl atf-test-speech -am -Dtest=LivePcmPipeTest,CaptureWorkerLifecycleTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-speech/src/test/java/atf/speech/media/live/LivePcmPipeTest.java
      - atf-speech/src/test/java/atf/speech/capture/live/CaptureWorkerLifecycleTest.java

  - id: SPEECH-WEB-ADAPTER-J3
    status: VERIFIED
    base: 57a822aa1756a29088a4df0710b191d76dd7582c
    expires: 2026-11-30
    reason: Verifică fișierele și microfonul prin HTTP, inclusiv originea, cheia, limitele, ordinea PCM, reviziile, oprirea și anularea.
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
    reason: Adaugă componente pentru workerul Sherpa, sanity cu inferență WASM reală și audit Java pentru referință, WER, revizii, STOP și TXT. Microfonul fizic rămâne separat.
    proof: 'node --test atf-test-speech/src/test/js/*.test.mjs; browser-wasm-sanity.cjs; mvn -pl atf-test-speech -am -Dtest=SpeechBrowserEvidenceComponentTest test cu recepție explicită'
    paths:
      - atf-test-speech/src/test/js/browser-session.test.mjs
      - atf-test-speech/src/test/js/browser-wasm-sanity.cjs
      - atf-test-speech/src/test/js/browser-microphone-sanity.cjs
      - atf-test-speech/src/test/java/atf/speech/tests/component/SpeechBrowserEvidenceComponentTest.java

  - id: SPEECH-CAPTION-WEB-J3
    status: VERIFIED
    base: 07389525751bad610a77e8067eef818fccfcda9e
    expires: 2026-11-30
    reason: Adaugă cinci componente pentru referințe și audit opt-in al inferenței WASM reale. WER și preview 240 rămân neschimbate; două recepții trec, C rămâne FAIL. Nu este acceptanță fizică sau RO.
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

<details>
<summary><strong>Control verificat pentru navigarea documentației Speech</strong></summary>

```yaml
testChanges:
  - id: J3-DOCUMENTATION-OWNERS-20261204
    status: VERIFIED
    base: e7d829c17724edf63eb330fba2fea724cd8f8d13
    expires: 2026-12-29
    reason: Regrupează documentația Speech și actualizează țintele testului factual, cu aceleași oracole de build și același inventar local.
    proof: mvn -B -pl atf-tests -am "-Dtest=SpeechBuildFactsTest,SpeechWorkspaceGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/speech/governance/SpeechBuildFactsTest.java
```

</details>
