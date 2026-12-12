# Speech Lab — clipuri scurte cu subtitrări independente

## Pe scurt

Folosim replici complete din filme publice pentru probe reproductibile.
Subtitrarea este o sursă independentă de J3; nu presupunem automat că este
verbatim sau că timpii ei delimitează perfect sunetul. Colecția este
development, separată de V2 orb și de acceptanța microfonului fizic.

| Sursă | Acces la referință | Utilizare curentă |
|---|---|---|
| [Sintel, Blender, 14:48](https://www.youtube.com/watch?v=eRsGyueVLvQ) | Transcript atașat accesat în Browser MCP; [MDN](https://developer.mozilla.org/en-US/docs/Web/Media/Guides/Audio_and_video_delivery/Adding_captions_and_subtitles_to_HTML5_video) publică un fragment de două minute și WebVTT EN | Trei ferestre EN fixate înainte de inferență; video și WAV în colecție externă |
| [Lacrimi de oțel](https://www.youtube.com/watch?v=R6MlUcmOul8) | [Autorul publică subtitrări SRT](https://mango.blender.org/download/) | Candidat următor; bytes, segment și aliniere audio încă necalificate |

Doar sursele EN intră acum în calibrare; cererea RO și selectorul de limbă
sunt suspendate. Filmele fără dialog nu sunt probe pozitive de recunoaștere. Pistele automate,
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
    Quality --> Extent["Extent · RECESAT / RECEPT"]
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

[Manifestul](../../atf-test-speech/src/test/resources/captions/sintel-smoke.json)
fixează trei ferestre din fragmentul MDN: 18,400–27,200 s,
28,600–37,600 s și 38,100–61,950 s. Timpii sunt ai fișierului de două minute,
nu ai filmului YouTube integral. Nu se aplică un offset presupus între ele.
Sursa video este fixată la commit și SHA; WAV-urile sunt fixate pe FFmpeg-ul
aprobat. Modificarea binarului cere o requalificare explicită a pregătirii.

Rândul `[Test]`, comentariile NOTE și markup-ul nu sunt tratate ca vorbire.
Nu tăiem textul la 240 înainte de evaluare. Normalizarea WER rămâne NFC,
litere mici și spații; punctuația și diacriticele rămân semnificative.
Pragul development rămâne 0,20, inclusiv pentru cazurile care eșuează.

## Pauze și punctuație

Componenta păstrează gap-urile dintre cue-urile VTT drept metadate de timeline:
1300 ms în A, 300/450 ms în B și 400/1200/500/1200/2850 ms în C. Acestea nu
sunt măsurători de tăcere. RMS-ul median PCM pe ferestre de 10 ms din aceste
intervale a fost între 0,00071 și 0,00290. Muzica și timpii aproximativi ai
subtitrării împiedică transformarea valorilor într-un prag VAD.

Formatterul adaugă punct numai când textul complet nu conține deja semn de
final sau semn de continuare. Păstrează `…`, `...`, virgulă, punct și
virgulă, două puncte și liniuță finală. Nu deduce aceste semne doar din durata
unei pauze. Fiecare revizie leagă textul de poziția PCM a blocului confirmat
când workerul a publicat-o; nu este aliniere exactă pe cuvinte. Latența
procesării rămâne separată.

Un experiment cu modelul oficial Sherpa de punctuație pe A/B/C a schimbat
WER-ul strict per fragmente din 0/12, 3/17, 12/29 în 0/12, 2/17, 12/29 când a
primit segmentele endpoint. Pe transcriptul întreg deja punctuat a produs
dublări; nu este integrat. O singură reducere de eroare nu justifică runtime
suplimentar înainte de o comparație mai largă pe filme EN.

## Rulare pas cu pas

Execută dintr-un snapshot TMP conform
[procesului de build](../execution/ATF_Build_And_Execution_Safety.md). Testele implicite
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

Înainte de a atribui o omisiune capturii ori decoderului, auditează
audio–referință și ultimul cuvânt al fiecărei ferestre. Recepțiile actuale
sunt replay incremental WASM al WAV-urilor MDN; nu sunt captură din playerul
YouTube și nu dovedesc alinierea la filmul integral.
Păstrează cazurile deja eșuate și adaugă context ca probă separată, fără
alegerea ferestrei după WER. Pentru un gate YouTube, fixează exact video-ul,
excerptul EN și subtitrarea umană originală; verifică offsetul și cuvintele
auzite înainte să compari poziția reviziei observate cu cue-urile. Aceasta nu
este aliniere word-level. Comanda YouTube
Live acceptă broadcast-uri active, nu VOD-uri. Pentru al doilea film, Tears of
Steel este candidat; fixează mai întâi pista EN, drepturile, bytes și timpii.
Rezultatele și prioritățile sunt în [jurnal](../execution/ATF_Speech_Implementation_Journal.md)
și [feedback](../feedback/ATF_Speech_Interface_Feedback.md).

## Dialoguri de film, AMI și LibriSpeech

Corpusurile de dezvoltare păstrează fragmentele WAV, referințele independente și amprentele surselor. `FilmDialogueComponentSuite` acoperă selecțiile din Tears of Steel, Cosmos Laundromat, Elephants Dream, Sintel și Sprite Fright. Manifestul AMI fixează cuvintele și segmentele pentru ES2002a. `LibriSpeechComponentSuite` verifică șase fragmente de dezvoltare din referințele publice.

Pentru comparația inferenței, citește recepția externă a motorului și păstrează pragul declarat de WER. Dovada de integritate a fișierelor rămâne distinctă de verdictul acustic. [Selecții și comenzi](../execution/ATF_Speech_Testing.md)
