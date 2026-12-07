# Calitatea și performanța transcrierii

Acceptanța acustică compară ce a recunoscut motorul cu un text englez de referință pregătit independent. Identitatea ferestrei audio, profilul motorului și regulile de evaluare fac comparația reproductibilă.

<a id="wer"></a>

## De la referință la WER

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Audio["Fereastră audio identificată"] -->|rulează un profil fixat| Output["Ipoteză completă"]
    Reference["Referință independentă"] -->|normalizează și împarte în cuvinte| Score["Aliniere și WER"]
    Output -->|aceleași reguli de evaluare| Score
    Score -->|compară cu pragurile declarate| Result["Decizie de acceptanță"]
```

<details>
<summary><strong>Legendă — etalonul pentru măsurarea corectitudinii</strong></summary>

- Referința este pregătită independent de ipoteză. Asociază-le pe ambele cu aceeași fereastră audio înaintea alinierii.
- WER folosește secvențele normalizate complete de cuvinte. Păstrează S, D, I și numărul cuvintelor de referință alături de scor.
- Tăcerea și vorbirea fals detectată au controale distincte. Pentru o referință goală, verifică verdictul dedicat tăcerii.

</details>

<details>
<summary><strong>Referințe — implementare și contracte</strong></summary>

- [Alinierea cuvintelor](../../atf-speech/src/main/java/atf/speech/quality/WordErrorRate.java)
- [Evaluarea transcriptului](../../atf-speech/src/main/java/atf/speech/quality/TranscriptAssessment.java)
- [Corpusul de dialog](../ATF_Speech_Caption_Corpus.md)

</details>

`WER = (S + D + I) / N`, unde S înseamnă substituții, D omisiuni, I inserții, iar N numărul de cuvinte din referință. Pentru scorul agregat al corpusului, împarte totalul editărilor la totalul cuvintelor de referință. [Agregarea pe corpus](../../atf-speech/src/main/java/atf/speech/quality/CorpusWordErrorRate.java)

| Observație | Interpretare |
| --- | --- |
| Diferă punctuația sau majusculele | Verifică lizibilitatea și formatarea separat de erorile pe cuvinte normalizate. |
| Diferă subtitrarea de cuvintele rostite | Auditează sursa textului, timpii și ferestrele disputate înainte de a trage o concluzie. |
| Ieșirea finală pierde o parte vizibilă | Păstrează secvența reviziilor, textul terminal și exportul. Verifică atât ciclul sesiunii, cât și calitatea. |
| Tăcerea sau zgomotul produc cuvinte | Verifică aserțiunile de tăcere și vorbire fals detectată, cu fereastra audio declarată. |

<a id="corpus"></a>

## Corpusuri și limite ale dovezilor

| Dovadă | Domeniu | Referință |
| --- | --- | --- |
| Smoke Whisper cu VAD pe șase fișiere | Scenariile EN controlate inițiale, inclusiv vorbire, tăcere și zgomot. | [Ghidul de testare](../ATF_Speech_Testing.md) |
| Dialog public aliniat | Ferestre declarate, subtitrări sau alte referințe, excluderi, profilul motorului și WER specific rulării. | [Atlasul corpusului](../ATF_Speech_Caption_Corpus.md) |
| EdAcc V1 | Holdout-ul inițial a înregistrat 94/96 clipuri eșuate. Păstrează acele rezultate legate de profilul și protocolul lor. | [Holdout](../ATF_Speech_Holdout.md) |
| Auditul referințelor și V2 orb | Folosește auditul referințelor și reglajul ca dovezi de dezvoltare. Dovezile din V2 protejat reprezintă o etapă separată de calificare. | [Studiul referințelor](../ATF_Speech_Reference_Study.md) |

Păstrează identitatea audio și a referinței, fereastra, regula de includere, ipoteza originală, profilul și pragul când raportezi rezultate. Păstrează dovezile refuzurilor și ale ferestrelor excluse împreună cu motivul.

<a id="performance"></a>

## Compararea performanței pe lucrări echivalente

- Raportează separat pregătirea, pornirea modelului și inferența de publicarea și închiderea raportului. Timpul operațional total răspunde altei întrebări decât debitul motorului.
- Derivă durata audio din cadre. Precizează ce timp măsurat intră în factorul de timp real și împarte acel timp la durata audio.
- Pentru streaming, păstrează latența rezultatelor parțiale și finale, continuitatea și dovezile despre coadă. Debitul offline singur nu demonstrează comportamentul live.
- Păstrează comparabile audio-ul, referința, pragurile și mediul de execuție între profiluri. Evaluează separat limitele fișierelor lungi și schimbările de profil.

[Măsurare și bugete](../ATF_Speech_Performance.md) · [Evaluare](../ATF_Speech_Assessment.md) · [Feedback deschis pentru calitate](../feedback/ATF_Speech_Quality_Feedback.md)

[Manual](../README.md) · [Prezentarea proiectului](../../README.md)
