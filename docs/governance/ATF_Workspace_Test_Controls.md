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
