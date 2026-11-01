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
[profile, preparation and native tests](../../../../../../../docs/ATF_Speech_Sherpa_Prototype.md).
