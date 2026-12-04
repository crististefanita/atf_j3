# Media streaming — decoder atlas

## At a glance

Local WAV, MP3, MP4, M4A, FLAC, OGG, AAC and WebM are decoded automatically
to PCM16/mono/16 kHz and offered to the existing persistent ASR session.
The pipeline does not wait for a complete canonical WAV. It is opt-in and
does not replace the default file command or certify the model's quality.

| Responsibility | Owner |
|---|---|
| explicit budgets | `MediaStreamSettings`, existing pinned `FfmpegSettings` |
| finite input identity | `MediaInputSnapshot`: supported demuxer, tool/version pin, bounded verified snapshot |
| incremental decoding | `FfmpegPcmSource`: raw PCM pipe, exact frames, deadline, stderr budget and verified process exit |
| composition | `StreamingMediaTranscriber`: partial callback, decoder EOF, explicit ASR finish, cancellation on failure |
| complete facts | `MediaStreamEvidence`, `StreamingMediaResult`: source/tool/PCM identity and distinct clocks |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8}}}%%
flowchart LR
    File["Local media snapshot"] -->|pinned decoder| Pipe["FFmpeg PCM pipe"]
    Pipe -->|ordered frames| ASR["Persistent ASR session"]
    ASR -->|revisable snapshots| Partial["Partial callback"]
    Pipe -->|zero exit + complete PCM| EOF["Verified decoder EOF"]
    EOF -->|explicit finish| Final["Transcript + raw evidence"]
    Failure["Decode / callback failure"] -->|cancel, no replay| ASR
```

<details>
<summary><strong>Legend — technical completion is not acceptance</strong></summary>

- The source file remains unchanged. Only its owned external snapshot is decoded.
- The first audio track is explicit. No-audio video, corrupt data, odd PCM,
  missing output, non-zero exit, timeout and budget overflow cannot finalize ASR.
- A partial callback failure cancels the prefix. The caller still owns the
  loaded engine; no audio is replayed for recovery.
- Every decoded sample and the complete PCM hash must match the ASR receipt.
- `DECODER_COMPLETE` certifies decoded PCM only; a returned composite result
  additionally requires ASR finalization and its media receipt.
- Try-with-resources cancellation and bounded process cleanup preserve the
  original exception and partial diagnostics. Generic renderer code stays at J0.

</details>

## Use the same session port

```java
var options = new MediaStreamSettings(externalRuns, 2560, 28_800_000, 1_048_576, true);
try (var engine = new SherpaStreamEngine(speechProfile)) {
    var pipeline = new StreamingMediaTranscriber(engine, ffmpegProfile, options);
    var result = pipeline.transcribe(localMedia,
            partial -> System.out.println("PARTIAL " + partial.text()));
    System.out.println("FINAL " + result.stream().transcript().text());
}
```

Partials replace earlier snapshots; do not append them as separate sentences.
The callback receives partials only. The returned result is the explicit final.
`paced=true` uses FFmpeg `-readrate 1`; accelerated mode makes no live-latency
claim. Pipe backpressure bounds finite-file memory and does not prove safe
operation on an unbounded device or network source.

## Timing and remaining scope

Decoder process-through-EOF, ASR session, first partial and decoder-EOF-to-final
are distinct intervals. The latter includes ASR finish/receipt, but is not
source-to-caption latency or a live-edge measurement. Original-media PTS,
codec priming, discontinuities and network arrival times are not reconstructed.

Snapshot/hash/version preparation precedes the decoder; a large local file
still has startup cost. Long-file rotation and network acquisition remain
separate work. Only `file,pipe` protocols are permitted. A YouTube watch URL
is not a local file or a ready media stream; no resolver or network access
is enabled by this package.

[Public session API](../../streaming/README.md) ·
[prototype, tests and quality gate](../../../../../../../../docs/assessment/ATF_Speech_Sherpa_Prototype.md).
