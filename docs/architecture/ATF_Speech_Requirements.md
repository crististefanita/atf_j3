<a id="atf-speech--cerințe-și-limite-verificate"></a>
# ATF Speech — checked requirements and limits

<a id="pe-scurt"></a>
## In short

J3 serves two distinct streams: operational transcription and independent reference acceptance. The domain
remains **EN → EN, local**, with seven modules. We do not confuse the technical success of a transcript
with proven accuracy.

| ID | Requirement | Owner / observable criterion |
|---|---|---|
| FILE-01 | Canonical WAV, MP3 and MP4 to UTF-8 text | Speech validates/converts; the command defaults to saving near source |
| FILE-02 | existing input and results are not overwritten | preflight before inference; publication without replacement, proven negative |
| MEDIA-01 | explicit, local and auditable conversion | FFmpeg pin SHA/version; the first audio track; original and normalized have distinct hash-uri |
| MODEL-01 | runtime, ASR and VAD verifiable | verified pinning; strictly typed profiles, a single document without coercion; explicit preparation, no download from Maven/teste |
| SILENCE-01 | no invented words or timestamps | VAD real; segmentless silence/noise; the weak voice and the pauses keep the reference |
| QUALITY-01 | expected independent and comprehensive evaluation | WER conservative S/D/I calculated once; sills do not relax after rolling |
| AUDIT-01 | neutral metadata and collapsible assertions | J10 consumed; TEST BODY with comparison Kit per summon component/E2E, preparation independent of ASR and preview 240 |
| DOC-01 | navigable local documentation and no lost cells | CommonMark/HTML anchors, strict GFM tables and balanced details; prose and Mermaid have separate verification |
| OPERATION-01 | a command for a file | script PowerShell → application Speech without JUnit; TXT/JSON and optional Reporting adapter |
| OPERATION-02 | result and limits explained separately | result, problems observed, UX/tehnic and console priorities; no quality PASS no oracle |
| LONGFILE-01 | no arbitrary clip length cap | Speech plans segments by RAM/VRAM, disk and throughput; no truncation; acceptance and benchmark before removing the current guard |
| LIVE-01 | explicit microphone and selected Windows system-output capture | isolated WASAPI child, bounded PCM, STOP/cancel and count/hash proof; native/acoustic acceptance remains separate |
| STREAM-01 | continuous EN audio to local incremental text | open requirement: persistent session, partial/final, finish/cancel, no lost samples; quality and latency tested together |
| WEB-01 | cumulative sessions and explicit microphone controls | Start keeps the text; partial updates in active segment, end concatenates only once; Pause/Continue and Clear have distinct effects, tested in component/E2E |
| SPEAKER-01 | local voice change detection in EN audio | a safe enough change starts a new speaker segment; does not assign identity or decide punctuation; independent multi-vorbitor assessment |
| STRUCTURE-01 | responsibilities and isolated build | seven modules; Reporting at J0; support in hand; JUnit/fixture in test; build in TMP |

<a id="fluxuri-și-coordonate"></a>
## Streams and coordinates

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Source["WAV / MP3 / MP4"] -->|keep| Original["Original + hash"]
    Original -->|explicitly normalizes| PCM["PCM16 · mono · 16 kHz"]
    PCM -->|VAD + ASR| Text["Text complet"]
    Text -->|operational| Files["TXT + JSON / Extent"]
    Text -->|acceptance| Oracle["Independent reference"]
    Oracle -->|audited verdict| Tests["JUnit + Extent"]
```

<details>
<summary><strong>Caption — processing and verdicts</strong></summary>

- The conversion preserves the duration, without `-t` or hidden clipping; formatele/limitele unsupported are denied.
- The first audio track is explicitly selected; video without audio and corrupt media do not produce a valid TXT.
- ASR segments are in normalized timeline WAV. PTS, track delay and video edit lists are not mapped back; The future chunking also requires its own mapping.
- The operational observation is INFO; it does not have WER and does not fabricate a test verdict.
- Capture buffer refuses overflow/gap/duplicate; ASR session and explicit Windows resources have separate lifecycles. Buffer sample does not certify device or quality.

</details>

<a id="limite-deschise"></a>
## Open borders

MODEL-01 and the independent training audit in AUDIT-01 have contracts and regressions to owner. Strict
validation does not start runtime-uri. The media matrix covers actual and canonical WAV non-ASR to
Extent/fallback conversions. [Feedback engine](../feedback/ATF_Speech_Engine_Feedback.md) and [feedback
audit](../feedback/ATF_Speech_Reporting_Feedback.md) retain containment, partial logs, timing and yet
unproven concurrent errors.

The smoke corpus does not certify generalization, accents, music, diarization, or all weak voices. The
order has the budgets of the local profile; does not fragment long files and does not hide rejection by
truncation. LONGFILE-01 is an open product requirement: duration alone does not justify a denial. The
default generated profile has 120 s audio, 8,000,000 bytes and 120 s timeout. The current Guard
(WhisperSettings: max 1800 s / 64,000,000 bytes for an input and max 3600 s process timeout) are limits of
the current implementation, not the product target.
[SPEECH-LONGFILE-01](../feedback/ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar)
requires processing in resource-adapted windows and performance checking. The language is not
self-detecting. STREAM-01 now has a prototype opt-in with persistent sherpa session, partial/final and
explicit formatting policies. The Kroko EN profile passes the original smoke, including the previous five
failures, without threshold relaxation. The EN holdout pilot is executed, but quality gate and continued
acceptance remain open. [The Atlas](../assessment/ATF_Speech_Sherpa_Prototype.md) delimits the contracts
delivered by device, endpoint and still open quality. [The streaming
decision](../assessment/ATF_Speech_Streaming_Decision.md) sets the comparison method, and
[STREAM-02](../feedback/ATF_Speech_Live_Audio_Feedback.md#speech-stream-02--sesiune-persistentă-și-text-incremental-verificabil)
holds the adapter, audit, and closure criteria. The microphone does not turn on by default. WEB-01
preserves content between starts, provides pause/resume and explicit cleanup; SPEAKER-01 requires
segmentation of speaker changes without confusing them with sentence endings. Both are open, with criteria
in [interface
feedback](../feedback/ATF_Speech_Interface_Feedback.md#speech-web-01--sesiuni-cumulative-și-controale-explicite)
and [feedback-ul
live](../feedback/ATF_Speech_Live_Audio_Feedback.md#speech-speaker-01--schimbarea-vocii-și-segment-nou).
Output of agent/build remains in TMP; TXT explicitly requested by the user and its sidecar are operational
results and can be saved near the source.

[Usage](../../tools/speech/README.md) · [tests](../execution/ATF_Speech_Testing.md) · [active feedback](../feedback/README.md) · [journal](../execution/ATF_Speech_Implementation_Journal.md).

<a id="holdout-și-utilizări-reale"></a>
## Holdout and real uses

CORPUS-01 now has [pre-registered EN pilot](../audio/ATF_Speech_Holdout.md), 16 voices and 96 correlated variations; The exact micro-WER is delivered, but the original threshold is not passed. References and selection are not retroactively fixed after ASR. Audio-reference alignment is audited separately and a blind V2 is fixed after disjoint development.

[Fluxurile YouTube/Teams/Windows](../execution/ATF_Speech_Source_Workflows.md) distinguish between finite file, incremental replay and live capture. J3 does not claim export or live capture dintr-o external subtitle facility. STRUCTURE-01 means seven Maven modules plus Core binary, eight logic components supported; Reporting remains binary at owner J0.

<a id="independența-corpusului-și-completitudinea-evaluării"></a>
## Corpus independence and evaluation completeness

Development and blind use disjoint conversations of V1 and each other, with frozen sources/references before inference. An unconfirmed semantic case is not used for parameter selection and is not rewritten after ASR. An independent control has its own criterion and scope.

Expected/evaluated/missing are audit invoices. A partial rate does not decide an outright winner, and unexpected callers remain UNKNOWN. Threshold 0.15, policy WER, preview 240 and structure seven modules + binary Core are retained. [Criteria and evidence](../assessment/ATF_Speech_Reference_Study.md).
