# Test Kit · JUnit classification and audit

Kit supplies test classification, assertions and renderer-neutral lifecycle. Browser, broker, ADB and Extent behavior belong to their adapters.

| Need | API and boundary |
| --- | --- |
| Test levels | `@AtfUnitTest` · `@AtfComponentTest` · `@AtfIntegrationTest` · `@AtfE2eTest` |
| Audited JUnit | RecordedAssertions evaluates once before the 240 character preview. AuditedAssertions preserves lazy diagnostics and original failure in adapter scope. |
| Complete values | AssertionValueDisplay can notify a Projection of role and redacted text before preview. The consumer owns retention. |
| Lifecycle | `ComponentAuditExtension` · `ComponentAuditAdapter` · `TestRunInitialization` · `FailureAwareCleanup` |
| Policies and resources | `Atf*Policy` · `readResourceUtf8` · `requiredPath` |

<a id="scope-și-integrare"></a>

## Example and integration

<details>
<summary><strong>Example — verify state with the assigned recorder</strong></summary>

```java
import atf.testkit.assertions.RecordedAssertions;

public static void verifyState(RecordedAssertions audit, String actual) {
    audit.equals("State", "ready", actual);
}
```

</details>

- Use atf.api:atf-test-kit at the project's atf.testkit.version. Use test scope for application tests and compile only for main support in a test module. Keep Kit out of the APK.
- Jupiter API and Jackson are transitive. The runner declares the Jupiter engine. Pair the level annotation with @Test and the consumer extension.
- Send checks through the Extent adapter, preserving expected, actual and original failure. Resource scopes are per invocation. Close them without replacing the initial cause.

Configuration checks config for shared or dedicated YAML. Paths default to YAML-relative. testKit.baseDirectory: project selects the parent of config as the allowed base. [Reporting integration](README.Reporting.md#scope-și-integrare)

[Maintenance and feedback](README.md#mentenanță-și-feedback)

<a id="shared-library-source"></a>

> Library source · [Test Kit · ATF J0](https://github.com/crististefanita/atf_j0/blob/HEAD/lib/README.TestKit.md).
> The consumer POM, provenance and tests establish the local package and acceptance.
