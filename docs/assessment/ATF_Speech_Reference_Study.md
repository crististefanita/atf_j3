# ATF Speech — auditul referințelor și study EN disjunct

## Pe scurt

V1 rămâne regresia înghețată: 94/96 de comparații stricte FAIL. Auditul nou
reproduce exact rezultatele și verifică transportul tuturor celor 96 de intrări.
Toate cele 32 de referințe au corespondent unic în STM, segments și utt2spk
originale. Aceasta este verificare structurală, fără atestare de ascultare umană.
Nu dovedește că fiecare interval este transcris semantic complet upstream.

Development și V2 au alte conversații decât V1 și nu au conversații comune
între ele. Niciun model nu a primit V2 în acest increment. Nu există un candidat
acceptat pentru engleză conversațională generală; pragul rămâne 0,15.

## Autoritate și limitele auditului V1

[Distribuția originală EdAcc](https://doi.org/10.7488/ds/7914) publică separat
înregistrările, textul, intervalele și speaker bindings. Am extras numai
metadatele test din primii 8 MiB ai arhivei, printr-o cerere HTTP Range,
fără descărcarea arhivei de aproximativ 5,5 GiB. Hash-urile sunt fixate în
[autoritatea locală](../../atf-test-speech/src/test/resources/study/edacc-original-authority.json).

| Nivel verificat | Rezultat | Ce nu certifică |
|---|---|---|
| Text + difuzor + interval original | 32/32 corespondente unice; NFC/case numai pentru identitate | inteligibilitate, scope acustic sau corectitudinea fiecărei adnotări |
| Durată PCM | fiecare interval corespunde în limita unui sample resamplat | existența tuturor cuvintelor în sursă |
| Receipt nativ arhivat | 96/96 WAV payload → PCM native, hashes, sample counts, transcripturi și WER reproduse | inferență nouă sau stabilitate repetată |
| Verdict strict V1 | 94 FAIL păstrate; două PASS originale | separarea automată a tuturor erorilor de oracle de cele ASR |

La edacc-06607, STM original declară tot 1181,95–1223,87 s și aceeași referință
de 32 de cuvinte. Suspiciunea nu este explicată de o altă durată introdusă
de J3. Ascultarea independentă a întregului interval și scope-ul interlocutorilor
rămân deschise. Nu îl eliminăm, nu tăiem audio-ul și nu rescriem expected-ul
după o ipoteză ASR. Inserțiile pot produce WER peste 100%.

[Protocolul upstream](https://datashare.ed.ac.uk/server/api/core/bitstreams/23371402-f1d6-46f3-b5d8-9104f207f83a/content)
are reguli proprii pentru sunete, ezitări și suprapuneri. J3 păstrează politica
strictă existentă, inclusiv tokenurile referinței; rezultatele nu sunt un
scor oficial EdAcc. Diferența nu justifică schimbarea pragului sau ascunderea
tokenurilor în gate. Nu confundăm metadatele L1 cu nivelul individual de engleză.

## Selecția preregistrată

[Planul](../../atf-test-speech/src/test/resources/study/edacc-study-v2.json) și
[pinurile](../../atf-test-speech/src/test/resources/study/edacc-study-v2-pins.json)
sunt în test resources; cele 84 de WAV-uri sunt externe. Selecția s-a făcut
din 5.900 de rânduri metadata disponibile, înainte de audio/inferență nouă,
prin SHA-ranking în rosterul declarat, cu 12–40 cuvinte per sursă.

| Partiție | Surse | Vorbitori | Conversații | Condiții corelate |
|---|---:|---:|---:|---:|
| DEVELOPMENT | 16 | 8 | 4 | 48 |
| BLIND_V2 | 12 | 12 | 6 | 36 |

V2 are nouă voci cu L1 non-English și trei English-L1, șase familii L1
non-English, cinci female și șapte male în metadata. Este un pilot mic de
conversații adulte, nu estimare populațională. Development și V2 folosesc
submulțimi disjuncte ale split-ului EdAcc test; nu sunt redenumite ca split-ul
upstream validation. Overlap-ul de antrenare al modelului rămâne necunoscut.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8}}}%%
flowchart LR
    Original["STM + difuzor + interval"] --> Audit["Audit structural"]
    Audit --> V1["V1 păstrat integral"]
    Dev["Development disjunct"] --> Decision["Candidat fixat"]
    Review["Examinare acustică independentă"] --> Gate["Gate V2"]
    Decision --> Gate
    Gate -->|doar după release| Blind["V2 / o evaluare nouă"]
```

<details>
<summary><strong>Legendă — independență și niveluri de dovadă</strong></summary>

- Conversația, inclusiv celălalt interlocutor și părțile P0/P1/P2, este unitatea
  de izolare. Verificarea unui speaker ID diferit nu este suficientă.
- Oracolele, selecția, augmentarea, gate-ul blind și adaptorii JUnit sunt în test.
  Main-ul consumerului deține numai proiecția și coverage-ul raportului.
- Review-ul nu afișează ipoteze ASR. Un template UNREVIEWED nu constituie aprobare.
- Candidate/review release leagă selection, pins, profilul efectiv și evidence
  development prin hash. Gate-ul verifică binding-ul; nu poate atesta singur
  că un om a ascultat sau că modelul este bun.
- Un V2 deschis devine set văzut. Alt tuning cere development și o versiune
  blind ulterioară, fără rescriere retrospectivă a acestui plan.

</details>

## Experimentul EOF pe development

Encoderul Kroko pin-uit declară decode_chunk_len=128 și T=141. Profilul folosit
avea EOF 12.800 sample-uri. Au fost preregistrate trei valori, cu aceleași
modele, audio, referințe, threads, decodare și deadline-uri. A treia valoare a
fost corectată la maximumul configurabil existent, 32.000, înainte de inferență;
amendamentul și primul manifest sunt păstrate în jurnalul extern.

| EOF | Evaluări complete | Micro-WER strict | Interpretare |
|---|---:|---:|---|
| 0,8 s / 12.800 | 48/48 | 45,64% | 48 calitate FAIL; summary FAIL suplimentar |
| 1,6 s / 25.600 | 48/48 | 45,80% | 48 quality FAIL; mai multe cuvinte nu înseamnă mai puține erori |
| 2,0 s / 32.000 | 22/48 | neeligibil pentru comparația completă | exchange deadline, apoi owner invalidat; 26 evaluări lipsă |

Ipoteza geometrică nu este o remediere de calitate demonstrată. Nu promovăm
padding-ul de 1,6 s și nu selectăm varianta de 2 s după rata parțială. Nu există
retry automat, creștere de timeout, model nou sau Python introdus din acest
experiment. Următorul candidat trebuie comparat pe development, cu oracole
auditate, completitudine și resurse declarate, înainte de consumarea V2.

Controlul independent `jfk-en` folosește sursa și referința pin-uite existente,
prag strict 0,15 și un assertion separat pentru ultimul token. Prima selecție
are 3/3 PASS în fiecare renderer; reverificarea reconciliată Extent are două
PASS și un startup TIMEOUT, fără evaluare acustică pentru acel apel. Nu este un fragment
selectat din EdAcc după scor și nu dovedește acceptanță conversațională.
Nu blocăm dezvoltarea pe o atestare a utilizatorului pentru cazul incert.

## Coverage și rapoarte

`SpeechCorpusCoverage` aparține main-ului Test Speech. Expected/evaluated/missing
sunt separate de WER și de verdict. Un sumar parțial arată INCOMPLETE; suma
trebuie să corespundă numărului evaluat. Callerul legacy fără expected primește
UNKNOWN, fără completitudine inventată. V1 și study folosesc overload-ul typed.
JSON-ul integral și panourile pe condiție rămân distincte de preview-ul 240.
`corpus-summary.json` păstrează formatul de grupuri existent; completitudinea
typed este în câmpurile raportului și în `acceptance-observation.json`.
„Complete corpus summary” desemnează payload-ul integral, inclusiv când
evaluarea este INCOMPLETE; verdictul și cele 26 de lipsuri rămân explicite.

`SpeechReferenceAuditComponentTest` are trei scenarii și compară dovezile native
arhivate cu autoritatea originală; PASS-ul înseamnă reconciliere, nu calitate
acustică. Atașează copia inventarului efectiv citit, cu toate referințele și
ipotezele integrale, plus selecția/pinurile V1. `recordSupportingArtifact` din
adaptorul consumerului leagă URI/SHA fără să inventeze rezultat sau verdict ASR;
J0 aplică în continuare politica de randare/embedding. Astfel preview-ul 240
al unei comparații nu este singura dovadă disponibilă.
`SpeechStudyContractComponentTest` verifică cele două matrici fără ASR.
`SpeechStudyAuditSuite` le agregă în cinci scenarii. `SpeechStudyE2eTest` execută
inferență numai cu opt-in, iar `SpeechStudySuite` compune componenta și E2E.
Orice clip și micro-WER rămân la maximum 0,15; comparările sunt colapsabile.

## Pregătire și review independent

```powershell
.\tools\speech\Prepare-SpeechStudy.ps1 `
  -Destination C:\ATF-data\edacc-study-v2 `
  -MediaConfiguration C:\ATF-runtime\media.yaml `
  -SourceCache C:\ATF-cache\study-source `
  -ReviewDirectory C:\ATF-review\v2
```

Cache-ul opțional conține cele 28 de originale ca id.wav și este numai citit.
Un fișier lipsă/corupt refuză înainte de build; nu produce fallback de rețea.
Fără cache, pregătirea explicită verifică rândul/revizia și hashes. Rate limiting
oprește operația; nu lansează polling continuu. Modelele și device-urile nu sunt
pornite. Build-ul și repository-ul Maven au TMP propriu, șapte module + Core binar.

Pachetul review copiază sursele complete și afișează audio, referință, interval
și hash, fără autoplay sau ipoteze ASR. `review-template.json` are reviewer gol,
independentFromAsr=false și toate verdicturile UNREVIEWED. Ascultarea și orice
APPROVED_EXACT sunt atestări explicite ale evaluatorului. Orice anomalie păstrează
V2 închis; corectarea datelor cere o versiune nouă.

Pentru V1, entry point-ul test-only `StudyReviewPackage` acceptă suplimentar
argumentele V1 și directorul original STM/segments/utt2spk. Nu este comanda
operațională de transcriere și nu modifică V1.

## Rulare explicită din stage

Folosește `-Dtest=SpeechStudyAuditSuite`, cu atf.speech.study=true,
atf.speech.study.directory, atf.speech.reference.audit=true,
atf.speech.reference.original, atf.speech.reference.saved și
atf.speech.holdout.directory pentru auditul celor cinci scenarii fără ASR.
Rendererul și directorul extern se aleg prin proprietățile Speech existente.

E2E cere suplimentar atf.speech.sherpa=true, profilul sherpa pin-uit,
atf.speech.study.partition=DEVELOPMENT și un candidate ID explicit din plan.
BLIND_V2 cere întâi candidate.release și reference.review; lipsa sau drift-ul
lor refuză înaintea creării engine-ului. Rularea implicită nu descarcă audio,
nu execută V2 și nu pornește microfonul.

Numele complete ale proprietăților V2 sunt
`atf.speech.study.candidate.release` și `atf.speech.study.reference.review`.
Controlul JFK se selectează separat cu `-Dtest=SpeechReferenceControlComponentTest`,
`atf.speech.sherpa=true`, `atf.speech.reference.control=true` și
`atf.speech.reference.control.profiles`, directorul celor trei profiluri
`sherpa-BASELINE.yaml`, `sherpa-WINDOW_COVERED.yaml`, `sherpa-MAXIMUM_SUPPORTED.yaml`.
Aceste profiluri externe păstrează aceleași șase hashes și bugete; diferă numai EOF.

## Checkpoint verificat și limite

| Probă | Rezultat demonstrat | Scope |
|---|---|---|
| Gate tehnic final | 93 PASS: 26 unitare + 67 guvernanță | fără ASR sau device implicit |
| Audit suite final | 5 PASS în fiecare renderer | 96 receipt-uri V1, 84 variante study; zero inferențe V2 |
| Control JFK inițial | 3 PASS în fiecare renderer | prag 0,15 și final independent |
| Control JFK reconciliat | Extent: 2 PASS + 1 EROARE la pornire; alternativă: 3 PASS | startup-ul rămâne instabil; fără retry ascuns |
| Asistați la dezvoltarea E2E | 1 quality FAIL în fiecare renderer, WER 35% | 105.760 sample-uri livrate, zero ERROR/SKIP/container failure |
| Pregătire portabilă | 84 variante, manifest byte-identic; trei refuzuri preflight | fără ASR, crop, overwrite sau fallback de rețea |

Încercarea completă implicită a oprit în `NativeProcessTest` cu patru FAIL
și un ERROR; clasa nemodificată a trecut separat 14/14. Gate-ul tehnic final
este o selecție explicită, nu un reactor complet declarat verde. Aceste
diferențe și startup-ul Sherpa au criterii în [feedback-ul engine](../feedback/ATF_Speech_Engine_Feedback.md#checkpoint-proces--rezultat-complet-și-rezultat-izolat).
Rulările/repetările se suprapun; numerele din tabel nu sunt însumate ca acoperire unică.

[Feedback rămas](../feedback/ATF_Speech_Quality_Feedback.md) ·
[V1 și rezultatele originale](../audio/ATF_Speech_Holdout.md) ·
[Jurnal](../execution/ATF_Speech_Implementation_Journal.md).
