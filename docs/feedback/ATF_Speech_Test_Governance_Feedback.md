# Feedback pentru guvernanța modificărilor testelor Speech

Verificarea nativă de admitere primește recepții externe prin proprietatea comună J0. Închiderea cere ca testul Maven selectat să treacă folosind arhiva originală și să respingă aceeași schimbare protejată când controlul responsabilului lipsește. [Procedura de revizie](../governance/ATF_Workspace_Test_Controls.md#test-change-review)

```yaml
testChanges:
  - id: J3-NATIVE-RECEIPT-REVIEW-RO
    status: ACTIVE
    base: 38b56389ebdbfa67d94580bf4e170ba86c24c406
    expires: 2027-03-19
    reason: Permite testului nativ J3 de admitere să valideze recepții prin proprietatea comună J0.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=atf.speech.governance.layout.SpeechProtectedTestChangesTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/speech/governance/layout/SpeechProtectedTestChangesTest.java
```
