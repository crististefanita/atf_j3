<a id="strategia-de-testare-speech-lab"></a>
# Speech Lab testing strategy

Speech Lab transcribes English audio. Choose the check that can support the claim and record the verdict at the level that produced the observation. The [testing guide](ATF_Speech_Testing.md) lists the modules and test selections.

<a id="alege-nivelul-de-verificare"></a>
## Choose the test level

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Claim{"Are controlled inputs sufficient?"}
    Claim -->|yes| Local["Unit / component"]
    Claim -->|real boundary| Boundary["Local integration"]
    Claim -->|engine or platform| Runtime{"What is being verified?"}
    Runtime -->|accuracy| Replay["Replay with WER"]
    Runtime -->|delivered workflow| Device["Platform sanity check"]
```

<details>
<summary><strong>Legend — scope of the evidence</strong></summary>

- The local HTTP server with an injected engine exercises a real boundary. The HTTP stack runs with a controlled recognizer response.
- A replay starts from an identified PCM input. A platform check records the site or APK identity and the audio source used.
- WER requires the full transcript and an independent reference for the same window. For an incomplete final result, record the diagnostic and the reason a score is unavailable.

</details>

| Level | Question it can answer | Evidence |
|---|---|---|
| Unit | Does the PCM rule, configuration, punctuation or WER formula meet its contract? | Repeatable case with fixed input and an explicit expectation. |
| Component | Does the adapter or controller handle the expected behavior, rejection and interruption? | Controlled fixture, Test Kit assertions for JUnit and TAP verdicts for Node. |
| Integration | Do the real resources interact over HTTP, a process boundary or the runner? | Boundary contract, terminal state and resource release. An injected engine limits the evidence to that boundary. |
| E2E with an engine | Does the file or media follow the real path and produce a transcript that can be scored? | Audio identity, engine profile, full text, reference, S/D/I and WER. |
| Platform sanity check | Does the served or installed build support capture, live text, STOP and TXT export? | Receipt for that build, recording the device or controlled input and the result of each step. |
| Governance | Do ownership, sources of truth and documentation structure agree? | Native results for inventory, provenance and Markdown rules. Verify Mermaid rendering separately. |

<a id="potrivește-schimbarea-cu-proba"></a>
## Match the change to the check

| Change | First check | When to move up a level |
|---|---|---|
| Web session, Stop/Clear or incremental text | Node component with injected PARTIAL and terminal events | Headless smoke check for DOM, keyboard and TXT. Use real capture when audio or permissions change. |
| Media, resampling, queues or PCM interruptions | Controlled inputs and a negative control at the affected boundary | Paced replay for latency or loss. Physical check for the driver, QPC or device. |
| Model, profile or formatting that can affect accuracy | Development windows with comparable transcripts and references | E2E with the engine and a preregistered threshold. Keep the [holdout](../audio/ATF_Speech_Holdout.md) separate from tuning. |
| Audit or Extent projection | Component case with PASS and an independently verifiable failure cause | Inspect the original HTML. Send generic renderer defects to J0. |
| RAG review or documentation | Sources and [citation contract](../assessment/ATF_Speech_Rag_Review.md#matrice-de-verificare) | Review diagrams, selections and anchors. Run the checks affected by changes to executable behavior. |

<a id="admite-și-păstrează-dovezile"></a>
## Admit and retain evidence

1. Link the selection, build and fixture to the same snapshot. For real audio, retain the profile, hash and reference window.
2. Reconcile executed case totals, `FAIL`, `ERROR`, `SKIP` and the exit code. Record an empty selection, a skip and an interrupted execution distinctly.
3. For JUnit component and E2E tests, open `TEST BODY` and expand the assertions. Check expected and actual values, the final row and the original cause. The preview has a 240-character limit. The evaluator reads the full text.
4. Retain the native result, Extent HTML and any raw receipt available from the same run. Record the verdict and scope in the journal. Keep any criterion that still needs evidence in feedback.

For latency, record the measured milestones from startup and READY through PARTIAL, STOP and TXT. In continuous audio, record PCM loss and word accuracy separately. A WAV replay in Chromium covers the application and engine with controlled input. Physical microphones and WASAPI capture have their own checks.

[Recipes and suites](ATF_Speech_Testing.md) · [Capture evidence](../audio/ATF_Speech_Device_Capture.md) ·
[Journal](ATF_Speech_Implementation_Journal.md) · [Feedback](../feedback/README.md)
