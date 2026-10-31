# Corpus EN — smoke local

## Pe scurt

Colecția conține șase WAV-uri PCM16 mono 16 kHz, fiecare sub un megabyte.
`manifest.json` fixează hash-urile, frame-urile, referințele, proveniența,
split-ul și pragurile. Expected-ul nu este derivat din output-ul recognizerului.

| ID | Durată | Referință / scop | Prag inițial |
|---|---:|---|---|
| `jfk-en` | 11 s | vorbire umană public-domain, fragment inaugural JFK | WER ≤ 0,20 |
| `synthetic-en` | 4,47 s | două propoziții proprii, Microsoft David Desktop/en-US | WER ≤ 0,15 |
| `silence` | 2 s | PCM zero; nicio vorbire | zero inserții, WER nedefinit |
| `synthetic-quiet-en` | 4,47 s | PCM sintetic / 8, truncare spre zero, aproximativ −18 dB | WER ≤ 0,15 |
| `synthetic-padded-en` | 7,47 s | 2 s prefix zero + PCM sintetic + 1 s suffix zero | WER ≤ 0,15 |
| `noise` | 2 s | LCG uint32 determinist, amplitudine ±2000; fără vorbire | zero inserții, WER nedefinit |

Pragurile și referințele sunt fixate înaintea inferenței. VAD-ul păstrează
cuvintele, dar poate schimba punctuația: JFK are 2 substituții din 22 de
cuvinte, iar promptul sintetic are o substituție de punctuație din 10.
Tăcerea/zgomotul au text gol și zero segmente. Nu declarăm WER zero general.

## Proveniență și limite

Clipul JFK este preluat din
[whisper.cpp v1.9.5](https://github.com/ggml-org/whisper.cpp/blob/v1.9.5/samples/jfk.wav).
[JFK Library, USG-17](https://www.jfklibrary.org/learn/about-jfk/historic-speeches/inaugural-address)
identifică înregistrarea guvernamentală ca public domain și furnizează referința
istorică independentă. Transcrierea lexicală este stabilă; punctuația rămâne
observabilă în politica WER conservatoare.

Clipul sintetic folosește text propriu, două propoziții în engleză. Vocea
sintetică și generatorul nu sunt modele de redistribuit; resursa este un fixture
local de test. Scriptul de regenerare este în `tools/speech`.
Tăcerea este generată determinist din zero samples.

Acesta este un **integration smoke**, nu un holdout reprezentativ: un singur
vorbitor uman istoric, o voce sintetică și lipsa zgomotului/accentelor variate
nu susțin o notă generală de acuratețe. Variantele quiet/padded sunt derivate
și corelate cu aceeași voce; nu măresc numărul de vorbitori independenți. Restanțele sunt în feedback-ul corpusului.
