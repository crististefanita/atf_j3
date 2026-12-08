# Test Kit · Clasificare și audit JUnit

Kit oferă clasificare, aserțiuni și ciclu de viață independent de renderer. Comportamentul browserului, brokerului, ADB și Extent revine adaptoarelor.

| Necesitate | API și limită |
| --- | --- |
| Nivelurile testelor | `@AtfUnitTest` · `@AtfComponentTest` · `@AtfIntegrationTest` · `@AtfE2eTest` |
| Audit JUnit | RecordedAssertions evaluează o singură dată înaintea previzualizării de 240 de caractere. AuditedAssertions păstrează diagnosticul lazy și cauza originală în scope-ul adaptorului. |
| Valori integrale | AssertionValueDisplay poate notifica Projection cu rolul și textul redactat înaintea previzualizării. Consumatorul deține retenția. |
| Ciclu de viață | `ComponentAuditExtension` · `ComponentAuditAdapter` · `TestRunInitialization` · `FailureAwareCleanup` |
| Politici și resurse | `Atf*Policy` · `readResourceUtf8` · `requiredPath` |

<a id="scope-și-integrare"></a>

## Exemplu și integrare

<details>
<summary><strong>Exemplu — verificarea stării cu recorderul atribuit</strong></summary>

```java
import atf.testkit.assertions.RecordedAssertions;

public static void verifyState(RecordedAssertions audit, String actual) {
    audit.equals("State", "ready", actual);
}
```

</details>

- Folosește atf.api:atf-test-kit la versiunea atf.testkit.version a proiectului. Folosește scope test pentru testele aplicației și compile doar pentru suportul main într-un modul de test. Păstrează Kit în afara APK-ului.
- Jupiter API și Jackson sunt tranzitive. Runnerul declară motorul Jupiter. Folosește adnotarea de nivel împreună cu @Test și extensia consumatorului.
- Trimite probele prin adaptorul Extent, păstrând valorile așteptată, observată și cauza originală. Resursele au scope per invocare. Închide-le păstrând cauza inițială.

Configurarea verifică directorul config pentru YAML comun sau dedicat. Căile sunt implicit relative la YAML. testKit.baseDirectory: project selectează părintele lui config ca bază permisă. [Integrare Reporting](README.Reporting.md#scope-și-integrare)

[Mentenanță și feedback](README.md#mentenanță-și-feedback)

<a id="shared-library-source"></a>

> Sursa bibliotecii · [Test Kit · ATF J0](https://github.com/crististefanita/atf_j0/blob/HEAD/lib/README.TestKit.md).
> POM-ul, proveniența și testele consumatorului stabilesc pachetul local și acceptanța.
