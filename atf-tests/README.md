# ATF J3 — guvernanță

## Pe scurt

Guvernanța protejează catalogul celor patru module Maven, boundary-urile, corpusul,
documentația locală și folosirea assertions în testele business.
JUnit și fixture-urile rămân în test; politicile layout/Markdown/source sunt în main.

| Owner | Contract și limită |
|---|---|
| `SpeechWorkspaceGovernanceTest` | patru module, independență production/JUnit/Reporting, hash-urile perechilor fizice declarate în proveniență și documentație locală |
| `SpeechCorpusGovernanceTest` | șase WAV-uri pin-uite, proveniență, opt-in nativ și regulile de assertions directe |
| `SpeechWorkspaceInventory` | selecție relativă comună pentru extensiile binare declarate și Markdown |
| `SpeechMarkdownGovernance` | AST CommonMark/GFM, ancore locale, tabele și disclosures; diagnostic cu fișier și linie |
| `SpeechAssertionSourceRules` | import/FQ/method reference JUnit și Java assert în component/e2e/probe/support; comentariile/literalii nu sunt dependențe |
| `SpeechBuildFactsTest` | compară catalogul documentat și scope-ul Kit cu declarațiile directe Maven; probează afirmații greșite, lipsă sau duplicate |
| Kit + adaptor Speech | cel puțin o comparație evaluată în TEST BODY pentru fiecare invocare care altfel ar trece |

## Inventarul surselor și al documentației

Guard-ul factual adaptează modelul J0 `DocumentedBuildContracts` la Speech.
Verifică numai afirmațiile declarate în [arhitectură](../docs/architecture/ATF_Speech_Architecture.md).
Nu interpretează întreaga proză și nu construiește modelul Maven efectiv.

[SpeechWorkspaceInventory](src/main/java/atf/speech/governance/SpeechWorkspaceInventory.java)
deține politica J3 și reutilizează Core `AtfFileTree` neschimbat.
Dependența compile Core susține inventarul; nu mută JUnit ori rendererul în Speech.

| Cale relativă / context | Selecție |
|---|---|
| checkout-with-target/src/main/resources/foreign.bin | verificată; numele checkout-ului nu exclude surse |
| src/main/resources/target-audio/foreign.bin | verificată |
| atf-speech/src/main/resources/target/foreign.bin | verificată; nu este output-ul modulului |
| foreign-module/target/foreign.exe | verificată; modulul nu este declarat |
| target, artifacts, reports în root/modul declarat | excluse numai la rădăcinile de output declarate |
| .git, .idea, .vscode în root | metadata exclusă |

Extensiile bin/exe/dll/pyc sunt refuzate case-insensitive; politica nu detectează
universal modele redenumite. WAV-urile de fixture și perechile binare din `lib` au reguli separate.
POM-ul gol, căile ambigue și DTD/entitățile externe sunt refuzate.

## Ancore, tabele și disclosures

[CommonMark Java 0.29.0](https://github.com/commonmark/commonmark-java/tree/commonmark-parent-0.29.0)
furnizează AST și pozițiile sursă; extensia GFM furnizează nodurile tabelului.
[Jsoup 1.23.2](https://jsoup.org/news/) citește atributele HTML reale.
Dependențele aparțin guvernanței, fără modul nou sau parser în produsul Speech.

| Regulă | Verificare și contraexemplu |
|---|---|
| Ancore locale | ATX/Setext, Unicode, markup vizibil, sufixe duplicate și id/name HTML; heading-ul tipărit în cod nu repară ancora lipsă |
| Linkuri | inline/referință/imagini, percent UTF-8 și case exact; fișierul existent nu salvează fragmentul inexistent |
| Tabele | header/separator/body contigue și același număr de celule sursă; celulele ignorate/completate de GFM sunt refuzate |
| Pipe în celulă | escape explicit, inclusiv în inline code; o linie goală nu poate desprinde silențios rândul final |
| details/summary | nesting echilibrat, un summary direct și etichetă vizibilă; fără reparare automată a HTML-ului defect |
| Exemple și input | fenced/indented code și comentariile sunt opace; UTF-8 strict, maximum 1 MiB/document, fără trunchiere |

[Specificația GFM](https://github.github.com/gfm/#tables-extension-)
permite padding/discard în rândurile tabelului. Politica ATF cere cardinalitate
egală tocmai pentru a preveni pierderea tăcută a informației.
Fișierele .MD sunt incluse. Linkurile externe nu sunt accesate; cele locale
nu pot ieși din workspace. Exemplele fenced trebuie închise explicit.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Source["Inventar relativ"] -->|parsează o dată| AST["CommonMark + GFM"]
    AST -->|indexează| Anchors["Ancore + linkuri"]
    AST -->|verifică sursa| Shape["Tabele + disclosures"]
    Execution["Invocare component / E2E"] -->|evaluează| Kit["Kit · TEST BODY"]
    Anchors --> Diagnosis["Diagnostic precis"]
    Shape --> Diagnosis
    Kit -->|verdict unic| Report["JUnit + Extent"]
```

<details>
<summary><strong>Legendă — structură și comportament</strong></summary>

- AST-ul distinge documentul randat de exemple; pozițiile păstrează linia fizică.
- Inspecția source refuză dependențe directe neauditate; execuția verifică auditul real per invocare.
- Rendererul primește verdictul evaluat; nu decide dacă testul merită PASS.

</details>

## Probe și limite

Regresiile permanente verifică nominale și contraexemple: 15 pentru inventar,
ancore/HTML/UTF-8, tabele/disclosures și bypass-uri de assertions în source.
Mutațiile externe dezactivează fragmentul, cardinalitatea sau regula JUnit;
testele trebuie să eșueze prin assertions, fără erori de compilare.

Nu sunt certificate proza factuală, syntaxa/randarea Mermaid, URL-urile externe,
HTML-ul arbitrar, ancorele fișierelor non-Markdown ori execuția unor helpers dinamici.
Slug-urile acoperă stilul GitHub folosit de proiect, fără promisiunea emulării
tuturor extensiilor GitHub. Politica pipe-leading este intenționat strictă.
Auditul runtime cere minimum o comparație, nu dovedește acoperirea fiecărei
ramuri sau înregistrarea oricărei biblioteci terțe de assertions.

[Feedback rămas](../docs/feedback/ATF_Speech_Engineering_Feedback.md#speech-governance-02--un-guard-verde-trebuie-să-aibă-un-scope-precis) ·
[Jurnal](../docs/execution/ATF_Speech_Implementation_Journal.md) · [evaluare](../docs/assessment/ATF_Speech_Assessment.md).

## Host diagnostic script contracts

SpeechDiagnosticScriptsTest parses all four diagnostic scripts with Windows
PowerShell 5.1 without executing them. Functional contracts require an explicit
already allowed PowerShell executable, supplied as
`-Datf.speech.diagnostics.powershell=<absolute executable path>`. Without that
property the functional invocation is an explicit SKIP, not a fixture PASS.
No execution policy is changed. The contract runner mocks only the private
host/native boundary and tests real files, leases, receipts and bounded
helper processes; it enables no ETW or devices and reads no host VM logs.
The [tool atlas](../tools/speech/diagnostics/README.md) retains physical-host
acceptance separately. Script fixtures/oracles stay in src/test/powershell;
production tooling stays in tools/speech/diagnostics.
