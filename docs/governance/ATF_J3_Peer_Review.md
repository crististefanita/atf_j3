# J3 comparison and constructive feedback

The scores use a scale from 1 to 100. A score of 80 indicates an executable control with some manual verification. A score of 90 requires repeatable evidence bound to its source. A score of 95 also requires checks that reject missing or inconsistent evidence. The review concerns engineering and qualification practices across the five products.

<a id="comparison-scores"></a>
## Scores by axis

| Axis | J3 before → now | J1 | J8 | J4 | ATF AI |
|---|---:|---:|---:|---:|---:|
| Component ownership and shared-library contracts | 91 → 91 | 96 | 94 | 93 | 95 |
| Test selection and native verdicts | 86 → 92 | 95 | 95 | 94 | 96 |
| Protected changes and original receipts | 77 → 89 | 96 | 95 | 95 | 91 |
| English and Romanian documentation | 89 → 93 | 96 | 89 | 96 | 94 |
| Traceability of execution and publication | 83 → 90 | 94 | 95 | 98 | 96 |

J3 already keeps PCM, independent references and the WER verdict with their owners. Its strongest improvement is executable verification of the evidence supporting a claim. Acceptance for live speech and the Android release has its own scope. [Testing boundaries](../handbook/Testing.md) · [Acoustic quality](../handbook/Quality.md)

The added corpus checks caught checkout line-ending conversion in the Cosmos Laundromat, Elephants Dream and Sprite Fright subtitles on Windows. The Git attributes now preserve the pinned subtitle bytes. Existing checks verify the original hashes and sizes. [Corpus reference](../audio/ATF_Speech_Caption_Corpus.md)

<a id="peer-feedback"></a>
## Findings and closure criteria

| Reference | Practice applied in J3 | Check for closure |
|---|---|---|
| J1 | Review protected paths against an explicit Git ancestor and archive the result. | The protected review rejects a missing owner control and records the reviewed base, commit and verdict. |
| J8 | Restore the original native receipts for verified controls. | The J0 gate checks the archived receipt against the control, source and report digests. |
| J4 | Bind the compared editions and qualification claims to exact source identities. | The edition check records both commits and rejects drift in the executable test selections. |
| ATF AI | Require valid results for the selected suites. | J0 reads the Surefire reports and rejects an empty or skipped suite, a different suite or a result from another commit. |

- **J3 governance** owns the policy and the reviewed paths. The documentation job now runs the existing workspace, corpus, source assertion and library integrity checks with the edition and route checks. It retains the original results. [Documentation workflow](../../.github/workflows/documentation.yml)
- **J3 test owners** supply the original archive when reviewing a verified control. The workflow retains its review verdict. A check of an active control supports admission of the change. [Review instructions](ATF_Workspace_Test_Controls.md#test-change-review)
- **J3 platform and corpus owners** own the remaining acceptance work. Release qualification requires the selected binary, its source identity and a native receipt. Acoustic acceptance requires the independent reference, complete audio and measured outcomes. [Android contract](../architecture/ATF_Speech_Interfaces.md#impact-android-install) · [Acoustic evidence](../handbook/Quality.md)

## Compared sources

| Project | Source inspected | Reference in that project |
|---|---|---|
| J3 | `c8e95a2` and `32d857a` | Documentation workflow, native test matrix and workspace test controls |
| J1 | `816d18d` | `.github/workflows/j1-documentation-editions.yml` and `.github/workflows/j1-test-change-review.yml` |
| J8 | `4dd9040` | `.github/workflows/test-change-review.yml` and `.github/workflows/code-quality.yml` |
| J4 | `ae39519` | `artifacts/README.md` and `.github/workflows/whist-documentation-editions.yml` |
| ATF AI | `c0400957` | `tools/testing/evidence.mjs` and `tools/testing/cohorts.mjs` |
