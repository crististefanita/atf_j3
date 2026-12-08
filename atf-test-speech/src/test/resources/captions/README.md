# Independent development captions

CaptionTrack verifies original bytes before parsing the pinned WebVTT and SRT subsets. Preserve the source text, punctuation and diacritics. SRT joins lines in each cue after trimming their edges.

```mermaid
flowchart LR
    Track["Pinned captions"] -->|verify hash| Parse["CaptionTrack"]
    Parse -->|checks ranges| Window["Complete cues"]
    Window -->|compares| Wer["WER"]
```

<details>
<summary><strong>Legend — responsibilities and limits</strong></summary>

- Refuse cut, overlapping or duplicate cues, incorrect hashes, automatic or translated references and ambiguous markup.
- Published caption wording is a reproducible comparator. Speaker clues and visual punctuation require independent acoustic evaluation.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Audio fixtures](../audio/README.md)
- [Corpus and execution](../../../../../docs/ATF_Speech_Caption_Corpus.md)

</details>

| Track | Source and selection | Boundary |
| --- | --- | --- |
| `sintel-en.vtt` | [MDN / Ian Devlin example](https://developer.mozilla.org/en-US/docs/Web/Media/Guides/Audio_and_video_delivery/Adding_captions_and_subtitles_to_HTML5_video) · `sintel-smoke.json` | 3 windows, CC BY 3.0, Blender Foundation, durian.blender.org. [Test] is a demo cue. |
| `TOS-en.srt` | [Blender release](https://mango.blender.org/download/) | 5 windows, CC BY 3.0. Celia/Thom assignments are provisional. Omit the open last cue from WER. |
| `cosmos-laundromat-en-dialogue.srt` | [Wikimedia TimedText](https://commons.wikimedia.org/wiki/TimedText:Cosmos_Laundromat_-_First_Cycle_-_Official_Blender_Foundation_release.webm.en.srt) | Film license CC BY-SA 3.0. Remove leading role markers and visual line breaks. Cue 27 remains unresolved. |
| `sintel-full-en.srt` | [Official Sintel track](https://durian.blender.org/download/) | CC BY 3.0. Cues 14–15 have a 14.75 s gap with score/effects. Cues 20–23 use transcript speaker clues only. WER threshold 0.20. |
| `elephants-dream-en.srt` | [Wikimedia TimedText](https://commons.wikimedia.org/wiki/TimedText:Elephants_Dream(HQ).webm.en.srt) | Revision 180598373. Text CC BY-SA 4.0, video CC BY-SA 2.5. 4 WAVs and UNRESOLVED speaker IDs. |
| `sprite-fright-en-source.srt` | [Wikimedia TimedText](https://commons.wikimedia.org/wiki/TimedText:Sprite_Fright_-_Blender_Open_Movie-full_movie.webm.en.srt) | Revision 1067494470, text CC BY-SA 4.0, audio CC BY 1.0. Derive a parser-safe copy by removing italic tags and verify both hashes. |

## Identity and score admission

- Pin the media source/version, PCM windows and caption hash in each manifest. Keep complete films and inference receipts external.
- Sintel MDN SHA-256 `82da8127b0620ec080d99b99f1954783389482add071a896c3251bb88a42c600` and Tears of Steel SHA-256 `ce9578f6fe098a5821045a38884b229160f9e7ba27890448a92f5be330c6e6fe`.
- The full Sintel manifest includes Wikisource revision 13782796 and FFmpeg 8.1.2. The Cosmos manifest keeps separate original and cleaned digests.
- The 4 scorable Sprite Fright Sherpa receipts passed lifecycle and integrity checks while failing WER 0.20. Exclude the open final cue. The component verifies fixtures and the ASR run supplies the hypothesis.
