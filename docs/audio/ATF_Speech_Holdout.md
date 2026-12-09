<a id="atf-speech--holdout-en-edacc-v1"></a>
# ATF Vorbire — holdout EN EdAcc V1

## Pe scurt

Pilotul proiectului fixează 32 de utterance-uri umane, 16 vorbitori și trei condiții: clean, white-noise 20 dB și 10 dB. Cele 96 de cazuri sunt corelate; nu reprezintă 96 de voci. CLEAN înseamnă fără zgomot sintetic adăugat; păstrează zgomotul și artefactele apelului original. Prioritatea este engleza generală, cu vorbitori non-nativi și zgomot. Prima rulare este roșie: 94/96 de clipuri depășesc pragul original 0,15. Acest rezultat blochează adoptarea profilului pentru scope-ul declarat.

[EdAcc](https://groups.inf.ed.ac.uk/edacc/) furnizează conversații naturale în apeluri virtuale, metadate lingvistice și referințe profesionale. [Distribuția Hugging Face](https://huggingface.co/datasets/edinburghcstr/edacc/tree/d9ae7bd344f0562b766ec93ee5ce8f2f9568ce66) este fixată la revizia de mai jos. Politica J3 păstrează punctuația, ezitările și etichetele referinței. Scorul nu este comparabil direct cu leaderboard-ul EdAcc.

Atribuire: Ramon Sanabria, Nikolay Bogoychev, Nina Markl, Andrea Carmantini, Ondřej Klejch și Peter Bell, EdAcc (2023). Derivatele white-noise păstrează atribuirea și licența sursei; pinurile consemnează transformarea.

## Autoritatea înghețată

| Element | Contractul V1 |
|---|---|
| Set de date/divizat | edinburghcstr/edacc / test |
| Revizie | d9ae7bd344f0562b766ec93ee5ce8f2f9568ce66 |
| Selecție SHA-256 | 614273f2a296357235236ae897a38e1e5f0339cb239246da0c9b5e2122d6652d |
| Manifest audio SHA-256 | 693ab44683da3c7c714e3270384ebe14d465c307aae938deb8306a1457c16bd2 |
| Model | Kroko EN 2025-08-06, sherpa-onnx 1.13.5, RECOGNIZER_NATIVE |
| Prag | maximum 0.15 per clip și micro-WER; fără compensarea unui clip FAIL prin agregat |
| Normalizare | EN_CASE_WHITESPACE_NFC_V1, neschimbată |
| Drepturi | CC-BY-SA 4.0, conform cardului; atribuirea și proveniența derivatelor se păstrează |
| Overlap de antrenare | necunoscut; held-out pentru proiect, fără dovadă train-disjoint față de Kroko |

[Selecția](../../atf-test-speech/src/test/resources/holdout/edacc-en-v1.json) și [pinurile](../../atf-test-speech/src/test/resources/holdout/edacc-en-v1-pins.json) rămân în test resources; audio-ul este extern. Nu se descarcă din Maven sau din teste implicite.

Selecția a precedat inferența: pool de 1.600 de rânduri, 12–40 de cuvinte originale, clasare SHA-256 deterministă în straturi fixe, două utterance-uri per vorbitor. Seed-ul este în manifest. Sunt 12 vorbitori cu L1 diferită de engleză, 11 familii L1, și patru controale English-L1; metadatele au opt female și opt male. L1 nu este o măsură individuală de competență. Nu s-a selectat audio după ascultare sau WER.

## Pregătire și evaluare

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Source["EdAcc fixat"] -->|verifică SHA| Clean["PCM integral"]
    Clean -->|seed + SNR| Noise["Condiții corelate"]
    Noise -->|verifică manifest| Native["Sherpa real"]
    Clean -->|referință umană| Evaluation["Evaluare unică"]
    Native -->|text integral| Evaluation
    Evaluation -->|S / D / I| Totals["Micro-WER exact"]
    Evaluation -->|verdict existent| Report["Audit J10"]
    Totals -->|dovezi derivate| Report
```

<details>
<summary><strong>Legendă — owneri și independență</strong></summary>

- Speech deține evaluarea pură și suma cu denominator valid; nu mediază procentele clipurilor.
- Test Speech deține selecția, oracolele, augmentarea deterministă și pinurile. FFmpeg normalizează tot fișierul, fără crop sau plafon artificial al clipului.
- Zgomotul uniform staționar folosește seed fix și gain comun pentru headroom; SNR-ul realizat după cuantizare trebuie să fie la ±0,05 dB. Gain-ul nu schimbă raportul semnal/zgomot.
- Main-ul consumerului proiectează proveniența și totalurile; summary-ul declară derivare, fără inferență nouă sau comparație de transcript inventată.
- J0 deține rendererul. Probele J3 pe J9 și J10 verifică preview-ul 240 și accesul la textul complet; acceptanța ASR rămâne separată de renderer.

</details>

`CorpusWordErrorRate` însumează S/D/I și cuvintele de referință în contoare long exacte, cu overflow refuzat. Empty-reference rămâne nedefinit; inserțiile pe tăcere sunt separate. WER pe corpus folosește suma erorilor / suma cuvintelor; condițiile și grupurile L1/populație rămân separate. `ALL` etichetează explicit variantele corelate.

## Prima rulare și limite

| Condiție | Cazuri | Cuvinte referință | S / D / I | Micro-WER |
|---|---:|---:|---|---:|
| CLEAN | 32 | 785 | 167 / 129 / 84 | 48,41% |
| WHITE_SNR20 | 32 | 785 | 176 / 130 / 84 | 49,68% |
| WHITE_SNR10 | 32 | 785 | 184 / 151 / 84 | 53,38% |
| TOATE, corelat | 96 | 2355 | 527 / 410 / 252 | 50,49% |

Toate cele 96 de intrări au ajuns la evaluare, fără ERROR/SKIP; două au trecut. Summary-ul FAIL păstrează eșecurile individuale. Prima suită avea trei componente și 97 de scenarii native/derivate: 100 total, 95 FAIL. Suita actuală adaugă două probe de cadență; repetarea acelorași intrări validează integrarea/randarea, nu constituie un al doilea holdout orb.

Cele două replay-uri ritmate fixate anterior au text raw/final și frame-uri identice cu cele accelerate. Nu certifică toate cele 96 de cazuri sau p95. La `edacc-06607`, circa 42 secunde, există mult mai mult text recunoscut decât cele 32 de cuvinte ale referinței. Alinierea temporală și scope-ul pe vorbitor cer audit uman față de sursa originală; nu atribuim întregul exces recognizerului înainte de verificare. Nu eliminăm cazul și nu îi rescriem expected-ul după ASR. WER poate depăși 100% prin inserții; nu îl limităm artificial la 1.

Setul este un pilot stratificat de apeluri adulte, cu zgomot sintetic staționar. Nu certifică muzică, copii, device-uri fizice, ore de audio, diarizare sau achiziție YouTube/Teams. Pragul rămâne neschimbat chiar când diferențele verbatim/punctuație sunt raportate diagnostic.

## Lansare reproductibilă

PowerShell 7, Java 21 și Maven sunt prerequisite existente. Pregătește explicit profilurile externe prin [tools](../../tools/speech/README.md); build-urile lansatorului au checkout și cache Maven TMP proprii. Alege corpus nou la pregătire:

```powershell
.\tools\speech\Invoke-SpeechHoldout.ps1 -PrepareCorpus -PrepareOnly `
  -MediaConfiguration C:\ATF-runtime\media.yaml `
  -CorpusDirectory C:\ATF-data\edacc-en-v1

.\tools\speech\Invoke-SpeechHoldout.ps1 `
  -SherpaConfiguration C:\ATF-runtime\sherpa.yaml `
  -CorpusDirectory C:\ATF-data\edacc-en-v1 -Renderer BOTH
```

Cu `-SourceCache C:\ATF-cache\edacc-source`, cele 32 de WAV-uri originale sunt numai citite și verificate; cache lipsă/corupt refuză fără fallback de rețea. Fără cache, pregătirea explicită reia metadata viewer, verifică revizia/textul/metadatele și bytes pin-uiți. Dacă upstream schimbă serializarea, operația refuză; nu acceptă automat hash-uri noi.

Runnerul listează căile absolute la corpus, loguri, HTML și summary; încearcă ambele renderere chiar dacă primul gate de calitate este roșu. Exit 1 rămâne obligatoriu când calitatea eșuează. IntelliJ poate lansa `SpeechHoldoutSuite` cu aceleași opt-in-uri din [consumer](../../atf-test-speech/README.md). Nu există instalare de modele sau microfon implicit.

## Regula incrementului următor

V1 a fost văzut. Pentru alegerea modelului/parametrilor folosim speakeri de development separați; apoi fixăm V2 orb înainte de inferență, după audit audio–referință independent. V1 devine regresie. Fără filtrare retrospectivă, reference repair prin ASR sau relaxarea pragurilor. [CORPUS-01](../feedback/ATF_Speech_Quality_Feedback.md#speech-corpus-01--de-la-smoke-la-acceptanță-reprezentativă) păstrează criteriile rămase.

## Audit ulterior fără rescriere V1

[Auditul STM/PCM și study-ul disjunct](../assessment/ATF_Speech_Reference_Study.md) păstrează întregul V1. Cazul 06607 este semantic neconfirmat, cu intervalul original upstream; nu este utilizat pentru alegerea parametrilor. Controlul JFK are referință separată și nu înlocuiește retrospectiv cazul. Development și V2 au alte conversații.
