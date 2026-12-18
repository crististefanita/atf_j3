# Speech Lab — review local cu RAG și LangGraph

Review-ul răspunde cu fragmente din documentația J3 pentru întrebări despre
captură, testare, corpus și folosire. Rulează local, în Node.js 22 sau mai nou.

```mermaid
flowchart LR
    Q[Întrebare] --> R[Regăsire lexicală]
    C[Fișiere schimbate] --> I[Selectează ghid și probă]
    I --> V
    R -->|fragmente| V[Verificare SHA-256 și linii]
    R -->|fără surse| A[Dovezi insuficiente]
    V -->|identice| E[Extrase cu citări]
    V -->|modificate| F[Eroare de proveniență]
```

<details>
<summary><strong>Legendă — disponibilitatea răspunsului</strong></summary>

- Regăsirea acoperă README-ul principal, ghidul de utilizare, interfețele,
  matricea de testare, arhitectura și corpusul de dialoguri. Pentru o întrebare, returnează cel mult trei citări.
- Fiecare citare include calea, SHA-256 al fișierului și intervalul inclusiv
  al liniilor. O modificare între regăsire și verificare oprește răspunsul.
- Rezultatul conține extrase exacte. Web-ul public procesează audio în browser.
  Review-ul documentației folosește un checkout local și nu citește audio,
  transcrieri sau rapoarte din afara surselor declarate.

</details>

## Rulare în TMP

Din copia de lucru creată conform [procesului de build](../execution/ATF_Build_And_Execution_Safety.md):

```powershell
$checkout = (Get-Location).Path
$review = Join-Path $env:TEMP ("j3-review-" + [guid]::NewGuid().ToString("N"))
Copy-Item -LiteralPath (Join-Path $checkout 'tools/speech/review') -Destination $review -Recurse
Push-Location $review
npm ci --ignore-scripts
npm test
node speech-review.mjs --root $checkout --query 'microfon browser captură PCM'
Pop-Location
```

| Rezultat | Semnificație |
|---|---|
| `GROUNDED_EXCERPTS` | Sursele și extrasele au trecut verificarea. |
| `INSUFFICIENT_SOURCE` | Corpul declarat nu a furnizat o citare relevantă. |
| `REVIEW_CITATION` | Sursa s-a schimbat sau citarea nu corespunde originalului. |

Testele Node acoperă regăsirea, lipsa surselor, modificarea documentului și
falsificarea unui fragment. `SpeechReviewComponentTest` folosește trei
recepții JSON ale CLI-ului și recalculează independent hash-ul și liniile.

Pentru auditul JUnit, generează ambele recepții din același snapshot. Rulează
comenzile din rădăcina copiei TMP, păstrând variabila $review din blocul de mai sus:

```powershell
$cli = Join-Path $review 'speech-review.mjs'
$evidence = Join-Path (Get-Location).Path 'target/review-evidence'
New-Item -ItemType Directory -Force $evidence | Out-Null
node $cli --root . --query 'microfon browser captură PCM' |
    Set-Content -Encoding utf8NoBOM (Join-Path $evidence 'grounded.json')
node $cli --root . --query 'neutrino astrophysics quasar' |
    Set-Content -Encoding utf8NoBOM (Join-Path $evidence 'abstained.json')
node $cli --root . --changed atf-speech/src/main/resources/speech-web/microphone.mjs --changed android/app/src/main/AndroidManifest.xml --changed pom.xml |
    Set-Content -Encoding utf8NoBOM (Join-Path $evidence 'impact.json')
mvn -pl atf-test-speech -am '-Dtest=SpeechReviewComponentTest' `
    '-Dsurefire.failIfNoSpecifiedTests=false' `
    "-Datf.speech.review.root=$((Get-Location).Path)" `
    "-Datf.speech.review.evidence=$evidence" test
```

## Impactul unei schimbări

Rutele de impact folosesc aceleași ancore explicite în ambele ediții. Citarea consemnează titlul localizat, SHA-256 al sursei și linia exactă.

Inspirat de pilotul Chess, traseul identifică secțiunea exactă din contract
și proba care trebuie rulată. Primește căi relative la rădăcina J3.

```powershell
node $cli --root . --changed atf-speech/src/main/resources/speech-web/microphone.mjs --changed android/app/src/main/AndroidManifest.xml
```

| Câmp | Ce poate verifica revizorul |
|---|---|
| covered | Fișiere cu o regulă de selecție. |
| needsReview | Fișiere fără regulă, care cer verificare manuală. |
| citations | Titlu, cale, linie și SHA-256 ale secțiunii, plus proba selectată. |

<a id="impact-rag-checks"></a>
## Matrice de verificare

| Nivel | Control | Dovadă |
|---|---|---|
| Componentă Node | Întrebare relevantă, abținere, interval alterat, sursă schimbată | Verdict și codul refuzului. |
| Componentă Node | Schimbare Web și Android, cale fără regulă, heading repetat sau lipsă | Selecție cu citare sau blocarea răspunsului. |
| Componentă JUnit | Liniile și SHA-256 recalculate independent, selecția de impact | Aserțiuni Extent sub TEST BODY. |
| Probe pe platformă | Microfon, STOP, TXT, APK și identitatea binarului | Recepție proprie, corelată cu build-ul folosit. |

Selecția unei probe indică ce trebuie rulat. Verdictul acesteia vine din
raportul probei efective. În Extent, extinde TEST BODY și Component assertions,
verifică ultimul rând și păstrează JSON-ul brut pentru textul care depășește
previzualizarea de 240 de caractere.

[Indexul J3](../README.md) · [Testarea Speech](../execution/ATF_Speech_Testing.md)
