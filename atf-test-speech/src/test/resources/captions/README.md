# Subtitrări independente Sintel

Fișierul fixat [WebVTT în engleză](sintel-en.vtt) este exemplul MDN / Ian Devlin. [Manifestul](sintel-smoke.json) declară octeții sursei, trei ferestre PCM, pragul WER și proveniența. Audio-ul sursă și dovezile inferenței se află în colecția externă.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Track["Subtitrări fixate"] -->|verifică hash| Parse["CaptionTrack"]
    Parse -->|verifică intervalele| Window["Cue-uri complete"]
    Window -->|compară| Wer["WER"]
```

<details>
<summary><strong>Legendă — responsabilități și limite</strong></summary>

- Refuză cue-urile tăiate, suprapuse sau duplicate, hash-urile greșite, referințele automate ori traduse și markup-ul ambiguu.
- Textul subtitrării publicate este un comparator reproductibil. Indiciile de vorbitor și punctuația vizuală cer o evaluare acustică independentă.

</details>

<details>
<summary><strong>Referințe — surse și probe</strong></summary>

- [Fixture-uri audio](../audio/README.md)
- [Corpus și execuție](../../../../../docs/audio/ATF_Speech_Caption_Corpus.md)

</details>

## Granița acceptanței

- Verifică octeții WebVTT originali înaintea parsării. SHA-256 este `82da8127b0620ec080d99b99f1954783389482add071a896c3251bb88a42c600`.
- CaptionTrack păstrează textul, punctuația și diacriticele în subsetul WebVTT acceptat. Refuză cue-urile tăiate, suprapuse sau duplicate, hash-urile greșite, subtitrările automate ori traduse și markup-ul ambiguu. `[Test]` este un cue demonstrativ.
- Păstrează cue-urile selectate și pragul fix. Verifică ieșirea WASM reală cu referința independentă, cu o calificare separată pentru dispozitivul fizic.

Atribuire · © copyright Blender Foundation | durian.blender.org. Filmul este [CC BY 3.0](https://durian.blender.org/sharing/). Exemplul și fragmentul sunt publicate de [MDN / Ian Devlin](https://developer.mozilla.org/en-US/docs/Web/Media/Guides/Audio_and_video_delivery/Adding_captions_and_subtitles_to_HTML5_video).
