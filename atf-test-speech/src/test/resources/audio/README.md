# English audio fixtures and smoke corpus

The six root files are PCM16 mono at 16 kHz, each below 1 MB. The manifest pins hashes, frames, references, provenance, split and thresholds before inference. References originate independently of recognizer output.

| Fixture | Duration | Reference or input | Gate |
| --- | --- | --- | --- |
| `jfk-en` | 11 s | Public-domain inaugural excerpt. | WER ≤ 0.20 |
| `synthetic-en` | 4.47 s | Two authored sentences, Microsoft David Desktop/en-US. | WER ≤ 0.15 |
| `silence` | 2 s | Zero PCM and no speech. | Zero insertions, undefined WER. |
| `synthetic-quiet-en` | 4.47 s | Synthetic PCM divided by 8, truncated toward zero, about −18 dB. | WER ≤ 0.15 |
| `synthetic-padded-en` | 7.47 s | 2 s zero prefix and 1 s zero suffix around synthetic PCM. | WER ≤ 0.15 |
| `noise` | 2 s | Deterministic uint32 LCG, amplitudes ±2000. | Zero insertions, undefined WER. |

The pinned Whisper VAD smoke observed 2 substitutions over 22 JFK words and 1 punctuation substitution over 10 synthetic words. Silence and noise gave empty text and zero segments. Quiet and padded derivatives share the same synthetic speaker.

[JFK sample](https://github.com/ggml-org/whisper.cpp/blob/v1.9.5/samples/jfk.wav) · [Independent JFK reference, USG-17](https://www.jfklibrary.org/learn/about-jfk/historic-speeches/inaugural-address)

## Provenance and scope

The [manifest](manifest.json) records the six fixtures. The synthetic prompt uses two authored English sentences and a local voice. A changed synthesis environment can change the bytes. Review the manifest and provenance before replacing a fixture.

The six-input smoke covers an identified human excerpt, one synthetic voice, its derivatives, silence and noise. The independent Sintel caption exercise and the blind holdout have separate manifests and qualification scopes. [Sintel captions](../captions/README.md) · [EdAcc V1 holdout](../../../../../docs/audio/ATF_Speech_Holdout.md)
