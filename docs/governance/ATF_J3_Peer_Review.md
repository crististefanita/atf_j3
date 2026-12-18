# Comparația J3 și feedback constructiv

Notele folosesc o scară de la 1 la 100. Nota 80 indică o regulă executabilă cu o parte din verificare manuală. Nota 90 cere dovezi repetabile, legate de sursa lor. Nota 95 cere și verificări care resping dovezile lipsă sau incoerente. Revizia urmărește practicile de inginerie și de calificare din cele cinci proiecte.

<a id="comparison-scores"></a>
## Note pe axe

| Axă | J3 înainte → acum | J1 | J8 | J4 | ATF AI |
|---|---:|---:|---:|---:|---:|
| Responsabilitatea componentelor și contractele bibliotecilor comune | 91 → 91 | 96 | 94 | 93 | 95 |
| Selecția testelor și verdictele native | 86 → 92 | 95 | 95 | 94 | 96 |
| Modificările protejate și recepțiile originale | 77 → 89 | 96 | 95 | 95 | 91 |
| Documentația în engleză și română | 89 → 93 | 96 | 89 | 96 | 94 |
| Trasabilitatea execuției și publicării | 83 → 90 | 94 | 95 | 98 | 96 |

J3 păstrează deja PCM, referințele independente și verdictul WER la responsabilii lor. Principalul progres este verificarea executabilă a dovezilor pe care se bazează fiecare afirmație. Acceptanța pentru vorbirea în timp real și lansarea Android au un domeniu propriu. [Limitele verificărilor](../handbook/Testing.md) · [Calitatea acustică](../handbook/Quality.md)

Verificările adăugate au depistat conversia terminatoarelor de linie la checkout pe Windows pentru subtitrările Cosmos Laundromat, Elephants Dream și Sprite Fright. Atributele Git păstrează acum octeții fixați ai subtitrărilor. Testele existente verifică amprentele și dimensiunile originale. [Referința corpusului](../audio/ATF_Speech_Caption_Corpus.md)

<a id="peer-feedback"></a>
## Constatări și criterii de închidere

| Referință | Practică aplicată în J3 | Verificare pentru închidere |
|---|---|---|
| J1 | Revizuiește căile protejate în raport cu un strămoș Git explicit și arhivează verdictul. | Revizia protejată respinge lipsa unei autorizări a responsabilului și consemnează baza, commitul și verdictul. |
| J8 | Restaurează recepțiile native originale pentru controalele verificate. | Verificarea J0 compară recepția arhivată cu regula, sursa și amprentele rapoartelor. |
| J4 | Leagă edițiile comparate și afirmațiile de calificare de surse identificate exact. | Verificarea edițiilor consemnează ambele commituri și respinge diferențele dintre selecțiile executabile. |
| ATF AI | Cere rezultate valide pentru suitele selectate. | J0 citește rapoartele Surefire și respinge o suită goală, omisă, diferită sau executată din alt commit. |

- **Guvernanța J3** răspunde de reguli și căile revizuite. Jobul de documentație rulează acum verificările existente pentru workspace, corpus, aserțiunile din sursă și integritatea bibliotecilor, împreună cu verificările ediției și rutelor. Păstrează rezultatele originale. [Fluxul de documentație](../../.github/workflows/documentation.yml)
- **Responsabilii testelor J3** furnizează arhiva originală la revizuirea unui control verificat. Fluxul păstrează verdictul reviziei. Verificarea unui control activ susține admiterea modificării. [Instrucțiunile de revizie](ATF_Workspace_Test_Controls.md#test-change-review)
- **Responsabilii platformei și corpusului J3** răspund de acceptanța rămasă. Calificarea lansării cere binarul selectat, identificarea sursei și o recepție nativă. Acceptanța acustică cere referință independentă, audio complet și rezultate măsurate. [Contractul Android](../architecture/ATF_Speech_Interfaces.md#impact-android-install) · [Dovezile acustice](../handbook/Quality.md)

## Surse comparate

| Proiect | Sursa inspectată | Referință în proiect |
|---|---|---|
| J3 | `c8e95a2` și `32d857a` | Fluxul de documentație, matricea nativă și controalele testelor |
| J1 | `816d18d` | `.github/workflows/j1-documentation-editions.yml` și `.github/workflows/j1-test-change-review.yml` |
| J8 | `4dd9040` | `.github/workflows/test-change-review.yml` și `.github/workflows/code-quality.yml` |
| J4 | `ae39519` | `artifacts/README.md` și `.github/workflows/whist-documentation-editions.yml` |
| ATF AI | `c0400957` | `tools/testing/evidence.mjs` și `tools/testing/cohorts.mjs` |
