<a id="speech-lab--review-local-cu-rag-și-langgraph"></a>
# Speech Lab — local review with RAG and LangGraph

The reviewer runs locally with Node.js 22 or later. It takes a question about
the J3 documentation or a list of changed files. Both inputs use the same
LangGraph graph defined in the [CLI](../../tools/speech/review/speech-review.mjs).

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    S(["START"]) --> R["retrieve"]
    R -->|citations available| V["verify"]
    R -->|zero citations| A["abstain"]
    V -->|SHA-256 and lines match| P["publish"]
    V -.->|exception| X["REVIEW_CITATION"]
    P --> E(["END"])
    A --> E
```

<details>
<summary><strong>Caption — response availability</strong></summary>

- `retrieve` uses lexical search for `--query` and returns up to three citations.
  For `--changed`, it applies the impact rules to the exact section headings.
- `verify` rereads the file and checks SHA-256, the inclusive line range and
  the cited excerpt. The dashed arrow shows the exception that stops execution.
- `publish` returns the exact excerpts. `abstain` returns an empty list and
  still identifies files that need manual review when applicable.

</details>

<details>
<summary><strong>References — graph, sources and selection</strong></summary>

- [Nodes and transitions](../../tools/speech/review/speech-review.mjs)
- [Admitted corpus and citation checks](../../tools/speech/review/speech-sources.mjs)
- [Check selection rules](../../tools/speech/review/speech-impact.mjs)
- [Routing and refusal tests](../../tools/speech/review/speech-review.test.mjs)

</details>

The declared corpus covers the main README, RAG documentation, usage,
interfaces, testing, architecture and the dialogue corpus. The reviewer
reads the declared local documents. Operational audio and transcripts
remain in the Speech workflow.

<a id="rulare-în-tmp"></a>
## Running in TMP

From the working copy created according to [the build process](../execution/ATF_Build_And_Execution_Safety.md):

```powershell
$checkout = (Get-Location).Path
$review = Join-Path $env:TEMP ("j3-review-" + [guid]::NewGuid().ToString("N"))
Copy-Item -LiteralPath (Join-Path $checkout 'tools/speech/review') -Destination $review -Recurse
Push-Location $review
npm ci --ignore-scripts
npm test
node speech-review.mjs --root $checkout --query 'microfon browser captură PCM'
Pop-Location
```

| Result | Meaning |
|---|---|
| `GROUNDED_EXCERPTS` | Sources and excerpts passed verification. |
| `INSUFFICIENT_SOURCE` | The stated body did not provide a relevant citation. |
| `REVIEW_CITATION` | A source changed or the citation differs from the original. |

Node tests cover retrieval, missing sources, document modification, and fragment falsification.
`SpeechReviewComponentTest` uses three CLI JSON receipts and independently recomputes the hash and line range.

Generate all three JUnit audit receipts from the same snapshot. Run the
commands from the TMP checkout root with the $review variable defined above.

```powershell
$cli = Join-Path $review 'speech-review.mjs'
$evidence = Join-Path (Get-Location).Path 'target/review-evidence'
New-Item -ItemType Directory -Force $evidence | Out-Null
node $cli --root . --query 'microfon browser captură PCM' |
    Set-Content -Encoding utf8NoBOM (Join-Path $evidence 'grounded.json')
node $cli --root . --query 'neutrino astrophysics quasar' |
    Set-Content -Encoding utf8NoBOM (Join-Path $evidence 'abstained.json')
node $cli --root . --changed atf-speech/src/main/resources/speech-web/microphone.mjs --changed android/app/src/main/AndroidManifest.xml --changed pom.xml |
    Set-Content -Encoding utf8NoBOM (Join-Path $evidence 'impact.json')
mvn -pl atf-test-speech -am '-Dtest=SpeechReviewComponentTest' `
    '-Dsurefire.failIfNoSpecifiedTests=false' `
    "-Datf.speech.review.root=$((Get-Location).Path)" `
    "-Datf.speech.review.evidence=$evidence" test
```

<a id="impactul-unei-schimbări"></a>
## The impact of a change

The impact routes use the same explicit section anchors in both editions. A citation records the localized heading, the source SHA-256 and the exact line.

The workflow follows the Chess pilot. It identifies the exact contract section and the check to run. Paths are relative to the J3 root.

```powershell
node $cli --root . --changed atf-speech/src/main/resources/speech-web/microphone.mjs --changed android/app/src/main/AndroidManifest.xml
```

| field | What the reviewer can check |
|---|---|
| covered | Files with a selection rule. |
| needsReview | Non-ruled files that require manual verification. |
| citations | Title, path, line and SHA-256 of the section, plus the selected sample. |

<a id="matrice-de-verificare"></a>
<a id="impact-rag-checks"></a>
## Check matrix

| Level | Control | Evidence |
|---|---|---|
| Component Node | Relevant question, refrain, range altered, source changed | Verdict and refusal code. |
| Component Node | Change Web and Android, path without rule, repeated or missing heading | Select with quote or block the answer. |
| Component JUnit | Independently recomputed lines and SHA-256, with impact selection | Assertions Extent under TEST BODY. |
| Trials on the platform | Microphone, STOP, TXT, APK and binary identity | Own reception, matched with used build. |

Selecting a sample indicates what to run. Its verdict comes from the actual evidence report. In Extent,
expand TEST BODY and Component assertions, check the last line, and keep JSON raw for text that exceeds
the 240-character preview.

[Index J3](../README.md) · [Speech testing](../execution/ATF_Speech_Testing.md)
