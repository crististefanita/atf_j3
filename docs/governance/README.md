# Guvernanță și responsabilități pentru dovezi

| Ghid | Ce explică |
|---|---|
| [Controale de schimbare](ATF_Test_Changes_Baseline.md) | Consemnează schimbările de teste protejate și dovezile lor. |
| [Guvernanța workspace-ului J3](../../atf-tests/README.md) | Reguli executabile pentru responsabilități, documentație, corpus și audit. |
| [Guvernanța corpusului și fixture-urilor](../../atf-tests/src/test/java/atf/speech/governance/SpeechCorpusGovernanceTest.java) | Verifică inventarul sursei, octeții fixați și opt-in-ul nativ. |
| [Afirmații documentate despre build](../../atf-tests/src/test/java/atf/speech/governance/SpeechBuildFactsTest.java) | Verifică inventarul de module și scope-ul dependențelor față de Maven. |
| [Verificări comune de documentație](../../atf-tests/src/test/java/atf/speech/governance/ProjectReferenceGovernanceTest.java) | Verifică referințele la producători și matricea nivelurilor de testare cu instrumentele J0. |
| [Comparația proiectelor](ATF_J3_Peer_Review.md) | Note, constatări și criterii de închidere din J1, J8, J4 și ATF AI. |

[Indexul documentației](../README.md)

## Edițiile documentației

Folosește engleza pe `main` și româna pe `main_RO` în proză, titluri, tabele, etichete de diagrame și rezumatele secțiunilor pliabile. Păstrează aceleași afirmații, selecții de teste și referințe în ambele ediții. Păstrează exemplele de cod, identificatorii tehnici și ancorele publicate.

Înainte de publicare, compară inventarul Markdown și rulează [verificările de guvernanță Markdown](../execution/ATF_Speech_Testing.md#componente-și-lansare-individuală) în fiecare ediție. Citește legăturile, diagramele, tabelele și secțiunile pliabile din paginile afectate.

### Verificarea automată a limbii și a legăturilor

[Fluxul pentru documentație](../../.github/workflows/documentation.yml) verifică fișierele Markdown urmărite de Git la fiecare push și pull request. Ramura țintă stabilește limba, engleză pe `main` sau română pe `main_RO`. Verificarea indică fișierul și linia pentru problemele din proză, titluri, etichete de legături, tabele, rezumate pliabile și etichetele Mermaid recunoscute. Verifică și căile relative și ancorele locale, inclusiv pentru legăturile prin referință și imagini. Adresele externe sunt tratate ca referințe, fără accesarea lor. Detectarea limbii semnalează regresiile probabile și completează revizia editorială.

Exemplele executabile rămân literale. În [ghidul RAG](../assessment/ATF_Speech_Rag_Review.md), intrările fixate pentru `--query`, `microfon browser captură PCM` și `neutrino astrophysics quasar`, pot apărea în oricare ediție. Proza și legăturile din jurul lor sunt verificate normal.

Verificarea folosește [artefactul J0 Governance Kit g19](../../config/atf-governance-tools/atf-governance-kit-1.0.0-g19.jar) din commitul `98b18ad0baa03785e233be0db5d03f09b71d9ddd` al proiectului `atf_j0`, cu [SHA-256 fixat](../../config/atf-governance-tools/atf-governance-kit-1.0.0-g19.jar.sha256). Pentru rulare fără rețea, folosește Java 21 și transmite ramura țintă ca ultim argument.

<details>
<summary><strong>Verifică limba și legăturile documentației</strong></summary>

```powershell
java '-Dfile.encoding=UTF-8' -cp config/atf-governance-tools/atf-governance-kit-1.0.0-g19.jar tools/governance/CheckDocumentationEdition.java . main_RO
```

</details>

Rularea din Actions consemnează commitul verificat și păstrează rapoartele JUnit Surefire, raportul Node TAP, citările RAG în JSON și sumele lor SHA-256. La publicare, consemnează commiturile celor două ramuri și compară căile Markdown urmărite de Git și selecțiile executabile. J0 verifică suita nativă, verdictul și commitul sursă din fiecare raport Surefire. Aceste rapoarte dovedesc verificarea documentației și a rutelor. Dovezile acustice au recepții proprii.

<a id="shared-documentation-governance"></a>
## Reutilizarea guvernanței documentației din J0

J0 întreține regulile editoriale în `docs/practices/README_Atf_DocumentationBestPractices.md`. Începe fiecare ghid cu domeniul, responsabilul și metoda de verificare. Prezintă o singură idee în fiecare diagramă, cu legenda și legăturile către surse în apropiere. Păstrează contractele stabile în ghidurile responsabile, dovezile datate în jurnalul de implementare și criteriile deschise în feedbackul activ.

J3 folosește [pachetul fixat de instrumente J0](../../config/atf-documentation-tools.json) și un [profil propriu cu probe Maven](../../config/atf-native-test-matrix.json). Instrumentele verifică referințele la producători pe baza provenienței locale și compară matricea cu declarațiile Maven și JDK. J3 răspunde de regulile edițiilor, afirmațiile despre compilare și alegerea probelor.

Rulează dintr-o copie izolată, cu JDK 21 și versiunea Node cerută de descriptor:

<details>
<summary><strong>Rulează verificările documentației și ale matricei de teste</strong></summary>

```powershell
$descriptor = Get-Content -Raw config/atf-documentation-tools.json | ConvertFrom-Json
node $descriptor.loader project-documents . atf_j3 crististefanita
node $descriptor.loader test-matrix .
```

</details>

Comenzile inspectează sursele și documentația. Consemnează acceptanța la execuție cu dovada ei nativă.

Selecția Maven de guvernanță a workspace-ului verifică pragul de opt intrări în documentație și în pachetele Java din `src/main/java` și `src/test/java` în cele patru module Maven.

[Controalele executabile pentru schimbările de teste](ATF_Workspace_Test_Controls.md) leagă căile exacte de baza Git revizuită.
