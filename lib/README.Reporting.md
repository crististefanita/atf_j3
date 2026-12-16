# Reporting · Auditable evidence and reports

Reporting publishes the caller's data, comparisons and verdict to Extent or fallback. Core and Test Kit are independent of this renderer.

<a id="scope-și-integrare"></a>

## Scope and integration

| Responsibility | API and close behavior |
| --- | --- |
| Run or suite | AssertionAuditRun owns the session and closes the final HTML. |
| Invocation | run.open(identity) borrows the session and closes the invocation scenario. The dedicated constructor closes its own session. |
| Ports and fallback | `AtfReportPorts` · `HtmlReportSession` |
| HTTP and capture | `ReportExecutionEvidence` · `ReportResponse` · `UiExtentReportSession` |

<details>
<summary><strong>Example — open a run and publish one invocation</strong></summary>

```java
import atf.reporting.audit.AssertionAuditRun;
import atf.reporting.audit.AssertionAuditReport;
import atf.reporting.configuration.ReportingSettings;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.extent.session.ExtentReportSession;
import atf.reporting.security.SensitiveDataRedactor;
import java.nio.file.Path;
import java.util.List;

public static AssertionAuditRun open(Path output) {
    var settings = ReportingSettings.defaults();
    var redactor = new SensitiveDataRedactor();
    return new AssertionAuditRun(new ExtentReportSession(output, settings, redactor), redactor, settings);
}

public static void publish(AssertionAuditRun run, String actual) {
    boolean passed = "ready".equals(actual);
    var status = passed ? AtfReportStatus.PASS : AtfReportStatus.FAIL;
    var identity = new AssertionAuditReport.Identity("HealthContract", "example", "state is ready", "state", List.of("component"));
    try (var report = run.open(identity)) {
        report.phase("TEST BODY", List.of(new AtfAssertion("State", "ready", String.valueOf(actual), passed)), status, "");
        report.complete(status);
    }
    if (!passed) throw new AssertionError("State differs; inspect the report");
}
```

</details>

- Share settings and redactor. Evaluations use complete values. The default preview is 240 characters. AssertionAuditRun.extent(...) serializes concurrent publication.
- The caller retains original outcome, cause and timing. Fails links to the terminal ACTION or OBSERVE, while Tests retains expandable comparisons and diagnostics.
- Use full PNG frames. Duplicate images in a step retain the first caption. The caller owns capture, zoom and browser lifecycle, including context cleanup before browser close.
- After close, inspect inventory and embedded resources with `ReportArtifactInspector.inspect(path, profile)`. Verify browser rendering separately.
- `ReportResponse.duration()` carries HTTP duration. `detail(...)` preserves caller text as diagnostic context.

Use the [platform library contract](../docs/governance/libraries/ATF_Platform_Libraries.md#reporting-evidence-contract) for evidence boundaries. Verify the selected Reporting package in the local POM.

[Maintenance and feedback](README.md#mentenanță-și-feedback)

<a id="shared-library-source"></a>

> Library source · [Reporting · ATF J0](https://github.com/crististefanita/atf_j0/blob/HEAD/lib/README.Reporting.md).
> The consumer POM, provenance and tests establish the local package and acceptance.

## Reporting package adopted here

[JAR](atf-reporting-1.0.0-j35.jar) and [POM](atf-reporting-1.0.0-j35.pom) ship together. The [producer qualification](https://github.com/crististefanita/atf_j0/blob/main/release/reporting/1.0.0-j35/README.md) binds the pair to source and native tests.

The [consumer provenance](../library-provenance.json) links the physical pair and the native Speech qualification.
