# Incremental media decoding

The explicit local route decodes WAV, MP3, MP4, M4A, FLAC, OGG, AAC and WebM to PCM16 mono at 16 kHz. A persistent ASR session receives frames while FFmpeg is still decoding.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    File["Verified snapshot"] --> Pipe["FFmpeg PCM"]
    Pipe -->|frames| Session["ASR session"]
    Pipe -->|verified EOF| Finish["Explicit finish"]
    Finish --> Final["Transcript + receipt"]
```

<details>
<summary><strong>Legend — responsibilities and limits</strong></summary>

- A zero exit and complete PCM are required before finish. Decoder or callback failure cancels the session.
- DECODER_COMPLETE belongs to the decoder. A returned composite result additionally requires ASR finalization.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Decoder boundary](FfmpegPcmSource.java)
- [Composition](StreamingMediaTranscriber.java)

</details>

| Owner | Contract |
| --- | --- |
| `MediaStreamSettings` · `FfmpegSettings` | Configured budgets and pinned decoder. |
| `MediaInputSnapshot` | Supported demuxer, version pin and bounded verified snapshot. |
| `FfmpegPcmSource` | Exact frames, bounded stderr, deadline and verified process exit. |
| `StreamingMediaTranscriber` | Partial callback, decoder EOF, explicit finish and cancellation on failure. |
| `MediaStreamEvidence` · `StreamingMediaResult` | Source, tool and PCM identity with distinct clocks. |

## Call the session port

<details>
<summary><strong>Example — stream of finite local input</strong></summary>

```java
var options = new MediaStreamSettings(externalRuns, 2560, 28_800_000, 1_048_576, true);
try (var engine = new SherpaStreamEngine(speechProfile)) {
    var pipeline = new StreamingMediaTranscriber(engine, ffmpegProfile, options);
    var result = pipeline.transcribe(localMedia,
            partial -> System.out.println("PARTIAL " + partial.text()));
    System.out.println("FINAL " + result.stream().transcript().text());
}
```

</details>

- The first audio track is explicit. No audio, corrupt or odd PCM, missing output, nonzero exit, timeout and overflow all block finalization. PCM count and hash must match the ASR receipt.
- Partials replace older snapshots. The return value carries the final. With paced=true, FFmpeg uses -readrate 1. The caller retains the engine after errors.
- Decoder EOF, first partial, session duration and EOF-to-final are distinct. EOF-to-final includes ASR finish and receipt. Original PTS, codec priming and network arrival timing stay outside the measured interval.
- Snapshot and hash setup precedes decoding. Pipe backpressure bounds finite-file memory. Only file,pipe protocols are enabled. Device capture, long-file rotation and network acquisition have separate contracts.

[Session port](../../streaming/README.md) · [Prototype and quality gate](../../../../../../../../docs/assessment/ATF_Speech_Sherpa_Prototype.md)
