# Subtitrări independente pentru dezvoltare

CaptionTrack verifică octeții originali înaintea parsării subseturilor WebVTT și SRT fixate. Păstrează textul sursei, punctuația și diacriticele. SRT unește liniile fiecărui cue după eliminarea spațiilor de la margini.

```mermaid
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
- [Corpus și execuție](../../../../../docs/ATF_Speech_Caption_Corpus.md)

</details>

| Pistă | Sursă și selecție | Limită |
| --- | --- | --- |
| `sintel-en.vtt` | [Exemplul MDN / Ian Devlin](https://developer.mozilla.org/en-US/docs/Web/Media/Guides/Audio_and_video_delivery/Adding_captions_and_subtitles_to_HTML5_video) · `sintel-smoke.json` | 3 ferestre, CC BY 3.0, Blender Foundation, durian.blender.org. [Test] este un cue demonstrativ. |
| `TOS-en.srt` | [Publicarea Blender](https://mango.blender.org/download/) | 5 ferestre, CC BY 3.0. Atribuirile Celia/Thom sunt provizorii. Exclude ultimul cue deschis din WER. |
| `cosmos-laundromat-en-dialogue.srt` | [TimedText Wikimedia](https://commons.wikimedia.org/wiki/TimedText:Cosmos_Laundromat_-_First_Cycle_-_Official_Blender_Foundation_release.webm.en.srt) | Licența filmului CC BY-SA 3.0. Elimină marcajele inițiale de rol și trecerile vizuale pe rând. Cue-ul 27 rămâne nerezolvat. |
| `sintel-full-en.srt` | [Pista oficială Sintel](https://durian.blender.org/download/) | CC BY 3.0. Cue-urile 14–15 au o pauză de 14.75 s cu muzică/efecte. Cue-urile 20–23 folosesc doar indicii de vorbitor din transcript. Prag WER 0.20. |
| `elephants-dream-en.srt` | [TimedText Wikimedia](https://commons.wikimedia.org/wiki/TimedText:Elephants_Dream(HQ).webm.en.srt) | Revizia 180598373. Text CC BY-SA 4.0, video CC BY-SA 2.5. 4 WAV-uri și ID-uri de vorbitor UNRESOLVED. |
| `sprite-fright-en-source.srt` | [TimedText Wikimedia](https://commons.wikimedia.org/wiki/TimedText:Sprite_Fright_-_Blender_Open_Movie-full_movie.webm.en.srt) | Revizia 1067494470, text CC BY-SA 4.0, audio CC BY 1.0. Derivă o copie pentru parser prin eliminarea tagurilor italice și verifică ambele hash-uri. |

## Identitate și admitere la scor

- Fixează în fiecare manifest sursa/versiunea media, ferestrele PCM și hash-ul subtitrării. Păstrează filmele integrale și dovezile de inferență în afara proiectului.
- Sintel MDN SHA-256 `82da8127b0620ec080d99b99f1954783389482add071a896c3251bb88a42c600` și Tears of Steel SHA-256 `ce9578f6fe098a5821045a38884b229160f9e7ba27890448a92f5be330c6e6fe`.
- Manifestul Sintel integral include revizia Wikisource 13782796 și FFmpeg 8.1.2. Manifestul Cosmos păstrează hash-uri distincte pentru sursă și versiunea curățată.
- Cele 4 dovezi Sherpa evaluabile din Sprite Fright au trecut verificările de ciclu și integritate, dar au eșuat la WER 0.20. Exclude cue-ul final deschis. Componenta verifică fixture-urile, iar rularea ASR furnizează ipoteza.
