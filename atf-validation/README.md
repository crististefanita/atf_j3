# API validation in J3

J0 owns the shared implementation. J3 consumes selected sources and tests. The bootstrap provenance captures the initial snapshot and subsequent synchronization preserves that history.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Data["Response body"] -->|parse once| Context["Evaluation context"]
    Context -->|applies| Rule["Validation rule"]
    Rule --> Result["Strict / warning"]
```

<details>
<summary><strong>Legend — responsibilities and limits</strong></summary>

- A context owns one response evaluation and delegates strict parsing to Core.
- Quality scoring for Speech is a separate contract owned by atf-speech.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Presence and containers](src/test/java/atf/validation/JsonPresenceContractTest.java)
- [Schema probes](src/test/java/atf/validation/JsonSchemaContractTest.java)

</details>

<a id="contract-json-și-subset-de-schemă"></a>

## JSON and supported schema subset

| Boundary | Executable contract |
| --- | --- |
| Presence | Invalid document, invalid path, missing and present are distinct. Explicit null is present. |
| Paths | $.item[0].id, item.id and valid JSON Pointer escapes. Refuse wildcard, filter and recursive descent. |
| Scalar equality | jsonPathEquals and everyArrayItemEquals require scalar values. |
| Schema preflight | Check all branches independently of the instance. Accept object or boolean schemas. |
| Types and objects | `type` · `enum` · `required` · `properties` · `additionalProperties` |
| Arrays and strings | `items` · `minItems` · `maxItems` · `minLength` · `maxLength` · `pattern` |
| Numbers and metadata | Inclusive BigDecimal bounds, exact numeric comparisons and integral numeric values for integer. Only draft 2020-12 URI and supported annotations. |
| Refusal | Reject invalid forms and unsupported keywords such as const, $ref and format. Strings use Unicode code points and Java regex. |

Strict produces FAIL. Warning retains negative rows and WARNING. Full values decide the result before the 240 character projection. Core JsonDocuments rejects duplicate keys, malformed JSON and trailing content.

## Semantic Content-Type

- contentTypeJson() delegates to Core MediaTypes.isJson. Concrete application/json and +json are accepted, including text/json and text/vnd.atf+json. Type and subtype are case-insensitive.
- Reject a missing value, jsonp, wildcard, lists and text/plain whose parameter merely mentions application/json. Literal contentTypeContains remains available independently.
- userItem, userCollection, postItem, postCollection and relationshipCollection exercise the semantic rule. Content-Type classification and JSON payload checks are separate.

[Media type contract](src/test/java/atf/validation/media/JsonMediaTypeContractTest.java) · [Source synchronization](../docs/execution/ATF_Workspace_Synchronization.md)
