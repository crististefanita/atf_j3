# Mock · Deterministic HTTP transport

Mock implements Core's ApiTransport port with a local catalog. The acceptance check compares the response against an independent expectation.

## Catalog, fallback and matching

<details>
<summary><strong>Examples — local catalog and transport</strong></summary>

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

The health match yields 200 and an unmatched route yields fallback 500.

| Need | Contract |
| --- | --- |
| Explicit catalog | `AtfMockTransport.fromConfiguration(Path)` |
| Project configuration | `atf.mock.config` > `ATF_MOCK_CONFIG` > `atf-mock.yaml/yml` |
| Request conditions | Method, path, auth profile, query, required headers and expected body in MockRoute. |
| Body and query | Default json, wrong-content-type probe, exact numeric matching and repeated values with multiplicity. |

- Without project configuration, defaults() supplies a fixture. The application owns its catalog.
- Route duration is metadata. Integration with a real service, broker or device requires its own acceptance.

[Maintenance and feedback](README.md#mentenanță-și-feedback)

<a id="shared-library-source"></a>

> Library source · [Mock · ATF J0](https://github.com/crististefanita/atf_j0/blob/HEAD/lib/README.Mock.md).
> The consumer POM, provenance and tests establish the local package and acceptance.
