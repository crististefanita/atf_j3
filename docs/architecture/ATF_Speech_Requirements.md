<a id="atf-speech--cerințe-și-limite-verificate"></a>
# ATF Speech — checked requirements and limits

<a id="pe-scurt"></a>
## In short

J3 processes **audio EN → text EN**. The transcription publishes the result. Acceptance compares the complete
text with an independent reference. The live catalogue has four Maven modules and five JAR/POM libraries.
[POM](../../pom.xml) · [Biblioteci](../../lib/README.md)

| ID | Requirement | Owner / criteriu observabil |
|---|---|---|
| FILE-01 | CANON WAV, MP3 and MP4 to text UTF- 8 | Speech validates / converts; command saves by default near source |
| FILE-02 | input and existing results are not overwritten | preflight before inference; publication without rebuke, tested negative |
| MEDIA-01 | explicit, local and auditable conversion | FFmpeg pin SHA/version; first audio track; original and normalized have distinct hashes |
| MODEL-01 | Runtime, ASR and VAD verifiable | verified pinning; strictly typed profiles, single document without coercitions; explicit training without download from Maven/teste |
| SILENCE-01 | words or timestamps invented | VAD actual; silence / noise without segments; poor voice and breaks keep reference |
| QUALITY-01 | independently expected and fully evaluated | WER conservative S/D/I calculated once; thresholds do not relax after rolling |
| AUDIT-01 | Neutral metadata and collapsible assertions | Reporting in lib; TEST BODY with comparison Kit per invoking component/E2E, ASR independent training and 240 preview |
| DOC-01 | local navigable documentation and no lost cells | CommonMark/HTML anchors, strict GFM tables and balanced details; prose and Mermaid have separate verification |
| OPERATION-01 | a file order | PowerShell script → Speech app without JUnit; TXT/JSON and Reporting adapter optional |
| OPERATION-02 | result and limits explained separately | result, observed problems, UX/tehnic and priorities on console; no quality PASS without oracle |
| LONGFILE-01 | without arbitrary ceiling of the duration of the video | Speech plans segments after RAM/VRAM, disc and throughput; no trunks; acceptance and benchmark prior to the removal of current guard -urilor |
| LIVE-01 | explicit microphone and selected Windows system-output capture | isolated WASAPI child, bounded PCM, STOP/cancel and count/hash proof; native/acoustic acceptance remains separate |
| STREAM-01 | EN continuous audio to local incremental text | Open requirement: persistent session, partial/final, finish/cancel, no samples lost; quality and latency tested together |
| WEB-01 | cumulative sessions and explicit controls for the microphone | Delivered: Start keeps text, partial results rewrite active segment, STOP only concatenates once; Pause, Resume and Clear text are tested in E2E mocked. Sound quality remains separate. |
| SPEAKER-01 | local detection of voice change in EN audio | a sufficiently safe change begins a new segment of speaker; does not assign identity or decide punctuation; independent multi-vorbitor evaluation |
| STRUCTURE-01 | isolated responsibilities and building | four Maven modules and five binary libraries; Reporting to J0; main support; JUnit/fixture in test; build in TMP |

<a id="fluxuri-și-coordonate"></a>
## Streams and coordinates

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Input["EN file"] -->|normalize| PCM["PCM16 mono 16 kHz"]
    PCM -->|VAD and ASR| Text["Text complet"]
    Text -->|operational| Output["TXT and sidecarb -uri"]
    Text -->|acceptance| Quality["Comparison WER"]
    Reference["Reference fixed"] -->|expected| Quality
    Quality -->|public| Audit["JUnit and Extent"]
```

<details>
<summary><strong>Legend - result and coordinates</strong></summary>

- The preparation retains the original and hashes. FFmpeg selects the first audio track and retains the
  duration. Media without audio or corrupt is denied.
- ASR segments are in -ul PCM. PTS, delays and edit lists of -ului video asking for separate mapping.
- The command may publish an INFO report. WER and the verdict of acceptance require an independent reference
  and complete text.

</details>

<details>
<summary><strong>Reference - preparation and comparison</strong></summary>

- [Media preparation](../../atf-speech/src/main/java/atf/speech/media/LocalMediaPreparation.java)
- [Evaluatorul](../../atf-speech/src/main/java/atf/speech/quality/TranscriptAssessment.java)
- [Command and sidecars](../execution/ATF_Speech_Usage.md)

</details>

<a id="limite-deschise"></a>
## Open borders

| Criteriu | Available evidence | What's left to check |
|---|---|---|
| MODEL-01 / AUDIT-01 | Strict configuration and media preparation independent of ASR with Extent/fallback | Containment, partial logbooks, timing and simultaneous errors. [Motor](../feedback/ATF_Speech_Engine_Feedback.md) · [Audit](../feedback/ATF_Speech_Reporting_Feedback.md) |
| LONGFILE-01 | explicitly refuse to exceed the profile budget | Windows adapted to resources, continuity and benchmark without truncation. [Long Files](../feedback/ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar) |
| STREAM-01 | Sherpa opt-inPersistent session, and partial/final. Kroko EN trece smoke-ul with initial thresholds. | Holdout, endpointing and continuous acceptance with simultaneous measurement of quality and latency. [Prototip](../assessment/ATF_Speech_Sherpa_Prototype.md) · [Comparison](../assessment/ATF_Speech_Streaming_Decision.md) |
| WEB-01 | Cumulative sessions, Pause, Resume, Clear text and export tested with microphone and simulated transport | Quality on physical microphone. [Interface](../feedback/ATF_Speech_Interface_Feedback.md#speech-web-01--sesiuni-cumulative-și-controale-explicite) |
| SPEAKER-01 | Corpus development and formatting samples with simulated signals | Local detector and independent acoustic oracles. Voice change can mark a turn. Punctuation and identity have their own criteria. [Feedback live](../feedback/ATF_Speech_Live_Audio_Feedback.md#speech-speaker-01--schimbarea-vocii-și-segment-nou) |

| Profil Whisper | Audio duration | Entry | Timeout proces |
|---|---:|---:|---:|
| Generat implicit | 120 s | 8.000.000 bytes | 120 s |
| Maximum in manufacturer | 1.800 s | 64.000.000 bytes | 3.600 s |

The profile uses the declared EN language. Build and the samples remain in TMP. TXT and the operator's
required -urile sidecarb can be saved near the source.

[Usage](../../tools/speech/README.md) · [Teste](../execution/ATF_Speech_Testing.md) ·
[Feedback activ](../feedback/README.md) · [Jurnal](../execution/ATF_Speech_Implementation_Journal.md)

<a id="holdout-și-utilizări-reale"></a>
## Holdout and real uses

CORPUS-01 now has [pre-registered EN pilot](../audio/ATF_Speech_Holdout.md), 16 voices and 96 correlated variations; The exact micro-WER is delivered, but the original threshold is not passed. References and selection are not retroactively fixed after ASR. Audio-reference alignment is audited separately and a blind V2 is fixed after disjoint development.

[Fluxurile YouTube/Teams/Windows](../execution/ATF_Speech_Source_Workflows.md) distinguishes the finished
file, replicay-ul incrementally and live capture. J3 does not claim export or live capture from -o External
Subtitling Facility. The catalog STRUCTURE- 01 is declared in POM.

<a id="independența-corpusului-și-completitudinea-evaluării"></a>
## Corpus independence and evaluation completeness

Development and blind use disjoint conversations of V1 and each other, with frozen sources/references before inference. An unconfirmed semantic case is not used for parameter selection and is not rewritten after ASR. An independent control has its own criterion and scope.

Expected/evaluated/missing are audit facts. A partial rate does not decide a full winner and the unexpectedly
callerers remain UNKNOWN. 0,15 threshold, WER policy and preview-ul 240 are maintained. [Criteria and
evidence](../assessment/ATF_Speech_Reference_Study.md).
