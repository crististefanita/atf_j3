# Corpus EN — smoke local

## Pe scurt

Colecția conține trei WAV-uri PCM16 mono 16 kHz, sub un megabyte cumulat.
`manifest.json` fixează hash-urile, frame-urile, referințele, proveniența,
split-ul și pragurile. Expected-ul nu este derivat din output-ul recognizerului.

| ID | Durată | Referință / scop | Prag inițial |
|---|---:|---|---|
| `jfk-en` | 11 s | vorbire umană public-domain, fragment inaugural JFK | WER ≤ 0,20 |
| `synthetic-en` | 4,47 s | două propoziții proprii, Microsoft David Desktop/en-US | WER ≤ 0,15 |
| `silence` | 2 s | PCM zero; nicio vorbire | zero inserții, WER nedefinit |

Pragurile au fost fixate înaintea primei inferențe. Cele două clipuri cu
vorbire au produs WER 0. Tăcerea a produs output invalid și rămâne un E2E roșu;
testul de guard verifică refuzul, fără să-l transforme în acceptanță acustică.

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
nu susțin o notă generală de acuratețe. Restanțele sunt în feedback-ul corpusului.
