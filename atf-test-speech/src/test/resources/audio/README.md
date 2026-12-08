# Fixture-uri audio în engleză și corpusul smoke

Cele șase fișiere din rădăcină sunt PCM16 mono la 16 kHz, fiecare sub 1 MB. Manifestul fixează hash-urile, cadrele, referințele, proveniența, partiția și pragurile înainte de inferență. Referințele provin independent de rezultatul motorului.

| Fixture | Durată | Referință sau intrare | Prag |
| --- | --- | --- | --- |
| `jfk-en` | 11 s | Fragment inaugural în domeniul public. | WER ≤ 0.20 |
| `synthetic-en` | 4.47 s | Două propoziții proprii, Microsoft David Desktop/en-US. | WER ≤ 0.15 |
| `silence` | 2 s | PCM zero și lipsa vorbirii. | Zero inserții, WER nedefinit. |
| `synthetic-quiet-en` | 4.47 s | PCM sintetic împărțit la 8, trunchiat spre zero, aproximativ −18 dB. | WER ≤ 0.15 |
| `synthetic-padded-en` | 7.47 s | Prefix zero de 2 s și sufix zero de 1 s în jurul PCM sintetic. | WER ≤ 0.15 |
| `noise` | 2 s | LCG uint32 determinist, amplitudine ±2000. | Zero inserții, WER nedefinit. |

Smoke-ul Whisper cu VAD fixat a observat 2 substituții din 22 de cuvinte la JFK și 1 substituție de punctuație din 10 cuvinte la textul sintetic. Tăcerea și zgomotul au dat text gol și zero segmente. Variantele atenuată și cu padding folosesc același vorbitor sintetic.

[Mostra JFK](https://github.com/ggml-org/whisper.cpp/blob/v1.9.5/samples/jfk.wav) · [Referința JFK independentă, USG-17](https://www.jfklibrary.org/learn/about-jfk/historic-speeches/inaugural-address)

## Colecții de dezvoltare

- Tears of Steel și Cosmos Laundromat sunt dialoguri de dezvoltare, cu PCM fixat, subtitrări publicate și roluri provizorii. Exclude cue-ul final deschis din WER-ul pe propoziții complete.
- Sprite Fright are 5 ferestre EN de dezvoltare sub 1 MB fiecare. Audio-ul este CC BY 1.0, cu atribuirea (CC) Blender Foundation | studio.blender.org. Licența subtitrării este CC BY-SA 4.0, iar ID-urile de vorbitor sunt UNRESOLVED.
- AMI ES2002a contribuie cu 3 ferestre de ședință, cu identitate PCM, intervale și piste independente de cuvinte adnotate manual în manifestul AMI.

[Manifeste și reguli pentru subtitrări](../captions/README.md) · [Atlasul corpusului](../../../../../docs/ATF_Speech_Caption_Corpus.md)

## Referința LibriSpeech pentru vorbire citită

Manifestul fixează 6 rostiri din validation.clean și validation.other, cu 3 ID-uri de vorbitor per partiție. Consemnează atribuirea CC BY 4.0 și amprentele FLAC/PCM. LibriSpeechComponentSuite verifică artefactele fără modele sau rețea. [OpenSLR SLR12](https://www.openslr.org/12/) · [Mirror public fixat](https://huggingface.co/datasets/openslr/librispeech_asr/commit/71cacbfb7e2354c4226d01e70d77d5fca3d04ba1)

Dovezile păstrate din Sherpa ONNX WASM 1.13.5 cu zipformer-en-2023-06-21 au trecut toate cele 6 praguri individuale de 0.15. WER agregat a fost 11/144 = 7.64%, clean 3/75 = 4.00%, other 8/69 = 11.59%. Toate editările au fost substituții, 7 legate de punctuația finală absentă din sursă și 4 lexicale.

Dovezile de dezvoltare pe vorbire citită acoperă materialul selectat. Holdout-ul orb, dialogul, latența live și diarizarea folosesc protocoale separate. [Studiul referințelor](../../../../../docs/ATF_Speech_Reference_Study.md)
