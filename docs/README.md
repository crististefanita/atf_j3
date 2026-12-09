# Manualul ATF J3

Alege capitolul după decizia pe care o ai de luat. Fiecare diagramă are propria legendă și trimiteri la contractele sau implementarea care îi susțin relațiile.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Question["Întrebarea cititorului"] -->|folosire| Run["Arhitectură și operare"]
    Question -->|verificare| Evidence["Calitate și testare"]
    Question -->|schimbare| Review["Revizie și promovare"]
```

<details>
<summary><strong>Legendă — trasee de lectură</strong></summary>

- Operarea începe cu sursa audio și rezultatul dorit.
- Verificarea pornește de la afirmația pe care trebuie să o dovedească proba.
- Revizia leagă schimbarea de contract. Promovarea verifică separat starea live.

</details>

<details>
<summary><strong>Referințe — proiect și responsabilități</strong></summary>

- [Prezentarea proiectului](../README.md)
- [Reactorul Maven](../pom.xml)
- [Guvernanța J3](../atf-tests/README.md)

</details>

| Întrebare | Capitol | Ce explică |
|---|---|---|
| Unde se termină responsabilitatea fiecărui modul? | [Arhitectură](handbook/Architecture.md) | Module, formate, granițe de procese și stări terminale. |
| Cum pornesc și cum citesc rezultatul? | [Operare](handbook/Operations.md) | Fișier, microfon Web, Android, HTTP și surse live explicite. |
| Cum compar un rezultat cu adevărul de referință? | [Calitate](handbook/Quality.md) | WER, corpus, probe negative, holdout și performanță. |
| Ce probă rulez pentru o schimbare? | [Testare](handbook/Testing.md) | Selecții, acceptarea dovezilor, Extent și limitele verdictelor. |
| Cum verific citările și impactul? | [Revizie RAG](handbook/Review.md) | Graful LangGraph, regăsire, verificare și răspunsuri terminale. |
| Cum păstrez sursele și edițiile în sincron? | [Mentenanță](handbook/Maintenance.md) | Proveniență, build izolat, promovare și paritate EN/RO. |

Capitolele trimit la ghidurile de referință la locul în care sunt necesare. Jurnalul consemnează probele istorice, iar feedback-ul urmărește criteriile încă deschise. [Jurnal](execution/ATF_Speech_Implementation_Journal.md) · [Feedback](feedback/README.md)

## Catalogul README-urilor

| Domeniu | Puncte de intrare |
|---|---|
| Proiect | [README-ul proiectului](../README.md) |
| Contractele modulelor | [Speech producție](../atf-speech/README.md) · [Acceptanță](../atf-test-speech/README.md) · [Validare](../atf-validation/README.md) · [Guvernanță](../atf-tests/README.md) |
| Fluxuri audio | [Captură Windows](../atf-speech/src/main/java/atf/speech/capture/live/README.md) · [Streaming media](../atf-speech/src/main/java/atf/speech/media/streaming/README.md) · [Worker Sherpa](../atf-speech/src/main/java/atf/speech/sherpa/README.md) · [API de sesiune](../atf-speech/src/main/java/atf/speech/streaming/README.md) |
| Raportare și resurse de test | [Adaptor Reporting](../atf-test-speech/src/main/java/atf/speech/acceptance/reporting/README.md) · [Fixture-uri audio](../atf-test-speech/src/test/resources/audio/README.md) · [Referințe de subtitrare](../atf-test-speech/src/test/resources/captions/README.md) |
| Ghiduri de consum pentru biblioteci | [Consolă](../lib/README.Console.md) · [Core](../lib/README.Core.md) · [Batjocură](../lib/README.Mock.md) · [Reporting](../lib/README.Reporting.md) · [TestKit](../lib/README.TestKit.md) · [Indexul bibliotecilor](../lib/README.md) |
| Instrumente și feedback | [Feedback activ](feedback/README.md) · [Instrumente Speech](../tools/speech/README.md) · [Diagnostic host și guest](../tools/speech/diagnostics/README.md) |

## Secțiuni de referință

- [Arhitectură și contracte de interfață](architecture/README.md)
- [Evaluarea recunoașterii și a calității](assessment/README.md)
- [Audio, captură și corpusuri](audio/README.md)
- [Execuție și testare](execution/README.md)
- [Guvernanță și responsabilități pentru dovezi](governance/README.md)
- [Biblioteci comune și dovezi binare](governance/libraries/README.md)
