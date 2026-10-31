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
