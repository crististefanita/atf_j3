# Independent Sintel captions

The pinned [English WebVTT](sintel-en.vtt) is the MDN / Ian Devlin example. The [manifest](sintel-smoke.json) defines the source bytes, three PCM windows, WER threshold and provenance. The source audio and inference receipts live in the external collection.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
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
- [Corpus and execution](../../../../../docs/audio/ATF_Speech_Caption_Corpus.md)

</details>

## Acceptance boundary

- Verify original WebVTT bytes before parsing. SHA-256 is `82da8127b0620ec080d99b99f1954783389482add071a896c3251bb88a42c600`.
- CaptionTrack preserves text, punctuation and diacritics in the supported WebVTT subset. Reject cut, overlapping or duplicate cues, wrong hashes, automated or translated captions and ambiguous markup. `[Test]` is a demo cue.
- Keep the selected cues and score gate fixed. Verify actual WASM output against the independent reference, with physical device qualification separate.

Attribution · © copyright Blender Foundation | durian.blender.org. The film is [CC BY 3.0](https://durian.blender.org/sharing/). The example and fragment are published by [MDN / Ian Devlin](https://developer.mozilla.org/en-US/docs/Web/Media/Guides/Audio_and_video_delivery/Adding_captions_and_subtitles_to_HTML5_video).
