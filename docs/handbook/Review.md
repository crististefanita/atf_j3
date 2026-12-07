# Revizie RAG locală cu LangGraph

CLI-ul de revizie Speech răspunde la o întrebare punctuală cu extrase exacte sau asociază fișierele schimbate cu probe documentate. Ambele intrări folosesc același graf de stare LangGraph, rulat local.

<a id="langgraph"></a>

## Graful la execuție și rezultate

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Start(["START"]) --> Retrieve["retrieve"]
    Retrieve -->|citări găsite| Verify["verify"]
    Retrieve -->|fără citări| Abstain["abstain"]
    Verify -->|sursă verificată| Publish["publish"]
    Verify -.->|eroare la nepotrivire| Invalid["REVIEW_CITATION"]
    Publish --> End(["END"])
    Abstain --> End
```

<details>
<summary><strong>Legendă — regăsire, verificare și terminare</strong></summary>

- Ambele moduri de intrare completează citările prin retrieve. Când nu există citări, execuția merge direct la abstain.
- Verify recitește octeții originali și verifică SHA-256, intervalul inclusiv de linii și extrasul.
- Săgeata punctată arată o excepție care iese din graf. Eroarea oprește publicarea.
- Publish întoarce extrase susținute de surse. Abstain întoarce un răspuns gol și păstrează câmpurile de impact dacă sunt prezente.

</details>

<details>
<summary><strong>Referințe — implementare și contracte</strong></summary>

- [Noduri și tranziții StateGraph](https://github.com/crististefanita/atf_j3/blob/68b3ca93b5e9584c6e54e4d05c172416282e55af/tools/speech/review/speech-review.mjs)
- [Surse declarate și verificarea citărilor](https://github.com/crististefanita/atf_j3/blob/68b3ca93b5e9584c6e54e4d05c172416282e55af/tools/speech/review/speech-sources.mjs)
- [Regulile de impact](https://github.com/crististefanita/atf_j3/blob/68b3ca93b5e9584c6e54e4d05c172416282e55af/tools/speech/review/speech-impact.mjs)

</details>

| Rezultat | Semnificație pentru revizie |
| --- | --- |
| `GROUNDED_EXCERPTS` | CLI-ul a verificat octeții, liniile și extrasele citate. Citește sursa și verifică independent proba propusă. |
| `INSUFFICIENT_SOURCE` | Niciun traseu nu a produs o citare. În modul pentru fișiere schimbate, verifică `needsReview` pentru revizie manuală. |
| `REVIEW_CITATION` | Sursa s-a schimbat sau citarea a eșuat la verificarea liniilor ori a extrasului. Regăsirea trebuie rulată din nou. |
| `REVIEW_ROUTE` | Un titlu asociat lipsește ori este duplicat. Reconciliază regula de selecție cu documentul ei. |

<a id="inputs"></a>

## Modurile întrebare și impact

| Intrare | Selecție | Ieșire |
| --- | --- | --- |
| `--query` | Regăsire lexicală într-un corpus Markdown declarat. Ferestrele ordonate conțin cel mult 16 linii. | Cel mult trei citări cu cale, linii inclusive, SHA-256 și text exact. |
| `--changed` | Asociere după reguli pe căi relative la repo. Fiecare regulă selectată trebuie să găsească un singur titlu exact. | Căi acoperite, căi pentru revizie manuală și citări cu probele selectate. |

Graful compilează și execută o revizie în același proces. Regăsirea folosește sursele locale declarate. CLI-ul dezactivează trasarea LangSmith. Audio-ul și transcripturile țin de procesarea Speech și rămân în afara acestui corpus.

<a id="run"></a>

## Rularea și verificarea unei dovezi

Folosește Node.js 22 sau ulterior. Rulează dintr-un checkout de staging care conține CLI-ul de revizie. Copiază CLI-ul într-un director TMP nou înainte să instalezi dependențele fixate.

<details>
<summary><strong>Comenzi — testarea grafului și selectarea dovezilor</strong></summary>

```powershell
$checkout = (Get-Location).Path
$review = Join-Path $env:TEMP ('j3-review-' + [guid]::NewGuid().ToString('N'))
Copy-Item -LiteralPath (Join-Path $checkout 'tools/speech/review') -Destination $review -Recurse
Push-Location $review
try {
    npm ci --ignore-scripts
    npm test
    node speech-review.mjs --root $checkout --query 'Sherpa WASM PCM'
    node speech-review.mjs --root $checkout --changed atf-speech/src/main/resources/speech-web/microphone.mjs --changed pom.xml
} finally {
    Pop-Location
}
```

</details>

- La un rezultat cu surse, confirmă calea relativă, intervalul inclusiv de linii, SHA-256 și extrasul față de același checkout.
- Verifică manual căile fără regulă. Proba selectată indică ce să rulezi. Rezultatul nativ stabilește dacă a trecut.
- Folosește probele de componentă Node pentru regăsire cu surse, abținere, extrase falsificate și surse modificate. Componenta JUnit recalculează independent identitatea citărilor din dovezile JSON.

[Probele de componentă ale reviziei](https://github.com/crististefanita/atf_j3/blob/68b3ca93b5e9584c6e54e4d05c172416282e55af/tools/speech/review/speech-review.test.mjs) · [Ghidul de referință și pregătirea dovezilor JUnit](https://github.com/crististefanita/atf_j3/blob/68b3ca93b5e9584c6e54e4d05c172416282e55af/docs/ATF_Speech_Rag_Review.md) · [Granițele verificării](Testing.md)

[Manual](../README.md) · [Prezentarea proiectului](../../README.md)
