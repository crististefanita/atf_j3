# Sherpa — persistent worker atlas

## At a glance

One `SherpaStreamEngine` owns an external child JVM and pinned ASR/EN
formatting dependencies. Native code never loads in the orchestration JVM.
Opening subsequent sessions reuses loaded models and creates a fresh native
stream. The prototype is opt-in. The current pinned native-text profile passes the original smoke gate; representative holdout remains open.

| Class | Reason to change |
|---|---|
| `SherpaSettings`, `PinnedSpeechFile` | typed profile, compatibility, paths, hashes and independent budgets |
| `SherpaStreamEngine` | one loaded owner, session exclusion, startup evidence and explicit shutdown |
| `SherpaStreamSession` | contiguous PCM, revisions, artifact budget and terminal receipt |
| `SherpaWorkerConnection` | process ownership, bounded pipes, deadline, diagnostics and no replay |
| `WorkerProtocol` | versioned strict UTF-8 JSONL request/reply schema |
| `SherpaWorkerMain` | typed SDK/JNI integration and native resource release |
| `SherpaTextFormatter` | explicit native-text/restoration policy and optional formatting resource ownership |
| `FinalTextIntegrity` | casing/punctuation-only finalization with word boundaries preserved |

```mermaid
stateDiagram-v2
    [*] --> Open: explicit engine.open
    Open --> Open: ordered PCM / partial snapshot
    Open --> Final: explicit finish + validated result + receipt
    Open --> Cancelled: cancel or unfinished close
    Open --> Failed: gap / limit / protocol / timeout / I/O
    Final --> [*]
    Cancelled --> [*]
    Failed --> [*]
```

<details>
<summary><strong>Legend — terminal states</strong></summary>

- A complete/cancelled session releases its native stream; another session
  may start on the same loaded owner. A failed exchange invalidates the owner.
- `close` cancels pending input; no text is replayed or finalized implicitly.
- Per-session methods serialize operations. The caller must not multiplex
  audio across threads or close/open concurrently as an application protocol.
- A process failure retains bounded stderr and session/startup diagnostics.
  Cleanup errors cannot replace the primary exchange failure.
- Receipt status is authoritative when output persistence fails after decode;
  an event log does not certify returned text or a quality verdict.

</details>

## Read before changing the boundary

READY means version/pins/model construction succeeded, not acoustic acceptance.
Request/reply type, session, sequence and sample counts must match. Partial
output cannot contain formatted final text. Deadline includes pipe write and
reply read; uncertain exchanges poison the owner. Dedicated daemon platform
threads isolate blocking Java 21 Windows pipes from virtual-thread carriers.

The schema-2 native policy preserves recognizer casing/punctuation and avoids a second punctuation pass. Schema 1 retains its original eight-pin restoration policy.
Formatting sees recognizer text only. It preserves raw output and cannot
merge/split words, change numbers or invent a sentence from silence. Changing
the formatter/model requires its own pins and unchanged negative contracts.
Beam search was rejected for the prepared profile after non-speech insertions.

No default download, Python, ASR algorithm, test oracle or renderer belongs
here. Test-only worker/channel doubles remain under `src/test` and do not
certify native recognition.

[Public session port](../streaming/README.md) ·
[profile, preparation and native tests](../../../../../../../docs/assessment/ATF_Speech_Sherpa_Prototype.md).

## Explicit model family and owned startup

| Profile | Native family selection |
|---|---|
| schema 1 / 2 | original AUTO behavior; an omitted modelType migrates to AUTO before strict operator binding |
| schema 3 | required exact modelType; AUTO, null, ordinal numbers, unknown or whitespace-altered names are rejected |

The prepared Kroko profile declares ZIPFORMER2. No family is guessed from
modelName, a filename, a transcript or a test reference. Both parent and child
still verify every pinned file. Existing Java constructors retain AUTO;
existing evidence constructors explicitly report an unspecified legacy value.
The metadata records the declared selection: AUTO does not claim that a
particular native family was independently detected by the ATF.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8}}}%%
flowchart LR
    Profile["Operator YAML / JSON"] -->|strict migration + pins| Parent["Owned canonical JSON"]
    Parent -->|bounded JSON; no YAML in child| Child["Native worker"]
    Child -->|pins + explicit family| Native["Recognizer + formatter"]
    Native -->|READY within unchanged budget| Session["Serial sessions"]
    Child -->|failure / deadline| Reject["Typed cause + last observed phase"]
```

The child accepts a complete bounded canonical JSON profile through
WorkerProtocol. It does not repeat operator YAML parsing or migrations, and
its runtime classpath excludes YAML/SnakeYAML. Strict duplicates, unknown
properties, scalar coercion, missing/null fields, truncation, trailing tokens
and the 65536-byte profile bound remain enforced. Request readers and reply
writers are prepared before readiness; no disposable warmup or audio replay
is used. Test adversaries prepare their real control patterns before READY.

WorkerStartupTrace in the Speech process package is shared with capture.
Markers contain bounded phase names and worker-relative nanoseconds, without
PCM or transcript text. Only complete records are read. A last observed phase
is diagnostic context, never proof of timely parent readiness. Startup failure
retains that phase through the engine and consumer observation.

Startup uses one monotonic budget from channel preparation/launch through
observed readiness. Exchanges share one deadline across JSON encoding, pipe
write and reply parsing; receiving a late reply cannot restart that budget.
Parent profile verification/preparation is a separate interval. CLOSE retains
late diagnostic overflow and unconfirmed cleanup instead of returning success.
[Measured guest investigation](../../../../../../../docs/assessment/ATF_Speech_Sherpa_Prototype.md#guest-startup-investigation).
