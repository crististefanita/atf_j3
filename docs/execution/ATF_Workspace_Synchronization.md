# ATF J3 — reutilizare selectivă

[Owner, feedback și sincronizare](../../lib/README.md) descrie contractul celor cinci biblioteci; această pagină păstrează protocolul workspace-urilor.

## Pe scurt

J0 este referința curentă pentru platforma comună și implementarea Reporting.
J2 este exemplul de consumer fără UI și sursa perechii binare deja distribuite.
J3 are domeniu speech și propriul catalog; Eventuate și Setup nu sunt copiate.

| Intrare | Ce preluăm | Ce păstrăm separat |
|---|---|---|
| J0 | surse și teste Kit/Mock/Validation/Console; Core binar | source Reporting, harness-ul său și consumerii web |
| J2 | structură de consumer binar și modelul de compoziție a auditului | broker, Kafka, Eventuate, Docker și acceptanța lor |
| JAR Reporting | perechea J20 din `lib`, cu istoricul J6/J7 păstrat | acceptanța J3 și orice viitoare versiune |
| J3 | port speech, evaluator, acceptanță și feedback | corpus, modele și output-uri runtime |

Corpusul operațional rămâne extern; fixture-urile mici de component/E2E sunt
versionate exclusiv în source-set-ul de test, cu manifest și proveniență.
Jurnalul este în [ATF_Speech_Implementation_Journal.md](ATF_Speech_Implementation_Journal.md).

## Proveniență

`bootstrap-provenance.json` înregistrează commit-ul și hash-urile efective
ale surselor comune copiate, inclusiv starea dirty. README-urile locale sunt
adaptate domeniului; nu reproduc contractele Shop/AutoEx sau backlog-ul J2.

`library-provenance.json` descrie Core și Reporting curente și păstrează obiectele originale J6/J7 în `history`, fără rescrierea datelor istorice.
Câmpurile sale de build și acceptanță nu sunt redenumite ca și cum J6 ar fi
fost construit acum în J0 ori verificat deja în J3.

## Increment viitor

1. Recitește J3 live și ownerul J0 afectat; capturează diferențele înaintea oricărei scrieri.
2. Creează staging TMP propriu și validează pe JAR-ul fizic ales.
3. Repară comportamentul la owner și păstrează proba permanentă acolo.
4. Reconcilează hash-urile și promovează selectiv, cu manifest; fără propagarea POM-ului ori Git-ului unui alt deployment.
5. Actualizează documentația J3 numai cu dovada propriului consumer.

O modificare exclusivă de documentație nu justifică o versiune Reporting nouă.
Un defect generic de reporting identificat în J3 se ridică în feedback-ul
J0; adaptorul și testele speech rămân în J3.

## Retragerea Core sursă

- Comparația Java/POM/native între J0 și J3 este identică înaintea migrării.
- J3 păstrează cinci module; Core și Reporting sunt aceiași bytes ca în J1/J2/J4, direct în lib.
- Folderul Core anterior se arhivează recuperabil în TMP.
- Bootstrap-ul inițial rămâne istoric în bootstrap-provenance.json; noua proveniență binară este în coreLibrary, fără rescrierea importului original.

<a id="current-navigation-library"></a>
## Biblioteca de navigare curentă

[proveniența actuală a bibliotecii](../../library-provenance.json) separă binarul livrat, verificările
locale PCM/component și execuția acoustic/device. Perechea plată Core și sfera de vorbire a acestei casete
sunt păstrate.

<a id="release-evidence-retention"></a>
## Eliberați păstrarea dovezilor

- Fișierele README ale proiectului, atlasele și `docs` descriu contractele curente și proprietatea; nu acumulează note de verificare per-release Reporting.
- Păstrați numai `ATF_Reporting_Verification.md` pentru actualul Reporting JAR în etapa de ambalare a producătorului, alături de publicația efectivă POM. Construcțiile, jurnalele și dovezile HTML rămân în TMP deținut.
- Consumatorul `library-provenance.json` înregistrează coordonatele curente, hashurile, locația originală `buildStage` și `currentAcceptance.evidence`. Consumerul `lib` păstrează cele mai recente perechi Core, Reporting, Console, Mock și Test Kit JAR/POM plus README dedicat; acolo nu sunt stocate note de lansare.
- Notele înlocuite sunt retrase după ce contractele lor durabile au fost reconciliate. Faptele istorice build/test și căile dovezilor originale rămân proveniența, marcate în mod explicit ca fiind retrase; nu sunt ținte actuale ale documentelor sau o nouă acceptare.

`artifacts/` păstrează README-ul cu politica de retenție. Rapoartele generate și diagnosticele brute rămân în TMP-ul propriu sau în artefactele execuției CI. Notează în jurnal selecția, rezultatul și hashul. Păstrează probele deterministe la nivel unitar când acesta acoperă întregul contract. Buildul Android folosește Gradle Wrapper și traseul de revizie RAG. Versiunea Android preview păstrează împreună APK-ul semnat și suma de control. [Rezultatul calificării](ATF_Speech_Implementation_Journal.md#qualification-and-retention)

Nota actuală este păstrată cu pachetul J20; coordonatele sale și hashurile JAR/POM trebuie să se potrivească cu perechea distribuită. Numai întreținerea documentației nu reconstruiește o bibliotecă și nici nu repetă testele înregistrate.
