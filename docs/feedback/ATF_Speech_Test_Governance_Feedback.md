# Speech test change governance feedback

The native admission check accepts external receipts through the shared J0 evidence property. Closure requires the selected Maven test to pass with the original archive and to reject the same protected change when its owner control is absent. [Review procedure](../governance/ATF_Workspace_Test_Controls.md#test-change-review)

```yaml
testChanges:
  - id: J3-NATIVE-RECEIPT-REVIEW-EN
    status: ACTIVE
    base: e9391baa403e90f074cdf3671855e933df9661c2
    expires: 2027-03-19
    reason: Allow the native J3 admission test to validate receipts through the shared J0 evidence property.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=atf.speech.governance.layout.SpeechProtectedTestChangesTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/speech/governance/layout/SpeechProtectedTestChangesTest.java
```
