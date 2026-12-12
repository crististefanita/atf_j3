<a id="atf-j3--build-și-execuție-sigură"></a>
# ATF J3 — Secure build and execution

<a id="pe-scurt"></a>
## In short

Use a dedicated TMP directory. The manifest pins the approved files and
their identity in the live checkout. The guard verifies the source again
before promotion.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Live["Live sources"] -->|pin hashes| Manifest["Manifest"]
    Manifest -->|isolate| TMP["TMP stage"]
    TMP -->|run| Proof["Checks and review"]
    Proof -->|verdict| Gate{"Sufficient evidence?"}
    Gate -->|yes| Guard["Core guard"]
    Guard -->|check for drift| Promotion["Promotion"]
    Gate -->|no| Feedback["Active feedback"]
```

<details>
<summary><strong>Legend — decisions and promotion</strong></summary>

- Record the live paths and hashes in the manifest before editing. Drift blocks promotion.
- Review compares the change with the source, contract and execution evidence. Record any open criterion in feedback with an owner and a check for closure.
- Replacement is atomic per file. After a promotion error, verify the live checkout's actual state.

</details>

<details>
<summary><strong>References — verification and synchronization</strong></summary>

- [Synchronization protocol](ATF_Workspace_Synchronization.md)
- [Core binary contract](../governance/libraries/ATF_Core_Consumer.md)
- [Documentation governance](../../atf-tests/README.md)

</details>

When reviewing documentation, check its meaning against the source. Then
use governance checks for anchors, tables and disclosure sections. Review
diagrams at narrow widths as well. This diagram describes manual review in
J3. Its decision model follows the LangGraph pilot in J8.

<a id="execuție"></a>
## Execution

- Copy only declared sources and deliverables; excludes `target`, `artifacts`, `.git`, IDE and caches.
- Do not reuse stage another process or run two Maven builds in the same stage.
- For parallel runs of binary consumers, use separate Maven TMP cache.
- Bootstrap Maven install existing Core/Reporting pairs; do not rebuild libraries from neighboring source.
- Do not install Python, drivers, services or models via lifecycle Maven.
- Capturing the Windows microphone or output requires explicit launch; default tests do not touch devices.
- The model, audio, and operational transcripts remain in directories configured outside of checkout.
- The source exception is the small corpus, explicitly required for testing, in `atf-test-speech/src/test/resources/audio`; hash and provenance are governed.

<a id="raport-și-livrare"></a>
## Report and delivery

A report is named fresh and is closed before the console is notified. For renderer or adapter changes,
inspect the new artifact in TAB, with expand/collapse, keyboard, scroll, verdicts and final line.

Only files approved by `AtfPromotionGuard` are promoted. Reread links, POM, provenance and hash; reports
and logs are not copied live.

Common rules and maintenance sources are in [synchronization protocol](ATF_Workspace_Synchronization.md).
