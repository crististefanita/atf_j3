# Core · Shared contracts and mechanisms

Core supplies reusable runtime primitives. Consumer code owns the application rules and acceptance.

| Need | Starting API |
| --- | --- |
| HTTP | `ApiRequest` · `ApiResponse` · `ApiTransport` · `ApiExecutor` |
| Configuration snapshot | `AtfConfiguration` · `ApiSettingsSnapshot` · `AtfRuntimeSnapshot` |
| Strict JSON and redaction | `JsonDocuments` · `SensitiveDataRedactor` |
| Reverse-order cleanup | `CleanupRegistry` |
| Selective promotion with live baseline | `AtfPromotionManifest` · `AtfPromotionGuard` |

## Example and runtime limits

<details>
<summary><strong>Example — prepare HTTP and JSON data</strong></summary>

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

- The URL resolves to https://example.test/api/orders/42. Strict JSON rejects duplicate keys and trailing content and preserves decimals without double conversion.
- Inject the real or mock transport at composition. HttpClientTransport and UrlConnectionTransport propagate cancellation. The fallback includes the response body in the deadline.
- Verify rollback and replay authorization separately. Keep the full original value for comparison and apply redaction when publishing diagnostics.
- Reuse the run snapshot. Discovery checks the nearest directory and config subdirectory before ascending. Explicit overrides and root files retain their precedence.

[Maintenance and feedback](README.md#mentenanță-și-feedback)

<a id="shared-library-source"></a>

> Library source · [Core · ATF J0](https://github.com/crististefanita/atf_j0/blob/HEAD/lib/README.Core.md).
> The consumer POM, provenance and tests establish the local package and acceptance.
