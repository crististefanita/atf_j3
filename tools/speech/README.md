# ATF Speech — pregătire explicită

## Pe scurt

[Comanda audio/video](../../docs/ATF_Speech_Usage.md) salvează TXT lângă sursă,
cu JSON/Extent opționale și build izolat. Aceste scripturi pregătesc și
dependențe externe, plus un fixture sintetic.
Nu sunt legate de lifecycle-ul Maven și nu instalează software, voce sau
modele în checkout. Windows x64 CPU este profilul verificat.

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
Windows x64 CPU, cu SDK/JNI 1.13.5, Zipformer EN și formatter EN pin-uite.
`sherpa-runtime-manifest.json` fixează URL/revizie/SHA și limitele profilului.
Cache-ul opțional este numai citit și verificat; nu există overwrite ori
fallback de rețea pentru cache invalid. Manifestul distinge digestul observat
ATF al arhivei punctuation de checksum-urile publicate de upstream.

```powershell
./tools/speech/Prepare-SherpaRuntime.ps1 -Destination "$env:TEMP/atf-sherpa-new"
```

[Atlasul și lansarea](../../docs/ATF_Speech_Sherpa_Prototype.md) descriu public
API-ul partial/final, Maven/IntelliJ și gate-ul de calitate încă roșu.
Comanda `Transcribe-Speech.ps1` rămâne pe baza Whisper; scriptul sherpa nu
instalează un nou default și nu certifică acuratețea prin simpla pregătire.

## Profilul Sherpa curent

Pregătirea explicită produce schema 2, `RECOGNIZER_NATIVE`, Kroko EN 2025-08-06,
șase pinuri și proveniența licenței modelului, separată de runtime. Nu încarcă
un model suplimentar de punctuație și nu cere tar în această ramură. Cache-ul
invalid este refuzat fără fallback de rețea. Profilul vechi schema 1 rămâne
acceptat de Java; nu îi sunt rescrise pinurile sau rezultatele istorice.
[Contract și licență](../../docs/ATF_Speech_Sherpa_Prototype.md#prepare-explicitly).
