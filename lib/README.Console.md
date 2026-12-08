# Console · Execution diagnostics

Console projects lifecycle, durations and configurable details to stdout/stderr. Read it during Maven or IntelliJ runs. The HTML artifact comes from Reporting. [Reporting](README.Reporting.md)

## Minimal example

<details>
<summary><strong>Examples — Java and YAML</strong></summary>

```java
import atf.console.AtfConsoleReporter;
import atf.console.ConsoleSettings;

var console = AtfConsoleReporter.configuredStdout(
        new ConsoleSettings(true, false));
console.info("Catalogul de scenarii a fost încărcat");
```

```yaml
reporting:
  console:
    enabled: true
    detailsEnabled: false
```

</details>

| Intent | API or setting |
| --- | --- |
| Informational message | `info(...)` |
| Typed lifecycle and duration | `publish(AtfConsoleEvent)` · `AtfConsoleSink` |
| Disable console | `enabled: false` · `ConsoleSettings.disabled()` |
| Final HTML path | `reportPathEnabled: true` · `REPORT_PUBLISHED` |
| Per-class JUnit policy | Console adapter and explicit Test Kit dependency |

Path publication requires opt-in, an enabled console and a confirmed artifact. detailsEnabled controls diagnostic details. The test owns its comparisons and verdict.

Core discovery checks atf.report.config, then ATF_REPORT_CONFIG, then atf.yaml/yml, including config/atf.yaml/yml. Console depends on Core. Kit is optional for JUnit integration.

[Maintenance and feedback](README.md#mentenanță-și-feedback)

<a id="shared-library-source"></a>

> Library source · [Console · ATF J0](https://github.com/crististefanita/atf_j0/blob/HEAD/lib/README.Console.md).
> The consumer POM, provenance and tests establish the local package and acceptance.
