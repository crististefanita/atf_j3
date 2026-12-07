# Maintenance, provenance and editions

Make changes at the owner, verify them in an isolated stage and promote only the declared paths. Keep the two handbook editions aligned with the same project contracts.

<a id="provenance"></a>

## Trace a dependency to its producer

| Record | Use it to verify |
| --- | --- |
| [Reactor POM](../../pom.xml) | Source modules, selected package versions and the binary bootstrap. |
| [Bootstrap provenance](../../bootstrap-provenance.json) | Origin and identity of the common sources used to initialize the workspace. |
| [Library provenance](../../library-provenance.json) | Published JAR/POM identity, producer evidence and consumer-specific acceptance where recorded. |
| [Binary catalog](../../lib/README.md) | Local binary pairs and routes to their J0 owners. |

J0 owns changes to shared libraries and generic Reporting regressions. J3 owns Speech integration and its independent acceptance of an identified binary. Record historical outcomes with their original coordinate and evidence scope. [Platform libraries](../ATF_Platform_Libraries.md) · [Core consumer contract](../ATF_Core_Consumer.md)

<a id="staging"></a>

## Stage, verify and promote

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Live["Live checkout"] -->|capture paths and hashes| Manifest["Baseline manifest"]
    Manifest -->|isolate| Stage["Owned TMP stage"]
    Stage -->|checks and review| Proof["Reviewed evidence"]
    Proof -->|approved paths| Guard["AtfPromotionGuard"]
    Guard -->|baseline matches| Promoted["Promote and recheck"]
    Guard -.->|live drift| Reconcile["Reconcile"]
```

<details>
<summary><strong>Legend — manifest, isolation and live state</strong></summary>

- The manifest defines the selected paths and their live identity before editing. The guard checks live again before promotion.
- TMP owns build, caches and generated evidence. Use an owned staging directory and an isolated Maven cache for parallel runs.
- Promotion is atomic per file. After a conflict or partial failure, inspect live state before retrying.

</details>

<details>
<summary><strong>References — implementation and contracts</strong></summary>

- [Build and execution contract](../ATF_Build_And_Execution_Safety.md)
- [Workspace synchronization](../ATF_Workspace_Synchronization.md)
- [Core synchronization contract](../../lib/README.Core.md)

</details>

- Keep runtime models, native executables, operational audio, captures and generated artifacts outside live source. Small pinned test fixtures use the declared test resource tree.
- Select checks for the affected behavior and record their evidence. Escalate a shared renderer defect to J0 with a reproducible receipt.
- Preserve concurrent modifications and recheck promoted file hashes and links. Keep outstanding acceptance questions with the relevant feedback owner.

<a id="editions"></a>

## Maintain English and Romanian editions

The English handbook is on `main` and the Romanian edition is on `main_RO`. The edition includes the repository README, the documentation index and every chapter in `docs/handbook`. These paths match across the two branches.

| When changing | Check in both editions |
| --- | --- |
| Contracts and examples | Translate the same condition, exception and limit. Keep executable commands, flags, identifiers, units and numbers equivalent. |
| Navigation and tables | Keep stable anchor IDs, link destinations, headings and table shape aligned. Translate the labels and descriptions. |
| Diagram and legend | Keep the node IDs, directions and edge types. Translate visible labels and retain a local legend and source references. |
| Evidence claim | Read the source in both editions and preserve the exact verification boundary. |

Specialist references and the implementation journal are source records. Read their original language when tracing a historical decision or a specific receipt. [Journal](../ATF_Speech_Implementation_Journal.md) · [Active feedback](../feedback/README.md)

[Handbook](../README.md) · [Project overview](../../README.md)
