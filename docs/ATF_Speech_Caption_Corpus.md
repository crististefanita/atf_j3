# Speech Lab — clipuri scurte cu subtitrări independente

## Pe scurt

Folosim replici complete din filme publice pentru probe reproductibile.
Subtitrarea este o sursă independentă de J3; nu presupunem automat că este
verbatim sau că timpii ei delimitează perfect sunetul. Colecția este
development, separată de V2 orb și de acceptanța microfonului fizic.

| Sursă | Acces la referință | Utilizare curentă |
|---|---|---|
| [Sintel, Blender, 14:48](https://www.youtube.com/watch?v=eRsGyueVLvQ) | Transcript atașat accesat în Browser MCP; [MDN](https://developer.mozilla.org/en-US/docs/Web/Media/Guides/Audio_and_video_delivery/Adding_captions_and_subtitles_to_HTML5_video) publică un fragment de două minute și WebVTT EN | Trei ferestre EN fixate înainte de inferență; video și WAV în colecție externă |
| [Tears of Steel](https://www.youtube.com/watch?v=R6MlUcmOul8) | [Autorul publică subtitrări SRT](https://mango.blender.org/download/) | Candidat următor; bytes, segment și aliniere audio încă necalificate |
| [Easy Romanian 1, 4:21](https://www.youtube.com/watch?v=yhFsqUx2T-g) | Clip al canalului verificat Easy Languages; pista exportabilă nu a fost confirmată | Candidat RO, fără WER sau acceptanță inventate din traducerea EN |

Filmele fără dialog nu sunt probe pozitive de recunoaștere. Pistele automate,
traducerile și subtitrările demonstrative fără legătură cu dialogul nu sunt
oracole de calitate. Pentru RO trebuie întâi calificat un recognizer RO;
profilul Web publicat în prezent este EN.

## Ownership și pașii verificării

```mermaid
flowchart LR
    Author["Autor + subtitrare"] --> Pin["URI · SHA · timeline"]
    Pin --> Select["Cue-uri complete"]
    Pin --> Audio["Video extern → PCM fixat"]
    Audio --> Worker["Worker Web de producție"]
    Worker --> Receipt["Revizii · STOP · TXT"]
    Select --> Quality["Evaluator Java · WER strict"]
    Receipt --> Quality
    Quality --> Extent["Extent · PASS / FAIL"]
```

<details>
<summary><strong>Legendă — nivelul dovezii</strong></summary>

- Fixture-urile, selecția și auditul sunt în `atf-test-speech/src/test`.
- `CaptionTrack` este un cititor de referințe pentru teste, fără acces la model.
- Workerul, decoderul și prezentarea textului aparțin `atf-speech`.
- Harness-ul offline rulează WebAssembly real cu același worker construit; nu deschide browserul sau microfonul.
- Replay-ul accelerat nu măsoară latența acustică până la text. Timpul raportat este timpul procesării locale.
- Reporting consumă evaluarea existentă; o problemă generică de randare aparține J0.

</details>

## Colecția Sintel

[Manifestul](../atf-test-speech/src/test/resources/captions/sintel-smoke.json)
fixează trei ferestre din fragmentul MDN: 18,400–27,200 s,
28,600–37,600 s și 38,100–61,950 s. Timpii sunt ai fișierului de două minute,
nu ai filmului YouTube integral. Nu se aplică un offset presupus între ele.
Sursa video este fixată la commit și SHA; WAV-urile sunt fixate pe FFmpeg-ul
aprobat. Modificarea binarului cere o requalificare explicită a pregătirii.

Rândul `[Test]`, comentariile NOTE și markup-ul nu sunt tratate ca vorbire.
Nu tăiem textul la 240 înainte de evaluare. Normalizarea WER rămâne NFC,
litere mici și spații; punctuația și diacriticele rămân semnificative.
Pragul development rămâne 0,20, inclusiv pentru cazurile care eșuează.

## Rulare pas cu pas

Execută dintr-un snapshot TMP conform
[procesului de build](ATF_Build_And_Execution_Safety.md). Testele implicite
nu descarcă modele, nu accesează YouTube și nu pornesc microfonul.

```powershell
$colectie = 'C:/work/atf-j3-audio-collections/caption-smoke-nou'
./tools/speech/Prepare-CaptionSmoke.ps1 -Destination $colectie -MediaConfiguration 'C:/runtime/media.yaml'
node --test atf-test-speech/src/test/js/*.test.mjs
node tools/speech/Build-SpeechBrowser.mjs --output 'C:/temp/speech-site-nou'

$site = 'C:/temp/speech-site-nou'
$recepte = 'C:/temp/caption-receipts-noi'
New-Item -ItemType Directory -Path $recepte
foreach ($id in @('sintel-a', 'sintel-b', 'sintel-c')) {
    node atf-test-speech/src/test/js/offline-wasm-sanity.cjs $site "$colectie/$id.wav" "$recepte/$id"
    if ($LASTEXITCODE -ne 0) { throw "Inferență incompletă: $id" }
}
mvn -pl atf-test-speech -am -Dtest=SpeechWebComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test
mvn -pl atf-test-speech -am -Dtest=CaptionInferenceEvidenceComponentTest -Dsurefire.failIfNoSpecifiedTests=false "-Datf.speech.caption.receipts=$recepte" "-Datf.speech.caption.audio=$colectie" "-Datf.speech.caption.site=$site" test
```

Harness-ul cere Node.js 22 sau mai nou, verifică manifestul bundle-ului și
hash-urile asset-urilor înainte de inferență. Folosește suportul VM pentru
importurile workerului; Node îl semnalează ca experimental. Timeout-urile
de 30 s la pornire și 5 s per cerere sunt păstrate și controlate din firul
părinte. TXT-ul și recepția nouă rămân în directorul extern proaspăt.
Rularea explicită de calitate poate termina cu exit non-zero: FAIL rămâne FAIL.

Pentru proba acustică, redă același segment la volumul VM de 2%, apoi folosește
microfonul Web cu Start/STOP explicite. Compară captura reală, nu WAV-ul
original injectat. Nu deduce continuitate fizică doar din offseturile confirmate.

## Criteriile incrementului următor

Auditează audio–referință și ultimul cuvânt al fiecărei ferestre înainte de
a atribui orice omisiune capturii ori decoderului. Păstrează cazurile deja
eșuate și adaugă context ca probă separată, fără alegerea ferestrei după WER.
Pentru al doilea film, fixează mai întâi pista EN originală, drepturile,
bytes și timpii; abia apoi rulează modelul. Rezultatele actuale și prioritățile
sunt în [jurnal](ATF_Speech_Implementation_Journal.md) și
[feedback-ul interfeței](feedback/ATF_Speech_Interface_Feedback.md).
