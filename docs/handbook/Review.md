# Local RAG review with LangGraph

The Speech review CLI answers a focused documentation query with exact excerpts or maps changed paths to documented checks. Both inputs use the same local LangGraph state graph.

<a id="langgraph"></a>

## Runtime graph and dispositions

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Start(["START"]) --> Retrieve["retrieve"]
    Retrieve -->|citations found| Verify["verify"]
    Retrieve -->|no citations| Abstain["abstain"]
    Verify -->|source verified| Publish["publish"]
    Verify -.->|throws on mismatch| Invalid["REVIEW_CITATION"]
    Publish --> End(["END"])
    Abstain --> End
```

<details>
<summary><strong>Legend — retrieval, verification and termination</strong></summary>

- Both input modes populate citations through retrieve. No citations route directly to abstain.
- Verify reads the original bytes again and checks SHA-256, the inclusive line range and the excerpt.
- The dashed arrow shows an exception leaving the graph. The error stops publication.
- Publish returns groundable excerpts. Abstain returns an empty answer and retains impact fields if present.

</details>

<details>
<summary><strong>References — implementation and contracts</strong></summary>

- [StateGraph nodes and transitions](https://github.com/crististefanita/atf_j3/blob/68b3ca93b5e9584c6e54e4d05c172416282e55af/tools/speech/review/speech-review.mjs)
- [Declared sources and citation guards](https://github.com/crististefanita/atf_j3/blob/68b3ca93b5e9584c6e54e4d05c172416282e55af/tools/speech/review/speech-sources.mjs)
- [Impact routes](https://github.com/crististefanita/atf_j3/blob/68b3ca93b5e9584c6e54e4d05c172416282e55af/tools/speech/review/speech-impact.mjs)

</details>

| Outcome | Review meaning |
| --- | --- |
| `GROUNDED_EXCERPTS` | The CLI verified the cited bytes, lines and excerpts. Read the source and verify the proposed test independently. |
| `INSUFFICIENT_SOURCE` | No route produced a citation. In changed-path mode, inspect `needsReview` for manual review. |
| `REVIEW_CITATION` | Source changed or a citation failed line or excerpt checks. Retrieval needs to run again. |
| `REVIEW_ROUTE` | A mapped heading is either missing or duplicated. Reconcile the route with its document. |

<a id="inputs"></a>

## Query and impact modes

| Input | Selection | Output |
| --- | --- | --- |
| `--query` | Lexical retrieval over a declared Markdown corpus. Ranked windows contain up to 16 lines. | Up to three citations with path, inclusive lines, SHA-256 and exact text. |
| `--changed` | Rule matching over repository-relative paths. Each selected rule must resolve to one exact heading. | Covered paths, manual-review paths and citations with the selected checks. |

The graph compiles and invokes one in-process review. Retrieval uses the declared local sources. The CLI disables LangSmith tracing. Audio and transcripts belong to Speech processing and stay outside this corpus.

<a id="run"></a>

## Run and review a receipt

Use Node.js 22 or later. Run from a staged checkout containing the review CLI. Copy the CLI into a fresh TMP directory before installing its locked dependencies.

<details>
<summary><strong>Commands — test the graph and select review evidence</strong></summary>

```powershell
$checkout = (Get-Location).Path
$review = Join-Path $env:TEMP ('j3-review-' + [guid]::NewGuid().ToString('N'))
Copy-Item -LiteralPath (Join-Path $checkout 'tools/speech/review') -Destination $review -Recurse
Push-Location $review
try {
    npm ci --ignore-scripts
    npm test
    node speech-review.mjs --root $checkout --query 'Sherpa WASM PCM'
    node speech-review.mjs --root $checkout --changed atf-speech/src/main/resources/speech-web/microphone.mjs --changed pom.xml
} finally {
    Pop-Location
}
```

</details>

- In a grounded result, confirm the relative path, inclusive line range, SHA-256 and excerpt against the same checkout.
- Inspect paths without a rule manually. A selected check states what to run. The native result establishes whether it passed.
- Use the Node component checks for grounded retrieval, abstention, tampered excerpts and altered sources. The JUnit component independently recalculates citation identity from JSON receipts.

[Review component tests](https://github.com/crististefanita/atf_j3/blob/68b3ca93b5e9584c6e54e4d05c172416282e55af/tools/speech/review/speech-review.test.mjs) · [Reference guide and JUnit receipt setup](https://github.com/crististefanita/atf_j3/blob/68b3ca93b5e9584c6e54e4d05c172416282e55af/docs/ATF_Speech_Rag_Review.md) · [Verification boundaries](Testing.md)

[Handbook](../README.md) · [Project overview](../../README.md)
