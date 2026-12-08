# Console · Diagnostic de execuție

Console proiectează ciclul de viață, duratele și detaliile configurabile în stdout/stderr. Consultă-l la rulările Maven sau IntelliJ. Artefactul HTML vine din Reporting. [Reporting](README.Reporting.md)

## Exemplu minim

<details>
<summary><strong>Exemple — Java și YAML</strong></summary>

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

| Intenție | API sau setare |
| --- | --- |
| Mesaj informativ | `info(...)` |
| Ciclu de viață și durată tipizate | `publish(AtfConsoleEvent)` · `AtfConsoleSink` |
| Oprește consola | `enabled: false` · `ConsoleSettings.disabled()` |
| Calea HTML finală | `reportPathEnabled: true` · `REPORT_PUBLISHED` |
| Politică JUnit per clasă | Adaptor Console și dependență Test Kit explicită |

Publicarea căii cere activare explicită, consolă activă și artefact confirmat. detailsEnabled controlează detaliile de diagnostic. Testul deține comparațiile și verdictul.

Descoperirea din Core verifică atf.report.config, apoi ATF_REPORT_CONFIG, apoi atf.yaml/yml, inclusiv config/atf.yaml/yml. Console depinde de Core. Kit este opțional pentru integrarea cu JUnit.

[Mentenanță și feedback](README.md#mentenanță-și-feedback)

<a id="shared-library-source"></a>

> Sursa bibliotecii · [Console · ATF J0](https://github.com/crististefanita/atf_j0/blob/HEAD/lib/README.Console.md).
> POM-ul, proveniența și testele consumatorului stabilesc pachetul local și acceptanța.
