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

## Proveniență și domeniu

[Manifestul](manifest.json) consemnează cele șase fixture-uri. Promptul sintetic folosește două propoziții în engleză și o voce locală. Schimbarea mediului de sinteză poate schimba octeții. Revizuiește manifestul și proveniența înainte de înlocuirea unui fixture.

Smoke-ul pe șase intrări acoperă un fragment uman identificat, o voce sintetică, variantele ei, tăcerea și zgomotul. Proba independentă cu subtitrări Sintel și holdout-ul orb au manifeste și domenii de calificare distincte. [Subtitrări Sintel](../captions/README.md) · [Holdout EdAcc V1](../../../../../docs/audio/ATF_Speech_Holdout.md)
