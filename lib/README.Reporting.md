# Reporting · Dovezi și rapoarte auditabile

Reporting publică datele, comparațiile și verdictul apelantului în Extent sau fallback. Core și Test Kit sunt independente de acest renderer.

<a id="scope-și-integrare"></a>

## Domeniu și integrare

| Responsabilitate | API și închidere |
| --- | --- |
| Rulare sau suită | AssertionAuditRun deține sesiunea și închide HTML-ul final. |
| Invocare | run.open(identity) împrumută sesiunea și închide scenariul invocării. Constructorul dedicat închide sesiunea proprie. |
| Porturi și fallback | `AtfReportPorts` · `HtmlReportSession` |
| HTTP și captură | `ReportExecutionEvidence` · `ReportResponse` · `UiExtentReportSession` |

<details>
<summary><strong>Exemplu — deschiderea rulării și publicarea unei invocări</strong></summary>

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

- Partajează setările și redactorul. Evaluarea folosește valorile complete. Previzualizarea implicită are 240 de caractere. AssertionAuditRun.extent(...) serializează publicarea concurentă.
- Apelantul păstrează rezultatul original, cauza și timpii. Fails trimite la ACTION sau OBSERVE terminal, iar Tests păstrează comparațiile și diagnosticele pliante.
- Folosește cadre PNG integrale. Imaginile duplicate într-un pas păstrează prima legendă. Apelantul deține captura, zoom-ul și ciclul browserului, inclusiv închiderea contextului înaintea browserului.
- După închidere, verifică inventarul și resursele încorporate cu `ReportArtifactInspector.inspect(path, profile)`. Verifică separat randarea în browser.
- `ReportResponse.duration()` conține durata HTTP. `detail(...)` păstrează textul apelantului drept context de diagnostic.

Consultă [contractul bibliotecii](../docs/governance/libraries/ATF_Platform_Libraries.md#reporting-evidence-contract) pentru limitele dovezilor. Verifică pachetul Reporting selectat în POM-ul local.

[Mentenanță și feedback](README.md#mentenanță-și-feedback)

<a id="shared-library-source"></a>

> Sursa bibliotecii · [Reporting · ATF J0](https://github.com/crististefanita/atf_j0/blob/HEAD/lib/README.Reporting.md).
> POM-ul, proveniența și testele consumatorului stabilesc pachetul local și acceptanța.

## Pachetul Reporting adoptat

[JAR-ul](atf-reporting-1.0.0-j34.jar) și [POM-ul](atf-reporting-1.0.0-j34.pom) se distribuie împreună. [Calificarea producătorului](https://github.com/crististefanita/atf_j0/blob/main_RO/release/reporting/1.0.0-j34/README.md) le leagă de sursă și de testele native.

Build-ul proiectului selectează această versiune. Vezi [verificarea consumatorului](../release/reporting-j34/README.md).
