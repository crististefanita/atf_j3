# Guvernanță și responsabilități pentru dovezi

| Ghid | Ce explică |
|---|---|
| [Controale de schimbare](ATF_Test_Changes_Baseline.md) | Consemnează schimbările de teste protejate și dovezile lor. |
| [Guvernanța workspace-ului J3](../../atf-tests/README.md) | Reguli executabile pentru responsabilități, documentație, corpus și audit. |
| [Guvernanța corpusului și fixture-urilor](../../atf-tests/src/test/java/atf/speech/governance/SpeechCorpusGovernanceTest.java) | Verifică inventarul sursei, octeții fixați și opt-in-ul nativ. |
| [Afirmații documentate despre build](../../atf-tests/src/test/java/atf/speech/governance/SpeechBuildFactsTest.java) | Verifică inventarul de module și scope-ul dependențelor față de Maven. |
| [Verificări comune de documentație](../../atf-tests/src/test/java/atf/speech/governance/ProjectReferenceGovernanceTest.java) | Verifică referințele la producători și matricea nivelurilor de testare cu instrumentele J0. |

[Indexul documentației](../README.md)

## Edițiile documentației

Folosește engleza pe `main` și româna pe `main_RO` în proză, titluri, tabele, etichete de diagrame și rezumatele secțiunilor pliabile. Păstrează aceleași afirmații, selecții de teste și referințe în ambele ediții. Păstrează exemplele de cod, identificatorii tehnici și ancorele publicate.

Înainte de publicare, compară inventarul Markdown și rulează [verificările de guvernanță Markdown](../execution/ATF_Speech_Testing.md#componente-și-lansare-individuală) în fiecare ediție. Citește legăturile, diagramele, tabelele și secțiunile pliabile din paginile afectate.

<a id="shared-documentation-governance"></a>
## Reutilizarea guvernanței documentației din J0

J0 întreține regulile editoriale în `docs/practices/README_Atf_DocumentationBestPractices.md`. Începe fiecare ghid cu domeniul, responsabilul și metoda de verificare. Prezintă o singură idee în fiecare diagramă, cu legenda și legăturile către surse în apropiere. Păstrează contractele stabile în ghidurile responsabile, dovezile datate în jurnalul de implementare și criteriile deschise în feedbackul activ.

J3 folosește [pachetul fixat de instrumente J0](../../config/atf-documentation-tools.json) și un [profil propriu cu probe Maven](../../config/atf-native-test-matrix.json). Instrumentele verifică referințele la producători pe baza provenienței locale și compară matricea cu declarațiile Maven și JDK. J3 răspunde de legăturile locale, ancore, afirmațiile despre compilare și alegerea probelor.

Rulează dintr-o copie izolată, cu JDK 21 și versiunea Node cerută de descriptor:

```powershell
$descriptor = Get-Content -Raw config/atf-documentation-tools.json | ConvertFrom-Json
node $descriptor.loader project-documents . atf_j3 crististefanita
node $descriptor.loader test-matrix .
```

Comenzile inspectează sursele și documentația. Consemnează acceptanța la execuție cu dovada ei nativă.
