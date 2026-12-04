# ATF Speech — pregătire explicită

## Pe scurt

[Comanda audio/video](../../docs/execution/ATF_Speech_Usage.md) salvează TXT lângă sursă,
cu JSON/Extent opționale și build izolat. Aceste scripturi pregătesc și
dependențe externe, plus un fixture sintetic.
Nu sunt legate de lifecycle-ul Maven și nu instalează software, voce sau
modele în checkout. Windows x64 CPU este profilul verificat.

[Aplicația Web găzduită](https://crististefanita.github.io/atf_j3/) folosește
Sherpa WebAssembly în browser. `Build-SpeechBrowser.mjs --output <dosar-extern-nou>`
verifică arhiva fixată și construiește pachetul static în afara sursei.
Workflow-ul dedicat publică în GitHub Pages. [Folosire și verificare](../../docs/architecture/ATF_Speech_Interfaces.md#folosire-web)

## Runtime nativ

Din staging TMP, cu PowerShell și acces HTTPS:

```powershell
./tools/speech/Prepare-SpeechRuntime.ps1 -Destination "$env:TEMP/atf-speech-runtime-nou"
```

Alege un director nou, în afara checkout-ului. Scriptul verifică SHA-256 pentru
pachetul oficial `b5454` / whisper.cpp 1.9.5, `ggml-base.en.bin` și Silero VAD 6.2.0, apoi scrie
`runtime.yaml` și proveniența. YAML-ul folosește sintaxa JSON, subset valid YAML;
loaderul respinge câmpuri necunoscute sau duplicate. Schema speech este 2;
VAD-ul nu poate fi omis implicit. `-WithMedia` pregătește separat FFmpeg
8.1.2 pin-uit și `media.yaml`; acesta nu intră în schema Whisper.

- [Pachetul oficial](https://github.com/ggml-org/whisper.cpp/releases/tag/b5454).
- [Modelul fixat](https://huggingface.co/ggerganov/whisper.cpp/tree/5359861c739e955e79d9a303bcbc70fb988958b1).

O pregătire încheiată nu certifică ASR. Rulările JUnit ulterioare folosesc
doar căile locale configurate; nu implementează download ori cloud fallback.
Blocarea egress-ului la nivel OS nu a fost probată în acest increment.

## Audio sintetic

`New-SyntheticTestAudio.ps1` necesită Windows PowerShell 5.1 și o voce locală
en-US deja instalată. Produce promptul fixat înainte de inferență și WAV PCM
canonic, într-un director nou ales explicit. Nu deschide microfonul.

Fixture-ul versionat rămâne fixat prin hash. Regenerarea este o operație
manuală; OS/vocea pot modifica bytes și impun revizuirea provenienței și
manifestului. Nu regenera expected-ul cu motorul ASR evaluat.

## Sherpa streaming opt-in

`Prepare-SherpaRuntime.ps1` pregătește un director extern nou pentru prototipul
Windows x64 CPU, cu SDK/JNI 1.13.5 și Kroko EN 2025-08-06 pin-uit, cu text nativ.
`sherpa-runtime-manifest.json` fixează URL/revizie/SHA și limitele profilului.
Cache-ul opțional este numai citit și verificat; nu există overwrite ori
fallback de rețea pentru cache invalid. Manifestul distinge digestul observat
ATF istoric al arhivei punctuation de checksum-urile upstream; profilul curent
nu descarcă acel formatter.

```powershell
./tools/speech/Prepare-SherpaRuntime.ps1 -Destination "$env:TEMP/atf-sherpa-new"
```

[Atlasul și lansarea](../../docs/assessment/ATF_Speech_Sherpa_Prototype.md) descriu public
API-ul partial/final și Maven/IntelliJ. Smoke-ul Kroko trece; pilotul
EdAcc rămâne roșu sub pragurile originale.
Comanda `Transcribe-Speech.ps1` rămâne pe baza Whisper; scriptul sherpa nu
instalează un nou default și nu certifică acuratețea prin simpla pregătire.

## Profilul Sherpa curent

Explicit preparation produces schema 3, ZIPFORMER2, RECOGNIZER_NATIVE and
Kroko EN 2025-08-06 with six pins and separate model-license provenance.
It loads no extra punctuation model and requires no tar in this branch.
Invalid cache is refused without network fallback. Schemas 1/2 retain their
compatible AUTO selection; historical pins/results are not rewritten.
[Contract și licență](../../docs/assessment/ATF_Speech_Sherpa_Prototype.md#prepare-explicitly).

## Holdout EN și surse reale

`Invoke-SpeechHoldout.ps1` pregătește explicit corpusul EdAcc fixat și rulează
Extent/fallback în TMP și cache Maven proprii. Fără opt-in nu descarcă nimic.
Cache-ul de WAV-uri originale este read-only; pin lipsă sau corupt refuză
fără fallback de rețea. Referințele și pragurile nu sunt parametri de relaxat.

[Comenzi și autoritate](../../docs/audio/ATF_Speech_Holdout.md#lansare-reproductibilă) ·
[YouTube, Teams și Windows](../../docs/execution/ATF_Speech_Source_Workflows.md).

Comanda Whisper și runnerul holdout copiază numai catalogul curent declarat
în reactor, cu Core consumat ca binar.

## Device command boundary

`Transcribe-Speech.ps1` remains the finite-file command. The separate explicit
Java `LiveSpeechCommand` and [device profiles](../../docs/audio/ATF_Speech_Device_Capture.md)
use the prepared sherpa model plus Windows microphone or selected render mix.
Capture does not prepare/download a model, change volume/privacy settings or
start from default tests. A packaged reusable launcher remains UX-02 work.

Use [YouTube direct preview](../../docs/execution/ATF_Speech_Source_Workflows.md#youtube-direct--preview-incremental)
for a watch URL and pinned extractor. This route produces provisional text
and does not open a capture device.

## Study EN disjunct și pachet de referințe

Prepare-SpeechStudy.ps1 pregătește numai explicit cele 84 de variante înghețate, cu build/cache TMP, FFmpeg pin-uit și cache de originale read-only. Cache lipsă/corupt nu declanșează fallback de rețea. Nu pornește ASR sau device-uri și nu aprobă referințe.

[Comenzi, autoritate și limite](../../docs/assessment/ATF_Speech_Reference_Study.md#pregătire-și-review-independent). Pachetul review păstrează surse complete, fără autoplay ori ipoteze ASR. Pregătirea verifică valorile tuturor pinurilor și copiază bytes ai autorității originale; ordinea Map per JVM nu poate crea un manifest nou.

## Host and guest diagnostic bundle

The [standalone diagnostic atlas](diagnostics/README.md) owns explicit host
VBox.log/WPR collection, scoped recovery and the metadata-only guest exporter.
It uses a unique trace instance and an external fresh output directory.
Plan-only/profile validation and controlled tests do not certify actual host
tracing, cross-machine clock alignment or microphone/loopback continuity.
