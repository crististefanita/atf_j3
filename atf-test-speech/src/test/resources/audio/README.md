# English audio fixtures and smoke corpus

The six root files are PCM16 mono at 16 kHz, each below 1 MB. The manifest pins hashes, frames, references, provenance, split and thresholds before inference. References originate independently of recognizer output.

| Fixture | Duration | Reference or input | Gate |
| --- | --- | --- | --- |
| `jfk-en` | 11 s | Public-domain inaugural excerpt. | WER ≤ 0.20 |
| `synthetic-en` | 4.47 s | Two authored sentences, Microsoft David Desktop/en-US. | WER ≤ 0.15 |
| `silence` | 2 s | Zero PCM and no speech. | Zero insertions, undefined WER. |
| `synthetic-quiet-en` | 4.47 s | Synthetic PCM divided by 8, truncated toward zero, about −18 dB. | WER ≤ 0.15 |
| `synthetic-padded-en` | 7.47 s | 2 s zero prefix and 1 s zero suffix around synthetic PCM. | WER ≤ 0.15 |
| `noise` | 2 s | Deterministic uint32 LCG, amplitude ±2000. | Zero insertions, undefined WER. |

The pinned Whisper VAD smoke observed 2 substitutions over 22 JFK words and 1 punctuation substitution over 10 synthetic words. Silence and noise gave empty text and zero segments. Quiet and padded derivatives share the same synthetic speaker.

[JFK sample](https://github.com/ggml-org/whisper.cpp/blob/v1.9.5/samples/jfk.wav) · [Independent JFK reference, USG-17](https://www.jfklibrary.org/learn/about-jfk/historic-speeches/inaugural-address)

## Development collections

- Tears of Steel and Cosmos Laundromat are development dialogue with pinned PCM, published captions and provisional role cues. Exclude an open final cue from complete-sentence WER.
- Sprite Fright has 5 EN development windows under 1 MB each. Audio is CC BY 1.0, attribution (CC) Blender Foundation | studio.blender.org. The caption license is CC BY-SA 4.0 and speaker IDs are UNRESOLVED.
- AMI ES2002a contributes 3 meeting windows with PCM identity, time ranges and independent manual word tracks in the AMI manifest.

[Caption manifests and rules](../captions/README.md) · [Corpus atlas](../../../../../docs/ATF_Speech_Caption_Corpus.md)

## LibriSpeech reading reference

The manifest pins 6 utterances from validation.clean and validation.other, 3 speaker IDs per split. It records source CC BY 4.0 attribution and FLAC/PCM hashes. LibriSpeechComponentSuite verifies these artifacts without models or network. [OpenSLR SLR12](https://www.openslr.org/12/) · [Pinned public mirror](https://huggingface.co/datasets/openslr/librispeech_asr/commit/71cacbfb7e2354c4226d01e70d77d5fca3d04ba1)

The retained Sherpa ONNX WASM 1.13.5 receipts with zipformer-en-2023-06-21 passed all 6 individual 0.15 limits. Aggregate WER was 11/144 = 7.64%, clean 3/75 = 4.00%, other 8/69 = 11.59%. All edits were substitutions, 7 tied to final punctuation absent from the source and 4 lexical.

Read-speech development evidence covers the selected material. Blind holdout, dialogue, live latency and diarization use separate protocols. [Reference study](../../../../../docs/ATF_Speech_Reference_Study.md)
