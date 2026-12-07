# Testare, dovezi și raportare

Alege cea mai mică probă care demonstrează comportamentul schimbat. Extinde domeniul când afirmația include un proces extern, un motor de recunoaștere, un browser sau un dispozitiv fizic.

<a id="selection"></a>

## Alegerea graniței de verificare

| Schimbare | Prima probă | Extinde când |
| --- | --- | --- |
| Regulă PCM, de configurare sau WER | Intrare unitară, rezultat așteptat explicit și caz negativ. | Afirmația traversează un proces real sau un dispozitiv. |
| Revizie Web, Stop sau Clear | Componentă Node cu evenimente parțiale și terminale injectate. | DOM-ul, tastatura sau exportul cer o probă rapidă în browser. Schimbările de permisiune sau audio cer dovezi pe platformă. |
| Transport sau ciclu de viață al procesului | Componentă sau integrare cu aserțiuni la graniță, pe starea terminală și eliberarea resurselor. | Folosește inferență reală pentru a demonstra calitatea recunoașterii. |
| Model sau configurare de recunoaștere | Mostre de dezvoltare fixate și referință pregătită independent. | E2E cere textul complet și praguri declarate. Holdout-ul rămâne separat de reglaj. |
| Captură WASAPI | Sursă controlată sau redare ritmată pentru poziție, continuitate și STOP. | Captura fizică cere dovezi pentru dispozitiv, sursă, transcript final și latență. |
| Documentație sau identitatea unei dependențe | Revizia ancorelor și grafului, guvernanță sau proveniență, după schimbare. | Rulează proba nativă afectată când schimbi o regulă executabilă. |

[Selecții detaliate de testare](../ATF_Speech_Testing.md) · [Guvernanța workspace-ului](../../atf-tests/README.md)

<a id="run"></a>

## Rularea unei probe punctuale în staging

Dintr-o copie proprie a proiectului în TMP, alocă un cache Maven pentru rulare. Comenzile de mai jos selectează un oracol WER în Java și două probe Node fără model.

<details>
<summary><strong>Comenzi — oracol WER și componente Web</strong></summary>

```powershell
$mavenCache = Join-Path $env:TEMP ('j3-maven-' + [guid]::NewGuid().ToString('N'))
mvn -B -ntp -pl atf-speech -am "-Dmaven.repo.local=$mavenCache" "-Dtest=WordErrorRateOracleTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
node --test atf-test-speech/src/test/js/browser-session.test.mjs atf-test-speech/src/test/js/pcm-worklet.test.mjs
```

</details>

Inferența nativă și captura fizică folosesc profiluri explicite și directoare de ieșire izolate. Urmează selecția pentru sursa dorită și păstrează dovada originală împreună cu configurația ei. [Politica de build și staging](Maintenance.md#staging)

<a id="evidence"></a>

## Urmărirea verdictului până la sursă

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Run["Invocare identificată"] -->|înregistrează faze| Native["Rezultatul nativ al testului"]
    Run -->|emite dovezi Speech| Obs["Observație tipizată"]
    Ref["Așteptare independentă"] -->|compară| Body["TEST BODY"]
    Obs -->|furnizează valoarea observată| Body
    Native -->|proiectează| Report["Extent"]
    Body -->|auditează| Report
```

<details>
<summary><strong>Legendă — observație, aserțiune și proiecție</strong></summary>

- Invocarea nativă păstrează rezultatul și eșecul original. O observație tipizată furnizează context pentru comparație.
- La cazurile JUnit de componentă și E2E auditate, verifică valorile așteptată și observată în zona pliabilă de aserțiuni din TEST BODY.
- Previzualizarea este limitată la 240 de caractere. Evaluatorii folosesc textul complet, iar dovezile brute rămân disponibile pentru revizie.

</details>

<details>
<summary><strong>Referințe — implementare și contracte</strong></summary>

- [Proprietarul raportării Speech](../../atf-test-speech/src/main/java/atf/speech/acceptance/reporting/README.md)
- [Contractul bibliotecii livrate](../ATF_Platform_Libraries.md)
- [Ghidul de testare și controalele](../ATF_Speech_Testing.md)

</details>

- Păstrează proba selectată, revizia, identitatea intrării și a configurației, starea terminală și diagnosticul original. Distinge replay-ul, inferența reală și intrarea de la un dispozitiv fizic.
- În Extent, inspectează HTML-ul original după închiderea raportului. Extinde TEST BODY, verifică ultima aserțiune și urmărește cauza originală când există.
- Păstrează dovezile, logurile, transcripturile integrale și rapoartele generate în directorul propriu de ieșire. Notează domeniul și referința stabilă în documentația proiectului.

Raportul operațional Extent opțional descrie o transcriere. Acceptanța acustică cere comparația separată bazată pe referință. [Decizia de calitate](Quality.md#wer) · [Baza guvernată](../ATF_Test_Changes_Baseline.md)

[Manual](../README.md) · [Prezentarea proiectului](../../README.md)
