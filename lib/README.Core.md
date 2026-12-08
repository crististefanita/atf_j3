# Core · Contracte și mecanisme comune

Core furnizează mecanisme reutilizabile de execuție. Codul consumatorului deține regulile aplicației și acceptanța.

| Necesitate | API de pornire |
| --- | --- |
| HTTP | `ApiRequest` · `ApiResponse` · `ApiTransport` · `ApiExecutor` |
| Snapshot de configurare | `AtfConfiguration` · `ApiSettingsSnapshot` · `AtfRuntimeSnapshot` |
| JSON strict și redactare | `JsonDocuments` · `SensitiveDataRedactor` |
| Eliberare în ordine inversă | `CleanupRegistry` |
| Promovare selectivă cu referință live | `AtfPromotionManifest` · `AtfPromotionGuard` |

## Exemplu și limite la execuție

<details>
<summary><strong>Exemplu — pregătirea datelor HTTP și JSON</strong></summary>

```java
import atf.core.http.request.ApiRequest;
import atf.core.http.request.ApiUrlBuilder;
import atf.core.json.JsonDocuments;
import java.net.URI;

var request = ApiRequest.of("GET", "/orders/42");
var url = new ApiUrlBuilder(URI.create("https://example.test/api"))
        .build(request);
var body = JsonDocuments.read("{\"total\":19.90}");
var total = body.path("total").decimalValue();
```

</details>

- URL-ul rezultat este https://example.test/api/orders/42. JSON-ul strict refuză cheile duplicate și conținutul ulterior și păstrează zecimalele fără conversie la double.
- Injectează transportul real sau mock la compoziție. HttpClientTransport și UrlConnectionTransport propagă anularea. În fallback, termenul include corpul răspunsului.
- Verifică separat rollback-ul și autorizarea reluării. Păstrează valoarea originală completă pentru comparație și aplică redactarea la publicarea diagnosticului.
- Refolosește snapshot-ul rulării. Descoperirea verifică directorul cel mai apropiat și subdirectorul config înainte să urce. Suprascrierile explicite și fișierele din rădăcină își păstrează prioritatea.

[Mentenanță și feedback](README.md#mentenanță-și-feedback)

<a id="shared-library-source"></a>

> Sursa bibliotecii · [Core · ATF J0](https://github.com/crististefanita/atf_j0/blob/HEAD/lib/README.Core.md).
> POM-ul, proveniența și testele consumatorului stabilesc pachetul local și acceptanța.
