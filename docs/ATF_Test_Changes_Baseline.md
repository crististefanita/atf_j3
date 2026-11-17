# ATF J3 — controale de modificare a testelor

## Pe scurt

Acest registru păstrează baza și scope-ul schimbărilor verificate. J3 are
șapte verificări proprii de guvernanță; registrul nu pretinde existența
unui gate Git de testChanges echivalent celui J0. Contractele rămân la owner,
iar rezultatele și limitele în [jurnal](ATF_Speech_Implementation_Journal.md).

<details>
<summary><strong>Control tehnic verificat — CONTRACTS-J3-96</strong></summary>

```yaml
testChanges:
  - id: CONTRACTS-J3-96
    status: VERIFIED
    base: cc70d0729a8544a7c143d59c16f22786cfafd94b
    expires: 2026-11-30
    reason: Corectează profilurile strict typed, dovada media fără ASR și WER exact cu resurse explicite; păstrează 8 module, preview 240, oracolele independente și verdicturile native. Integrează contractele Validation și toleranța numerică din Kit.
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
<summary><strong>Control verificat — MIME-CORE-J3</strong></summary>

```yaml
testChanges:
  - id: MIME-CORE-J3
    status: VERIFIED
    base: cc70d0729a8544a7c143d59c16f22786cfafd94b
    expires: 2026-11-30
    reason: Adoptă clasificarea MIME prin Core la owner și consumeri; păstrează contains literal. Probele Core disting înainte/după dispatch la 10 ms, cu clock controlat, snapshot, anulare și cauza diagnosticului originale; fără schimbarea implementării Core, a Reporting, a modulelor ori a preview-ului 240.
    proof: 'mvn -B -ntp -pl atf-core,atf-validation -am "-Dtest=ApiDiagnosticIsolationTest,ApiTerminalExecutionEvidenceTest,JsonMediaTypeContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-validation/src/test/java/atf/validation/media/JsonMediaTypeContractTest.java
      - atf-core/src/test/java/atf/core/http/diagnostics/ApiDiagnosticIsolationTest.java
      - atf-core/src/test/java/atf/core/http/execution/ApiTerminalExecutionEvidenceTest.java
```

</details>


<details>
<summary><strong>Control verificat — MIME-LIVE-J3</strong></summary>

```yaml
testChanges:
  - id: MIME-LIVE-J3
    status: VERIFIED
    base: ce860d15695b0cf7635b09abbf45442ce086ff3b
    expires: 2026-11-30
    reason: Revalidează aceleași schimbări MIME și probe Core după commit-ul live concurent; sursele verificate sunt neschimbate. Păstrează controalele istorice la bazele originale, fără Reporting source sau teste generice noi.
    proof: 'mvn -B -ntp -pl atf-core,atf-validation,atf-tests -am "-Dtest=ApiDiagnosticIsolationTest,ApiTerminalExecutionEvidenceTest,JsonMediaTypeContractTest,SpeechWorkspaceGovernanceTest,SpeechCorpusGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-validation/src/test/java/atf/validation/media/JsonMediaTypeContractTest.java
      - atf-core/src/test/java/atf/core/http/diagnostics/ApiDiagnosticIsolationTest.java
      - atf-core/src/test/java/atf/core/http/execution/ApiTerminalExecutionEvidenceTest.java
```

</details>

<details>
<summary><strong>Control verificat — SPEECH-INVENTORY-J3</strong></summary>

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

Controlul SPEECH-INVENTORY-J3 rămâne verificat istoric, cu bază, căi și dovadă neschimbate.
Statusul CLOSED îl arhivează după preluarea explicită a căilor de către DOC-AUDIT-J3 pe aceeași bază; controalele Sherpa concurente rămân intacte.


<details>
<summary><strong>Control verificat — DOC-AUDIT-J3</strong></summary>

```yaml
testChanges:
  - id: DOC-AUDIT-J3
    status: VERIFIED
    base: 64364270459bde03888c2aaca163e7a64dac3326
    expires: 2026-11-30
    reason: Guvernanță CommonMark/GFM pentru ancore, tabele și details; audit TEST BODY la fiecare invocare component/E2E. Reconciliere cumulativă pe aceeași bază cu inventarul deja verificat; arhivează controlul anterior fără rebazare. Păstrează 8 module, preview 240 și J8 fizic.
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
<summary><strong>Control verificat — SHERPA-QUALITY-J3</strong></summary>

```yaml
testChanges:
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
    reason: Separă semantic regresiile assertion requirement prin API-ul public Kit, păstrând integral cele zece cazuri și fixture-urile negative controlate prin Launcher. Pragul opt nu este relaxat; numele claselor și selecțiile finite rămân stabile.
    proof: mvn -B -pl atf-test-kit -am test
    paths:
      - atf-test-kit/src/test/java/atf/testkit/assertions/requirements/TestBodyAssertionRequirementTest.java
      - atf-test-kit/src/test/java/atf/testkit/assertions/requirements/TestBodyAssertionRequirementComponentTest.java
```

</details>
<details>
<summary><strong>Control verificat — SHERPA-HOLDOUT-J3</strong></summary>

```yaml
testChanges:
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
<summary><strong>LIBRARY-OWNERSHIP-README-J3 — documentație dedicată și owner comun</strong></summary>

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

Controalele negative resping README-ul absent, documentele suplimentare, un director în locul README-ului și atribuirea codului ori feedback-ului unui consumer. Bibliotecile distribuite își păstrează coordonatele și hash-urile.

</details>


<details>
<summary><strong>Ghiduri ale bibliotecilor — index scurt și ghiduri per bibliotecă</strong></summary>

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

Exemplele sunt extrase din README-uri și verificate pe JAR-urile fizice. Schimbarea păstrează perechile publicate și oracolele existente.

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
<summary><strong>SPEECH-WEB-ADAPTER-J3 — contractul HTTP local</strong></summary>

```yaml
testChanges:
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
```

</details>

<details>
<summary><strong>SPEECH-WEB-WASM-J3 — inferență în browser și auditul recepției</strong></summary>

```yaml
testChanges:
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
```

</details>

<details>
<summary><strong>SPEECH-CAPTION-WEB-J3 — referințe independente și endpoint</strong></summary>

```yaml
testChanges:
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
