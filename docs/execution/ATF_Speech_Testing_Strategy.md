# Strategia de testare Speech Lab

Speech Lab transcrie audio în engleză. Alege proba după afirmația de
verificat și păstrează verdictul la nivelul care a produs observația.
[Ghidul de testare](ATF_Speech_Testing.md) inventariază modulele și selecțiile.

## Alege nivelul de verificare

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart TD
    Claim{"Ajung intrări controlate?"}
    Claim -->|da| Local["Unit / componentă"]
    Claim -->|frontieră reală| Boundary["Integrare locală"]
    Claim -->|motor sau platformă| Runtime{"Ce se verifică?"}
    Runtime -->|acuratețe| Replay["Reluare cu WER"]
    Runtime -->|parcurs livrat| Device["Sanity pe platformă"]
```

<details>
<summary><strong>Legendă — cât de departe ajunge dovada</strong></summary>

- Frontieră reală înseamnă, de exemplu, serverul HTTP local cu motor injectat.
  Stiva HTTP rulează; răspunsul recognizerului rămâne controlat.
- Un replay pornește dintr-un PCM identificat. Proba de platformă păstrează
  identitatea site-ului sau a APK-ului și precizează sursa audio folosită.
- WER cere text complet și o referință independentă pentru aceeași fereastră.
  Pentru un final incomplet, păstrează diagnosticul și motivul lipsei scorului.

</details>

| Nivel | Întrebarea pe care o poate închide | Dovadă |
|---|---|---|
| Unitar | Regula PCM, configurarea, punctuația sau formula WER respectă contractul? | Caz repetabil cu intrare fixă și așteptare explicită. |
| Componentă | Adaptorul sau controllerul se comportă corect, inclusiv la refuz și întrerupere? | Fixture controlat, aserțiuni Kit la componenta JUnit și verdict TAP la Node. |
| Integrare | Resursele reale comunică prin HTTP, proces sau runner? | Contractul frontierei, starea terminală și eliberarea resurselor. Motorul injectat limitează dovada la acea frontieră. |
| E2E cu motor | Fișierul sau media intră prin traseul real și produce un transcript evaluabil? | Identitatea audio, profilul motorului, textul complet, referința, S/D/I și WER. |
| Sanity de platformă | Build-ul servit sau instalat permite captură, text dinamic, STOP și TXT? | Recepție pe build-ul respectiv, cu dispozitivul sau intrarea controlată și rezultatul exact al fiecărui pas. |
| Guvernanță | Se păstrează responsabilitățile, sursele de adevăr și structura documentației? | Rezultate native pentru inventar, proveniență și reguli Markdown. Randarea Mermaid se verifică separat. |

## Potrivește schimbarea cu proba

| Schimbare | Prima verificare | Când urci un nivel |
|---|---|---|
| Sesiune Web, Stop/Clear sau text incremental | Componenta Node cu PARTIAL și terminale injectate | Smoke headless pentru DOM, tastatură și TXT. Captură reală când se schimbă audio sau permisiunile. |
| Media, resampling, cozi sau întreruperi PCM | Intrări controlate și control negativ la granița modificată | Replay ritmat pentru latență sau pierderi. Probă fizică pentru driver, QPC ori dispozitiv. |
| Model, profil sau formatare care poate schimba acuratețea | Ferestre de dezvoltare, cu transcript și referință comparabile | E2E cu motor și prag preînregistrat. Păstrează [holdout-ul](../audio/ATF_Speech_Holdout.md) separat de reglaj. |
| Audit sau proiecție Extent | Caz componentă cu PASS și cauză de eșec verificabilă | Inspectează HTML-ul original. Un defect generic al rendererului revine ownerului J0. |
| Review RAG sau documentație | Sursele și [contractul citărilor](../assessment/ATF_Speech_Rag_Review.md#matrice-de-verificare) | Recitește grafurile, selecțiile și ancorele. Rulează probele afectate de o schimbare executabilă. |

## Admite și păstrează dovezile

1. Leagă selecția, build-ul și fixture-ul de același snapshot. Pentru audio real, păstrează profilul, hash-ul și fereastra referinței.
2. Reconciliază numărul de cazuri executate, `FAIL`, `ERROR`, `SKIP` și exit code. O selecție goală, o omitere și o execuție întreruptă au dovezi distincte.
3. La componentă și E2E JUnit, deschide `TEST BODY` și zona de aserțiuni colapsabilă. Verifică expected/actual, ultimul rând și cauza originală. Preview-ul este limitat la 240 de caractere, iar evaluatorul citește textul integral.
4. Păstrează rezultatul nativ, HTML-ul Extent și recepția brută disponibilă din aceeași rulare. În jurnal consemnează verdictul și limita. În feedback păstrează criteriul care mai cere dovadă.

Pentru latență consemnează reperele măsurate, de la pornire și READY până la
PARTIAL, STOP și TXT. Pentru audio continuu separă pierderile PCM de scorul
cuvintelor. Un replay WAV în Chromium acoperă aplicația și motorul pe intrarea
controlată. Microfonul fizic și capturarea WASAPI au probe proprii.

[Rețete și suite](ATF_Speech_Testing.md) · [Dovezi de captură](../audio/ATF_Speech_Device_Capture.md) ·
[Jurnal](ATF_Speech_Implementation_Journal.md) · [Feedback](../feedback/README.md)
