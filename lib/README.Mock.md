# Mock · Transport HTTP determinist

Mock implementează portul ApiTransport din Core cu un catalog local. Proba de acceptanță compară răspunsul cu o așteptare independentă.

## Catalog, fallback și potrivire

<details>
<summary><strong>Exemple — catalog și transport local</strong></summary>

```yaml
mock:
  routes:
    - {method: GET, path: /health, status: 200, body: '{"status":"ready"}'}
  fallback: {status: 500, body: '{}'}
```

```java
import atf.core.http.request.ApiRequest;
import atf.mock.AtfMockTransport;
import java.nio.file.Path;

var mock = AtfMockTransport.fromConfiguration(Path.of("mock.yaml"));
var response = mock.send(ApiRequest.of("GET", "/health"),
        "https://offline.test/health", "none").join();
```

</details>

Ruta health întoarce 200, iar o rută fără potrivire întoarce fallback-ul 500.

| Necesitate | Contract |
| --- | --- |
| Catalog explicit | `AtfMockTransport.fromConfiguration(Path)` |
| Configurarea proiectului | `atf.mock.config` > `ATF_MOCK_CONFIG` > `atf-mock.yaml/yml` |
| Condiții pentru cerere | Metodă, cale, profil auth, query, headere obligatorii și corp așteptat în MockRoute. |
| Corp și query | Mod implicit json, probă wrong-content-type, potrivire numerică exactă și valori repetate cu multiplicitate. |

- În lipsa configurării proiectului, defaults() furnizează un fixture. Aplicația deține catalogul.
- Durata rutei este metadată. Integrarea cu serviciul, brokerul sau dispozitivul real cere acceptanță proprie.

[Mentenanță și feedback](README.md#mentenanță-și-feedback)

<a id="shared-library-source"></a>

> Sursa bibliotecii · [Mock · ATF J0](https://github.com/crististefanita/atf_j0/blob/HEAD/lib/README.Mock.md).
> POM-ul, proveniența și testele consumatorului stabilesc pachetul local și acceptanța.
