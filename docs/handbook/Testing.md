# Testing, evidence and reporting

Pick the smallest test that establishes the behavior you changed. Increase scope when the claim includes an external process, a recognizer, a browser or a physical device.

<a id="selection"></a>

## Select the verification boundary

| Change | First check | Escalate when |
| --- | --- | --- |
| PCM, configuration or WER rule | Unit input, explicit expected value and a negative case. | The claim crosses a real process or a device. |
| Web revision, Stop or Clear | Node component with injected partial/terminal events. | DOM, keyboard or export needs a browser sanity check. Permission and audio changes need platform evidence. |
| Transport or process lifecycle | Component or integration with assertions on boundary, terminal condition and cleanup. | Use real inference to claim recognition quality. |
| Model or recognition configuration | Pinned development samples and independently prepared reference. | E2E needs full text and declared thresholds. Holdout stays separate from tuning. |
| WASAPI capture | Controlled source or timed replay for position, continuity and STOP. | Physical capture needs evidence for device, source, final transcript and latency. |
| Documentation or dependency identity | Anchor and graph review, governance or provenance as affected. | Run the affected native check when changing an executable rule. |

[Detailed test selections](../ATF_Speech_Testing.md) · [Workspace governance](../../atf-tests/README.md)

<a id="run"></a>

## Run a targeted check in staging

From an owned TMP copy of the project, allocate a Maven cache for the run. The commands below select a Java WER oracle and two model-free Node checks.

<details>
<summary><strong>Commands — WER oracle and Web components</strong></summary>

```powershell
$mavenCache = Join-Path $env:TEMP ('j3-maven-' + [guid]::NewGuid().ToString('N'))
mvn -B -ntp -pl atf-speech -am "-Dmaven.repo.local=$mavenCache" "-Dtest=WordErrorRateOracleTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
node --test atf-test-speech/src/test/js/browser-session.test.mjs atf-test-speech/src/test/js/pcm-worklet.test.mjs
```

</details>

Native inference and physical capture use explicit profiles and isolated output directories. Follow the selection for the intended source and keep the original receipt with its configuration. [Build and staging policy](Maintenance.md#staging)

<a id="evidence"></a>

## Trace a verdict to its owner

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Run["Identified invocation"] -->|records phases| Native["Native test outcome"]
    Run -->|emits speech evidence| Obs["Typed observation"]
    Ref["Independent expectation"] -->|compares| Body["TEST BODY"]
    Obs -->|supplies actual value| Body
    Native -->|projects| Report["Extent"]
    Body -->|audits| Report
```

<details>
<summary><strong>Legend — observation, assertion and projection</strong></summary>

- The native invocation retains the outcome and original failure. A typed observation supplies context for a comparison.
- For audited JUnit component and E2E cases, check the collapsed assertion area under TEST BODY for expected and actual.
- The preview is limited to 240 characters. Evaluators use complete text, and raw evidence remains available for review.

</details>

<details>
<summary><strong>References — implementation and contracts</strong></summary>

- [Speech reporting owner](../../atf-test-speech/src/main/java/atf/speech/acceptance/reporting/README.md)
- [Published library contract](../ATF_Platform_Libraries.md)
- [Test guide and controls](../ATF_Speech_Testing.md)

</details>

- Capture the selected test, revision, input and configuration identity, terminal status and any original diagnostic. Distinguish replay, real inference and physical-device input.
- For Extent, inspect the original HTML after report close. Expand TEST BODY, verify the last assertion and follow the original failure cause when present.
- Keep receipts, logs, full transcripts and generated reports in the owned output directory. Record the scope and stable reference in the project documentation.

The optional operational Extent report describes a transcription run. Acoustic acceptance requires the separate reference-based comparison. [Quality decision](Quality.md#wer) · [Governed baseline](../ATF_Test_Changes_Baseline.md)

[Handbook](../README.md) · [Project overview](../../README.md)
