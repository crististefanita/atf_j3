<a id="atf-j3--build-și-execuție-sigură"></a>
# ATF J3 — Secure build and execution

<a id="pe-scurt"></a>
## In short

Build and agent tests run in a single TMP directory. Live contains sources, documentation and approved
Core/Reporting JAR/POM pairs; output intermediates remain in staging.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Live["Live"] -->|capture| Baseline["Manifest"]
    Baseline -->|isolate| Stage["TMP"]
    Stage -->|check| Proof["BuiBuild + samples
    Proof -->|reconcile| Guard["Guard Core"]
    Guard -->|promote| Approved["FișApproved files
```

<details>
<summary><strong>Caption — scope and promotion</strong></summary>

- The manifest fixes the approved paths and hash live before writing.
- Drift blocks promotion; no mirror, reset or default wipe is used.
- Atomicity is per file, not per batch or between workspace-uri.
- The actual live status is checked after any promotion error.

</details>

<a id="execuție"></a>
## Execution

- Copy only declared sources and deliverables; excludes `target`, `artifacts`, `.git`, IDE and cache-uri.
- Do not reuse stage another process or run two build-uri Maven in the same stage.
- For parallel runs of binary consumers, use separate Maven TMP cache.
- Bootstrap Maven install existing Core/Reporting pairs; do not rebuild libraries from neighboring source.
- Do not install Python, drivers, services or models via lifecycle Maven.
- Capturing the Windows microphone or output requires explicit launch; default tests do not touch device-uri.
- The model, audio, and operational transcripts remain in directories configured outside of checkout.
- The source exception is the small corpus, explicitly required for testing, in `atf-test-speech/src/test/resources/audio`; hash and provenance are governed.

<a id="raport-și-livrare"></a>
## Report and delivery

A report is named fresh and is closed before the console is notified. For renderer or adapter changes,
inspect the new artifact in TAB, with expand/collapse, keyboard, scroll, verdicts and final line.

Only files approved by `AtfPromotionGuard` are promoted. Reread links, POM, provenance and hash; reports
and logs are not copied live.

Common rules and maintenance sources are in [synchronization protocol](ATF_Workspace_Synchronization.md).
