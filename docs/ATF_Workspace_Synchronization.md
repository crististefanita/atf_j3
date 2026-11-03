# ATF J3 — reutilizare selectivă

## Pe scurt

J0 este referința curentă pentru platforma comună și implementarea Reporting.
J2 este exemplul de consumer fără UI și sursa perechii binare deja distribuite.
J3 are domeniu speech și propriul catalog; Eventuate și Setup nu sunt copiate.

| Intrare | Ce preluăm | Ce păstrăm separat |
|---|---|---|
| J0 | surse și teste Kit/Mock/Validation/Console; Core C3 binar | source Reporting, harness-ul său și consumerii web |
| J2 | structură de consumer binar și modelul de compoziție a auditului | broker, Kafka, Eventuate, Docker și acceptanța lor |
| JAR Reporting | perechea J18 din `lib`, cu istoricul J6/J7 păstrat | acceptanța J3 și orice viitoare versiune |
| J3 | port speech, evaluator, acceptanță și feedback | corpus, modele și output-uri runtime |

Corpusul operațional rămâne extern; fixture-urile mici de component/E2E sunt
versionate exclusiv în source-set-ul de test, cu manifest și proveniență.
Jurnalul este în [ATF_Speech_Implementation_Journal.md](ATF_Speech_Implementation_Journal.md).

## Proveniență

`bootstrap-provenance.json` înregistrează commit-ul și hash-urile efective
ale surselor comune copiate, inclusiv starea dirty. README-urile locale sunt
adaptate domeniului; nu reproduc contractele Shop/AutoEx sau backlog-ul J2.

`library-provenance.json` descrie Core C3 și Reporting J18 curente și păstrează obiectele originale J6/J7 în `history`, fără rescrierea datelor istorice.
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
- J3 păstrează șapte module; Core C3 și Reporting J18 sunt aceiași bytes ca în J1/J2, direct în lib.
- Folderul Core anterior se arhivează recuperabil în TMP.
- Bootstrap-ul inițial rămâne istoric în bootstrap-provenance.json; noua proveniență binară este în coreLibrary, fără rescrierea importului original.

## Current navigation library

[J18 acceptance](ATF_Reporting_J18_Verification.md) separates the delivered
binary, local PCM/component checks and acoustic/device execution. The flat
Core C3 pair and this checkout's speech scope are preserved.
