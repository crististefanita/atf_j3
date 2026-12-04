# Speech-to-text — decizia Java și Java + Python

## Pe scurt

**Alegerea inițială: ATF Java 21 + whisper.cpp, local, fără Python la execuție.**
Este o recomandare de integrare și distribuție pentru EN, nu o certificare a
celei mai bune acurateți. Adaptorul whisper.cpp rulează acum fișiere reale;
profilul smoke base.en + Silero VAD trece șase fișiere, inclusiv tăcere/zgomot și două derivate.

- Primul candidat: `small.en` pe CPU; `base.en` este alternativa dacă latența este prea mare.
- Model de calitate/comparație: `distil-large-v3`, după măsurarea RAM și latenței.
- Python intră numai dacă avantajul măsurat al faster-whisper justifică un runtime suplimentar.

Aceasta este alegerea inițială **pe fișiere**. Pentru cererea nouă de text în
timp real, [decizia streaming](ATF_Speech_Streaming_Decision.md) evaluează separat
Nemotron/NeMo-Speech.cpp, sherpa-onnx și alternativele. Modelul încărcat per
apel nu este o sesiune continuă, iar benchmark-urile publice nu sunt SLA J3.

## Ce înseamnă „Java”

| Variantă | Runtime efectiv | Evaluare |
|---|---|---|
| numai JVM, fără native | algoritm și modele executate integral în JVM | nu am identificat un candidat modern justificat ca alegere principală |
| Java + whisper.cpp | JVM + executabil/bibliotecă C/C++ | recomandat ca prim increment fără Python |
| Java + sherpa-onnx | JVM + JNI/ONNX Runtime + model compatibil | competitor relevant, în special pentru un viitor profil streaming |
| Java + Python | JVM + worker Python + CTranslate2 pentru faster-whisper | alternativă controlată pentru throughput sau cerințe demonstrate |

Bindings Java nu înseamnă inferență Java pură. Modelul, motorul, cuantizarea,
runtime-ul și adaptorul sunt decizii separate; schimbarea limbajului gazdă
nu îmbunătățește singură WER.

## Motoare și surse primare

### whisper.cpp

Proiectul oferă inferență C/C++ pe CPU și bindings Java; licența este MIT.
Se poate integra întâi prin proces, apoi evalua JNA/JNI dacă un beneficiu
măsurat justifică riscul de ABI și propagarea crash-urilor native în JVM.
[Sursa](https://github.com/ggml-org/whisper.cpp) și
[bindings Java](https://github.com/ggml-org/whisper.cpp/blob/master/bindings/java/README.md).

Candidatul upstream observat este [v1.9.5](https://github.com/ggml-org/whisper.cpp/releases/tag/v1.9.5).
J3 verifică acum pachetul Windows x64 CPU b5454, versiunea 1.9.5, cu hash-uri
pentru executabil, DLL-uri și model. [Pregătirea explicită](../../tools/speech/README.md)
nu certifică toate cazurile ASR; [jurnalul](../execution/ATF_Speech_Implementation_Journal.md)
păstrează limita smoke și probele de robustețe VAD rămase.

### faster-whisper

Biblioteca Python folosește CTranslate2, suportă CPU int8 și GPU, iar PyAV
include componentele FFmpeg necesare decodării. Benchmark-urile publicate sunt
dependente de model, hardware, beam și batch; nu se transferă ca SLA în J3.
[README și metodologia](https://github.com/SYSTRAN/faster-whisper).

Execuția reală începe la consumarea generatorului de segmente. Un benchmark
care cronometrează numai apelul ce întoarce generatorul este invalid.
Versiunea candidat este [1.2.1](https://github.com/SYSTRAN/faster-whisper/releases/tag/v1.2.1);
CTranslate2, PyAV și eventualele biblioteci CUDA trebuie fixate separat.

### Distil-Whisper pentru engleză

`distil-large-v3` este un model englezesc, nu un runtime Python.
Autorii documentează integrarea atât cu whisper.cpp, cât și cu faster-whisper;
alegerea lui nu impune Python. [Model card și integrări](https://huggingface.co/distil-whisper/distil-large-v3).

### sherpa-onnx și Parakeet

API-ul Java non-Android are suport documentat pentru Windows x64/arm64,
cu pachete JVM și native distincte. Dependențele exemplului sunt distribuite
prin JitPack; trebuie evaluate pinning-ul și disponibilitatea pentru build offline.
[API și distribuție](https://k2-fsa.github.io/sherpa/onnx/java-api/non-android-java.html).

Catalogul include modele Parakeet convertite în ONNX. Exportul
`parakeet-unified-en-0.6b-int8-non-streaming` suportă numai modul non-streaming;
nu se deduce streaming nativ din denumirea modelului sau dintr-un demo.
[Catalogul ownerului](https://k2-fsa.github.io/sherpa/onnx/pretrained_models/offline-transducer/nemo-transducer-models.html).

Parakeet TDT v2 este un alt candidat EN cu punctuație și timestamps.
Rezultatele de throughput din model card folosesc condiții de batch specifice
și nu stabilesc latența unei sesiuni microfon pe CPU.
[Model card NVIDIA](https://huggingface.co/nvidia/parakeet-tdt-0.6b-v2).

### Vosk

Vosk oferă API offline și bindings Java, cu modele EN mici și mari.
Este un candidat pentru resurse limitate și streaming; acuratețea pe vocabularul
nostru trebuie măsurată, nu presupusă din dimensiune.
[API](https://github.com/alphacep/vosk-api) și [catalogul modelelor/licențelor](https://alphacephei.com/vosk/models).

## Cum decidem corect

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Corpus["Corpus EN fix"] -->|rulează comparabil| Candidate["Candidați"]
    Candidate -->|măsoară| Gate["Calitate + resurse"]
    Gate -->|selectează| Choice["Motor și model"]
    Choice -->|fixează| Delivery["Versiuni + hash"]
```

<details>
<summary><strong>Legendă — alegere condiționată de dovadă</strong></summary>

- Același corpus, aceleași referințe și aceeași normalizare preced comparația.
- WER, greșelile de numere/nume și halucinațiile au prioritate față de o medie de viteză.
- Comparația de motor folosește același checkpoint; comparația de model este raportată separat.
- Pinning-ul include variantele cuantizate și proveniența conversiei, nu numai numele comercial.

</details>

| Axă | Dovada cerută |
|---|---|
| acuratețe | micro-WER, S/D/I, cazuri critice, distribuție pe zgomot/accent/lungime |
| latență | cold-start separat de warm, timp complet până la ultimul segment |
| RTF | timp de procesare / durata audio; convenția inversă RTFx este etichetată distinct |
| resurse | peak RSS al întregului arbore de procese, fire CPU, memorie nativă și VRAM dacă există |
| stabilitate | repetări, timeout, anulare, paralelism bounded, eliberarea resurselor |
| operare | offline după prefetch, hash-uri, distribuție Windows, licențe pentru cod/model/date |

Pentru viteză se folosesc același număr de fire și politici de decodare
comparabile. CLI-ul care încarcă modelul la fiecare proces nu se compară
direct cu un worker Python deja încălzit fără delimitarea costurilor.

## Când acceptăm Python

- Avantajul apare repetat pe corpusul EN fix, cu aceeași acuratețe acceptată și limite de RAM respectate.
- Protocolul și lifecycle-ul workerului au probe de crash, timeout, output trunchiat, lipsă model și cancel.
- JVM păstrează scenariile, evaluarea, auditul și raportarea; workerul face numai inferența.
- Mediul Python este izolat și blocat pe versiuni/hash-uri; testele implicite rămân fără download sau rețea.

Documentul [de testare](../execution/ATF_Speech_Testing.md) definește oracle-ul și limitele
dovezilor. [Feedback-ul engine](../feedback/ATF_Speech_Engine_Feedback.md) deține
implementarea rămasă și condiția de revizuire a acestei decizii.

## Increment sherpa implementat

[Prototipul persistent](ATF_Speech_Sherpa_Prototype.md) folosește API-ul JVM
typed și un copil JNI izolat, fără Python. Portul partial/final și formatterul
EN sunt livrate; baza pe fișiere rămâne Whisper. Profilul Kroko EN cu text
nativ trece gate-ul original, fără intervenții lexicale ori praguri relaxate. Viteza măsurată nu schimbă default-ul și nu
închide comparația pe holdout.
