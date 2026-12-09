# ATF J3 · guvernanța workspace-ului

Politica verifică inventarul celor patru module, granițele sursă și binar, identitatea corpusului, documentația locală și aserțiunile auditate. Main deține politica inspectabilă. Test deține JUnit și contraexemplele.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Inventory["Inventar relativ"] -->|parsează| AST["CommonMark + GFM"]
    AST -->|verifică| Docs["Legături și structură"]
    Test["Componentă / E2E"] -->|evaluează| Audit["Kit CORP DE TEST"]
    Audit --> Report["JUnit + Extent"]
```

<details>
<summary><strong>Legendă — responsabilități și limite</strong></summary>

- Pozițiile sursă identifică Markdown-ul invalid cu fișier și linie.
- Analiza sursă și verificarea la execuție protejează granițe distincte ale aserțiunilor. Reporting publică rezultatul deja evaluat.

</details>

<details>
<summary><strong>Referințe — surse și probe</strong></summary>

- [Inventar](src/main/java/atf/speech/governance/SpeechWorkspaceInventory.java)
- [Inspecția Markdown](src/main/java/atf/speech/governance/documentation/SpeechMarkdownGovernance.java)

</details>

## Contracte executabile

| Proprietar | Domeniu verificat |
| --- | --- |
| `SpeechWorkspaceGovernanceTest` | Patru module sursă Maven, granițele dependențelor, hash-urile perechilor JAR/POM fizice și Markdown local. |
| `SpeechCorpusGovernanceTest` | Proveniența WAV fixate, opt-in nativ și regulile aserțiunilor directe. |
| `SpeechWorkspaceInventory` | AtfFileTree din Core cu selecție relativă la proiect. Exclude ieșirile declarate, păstrează target din surse și numele asemănătoare ieșirilor. |
| `SpeechMarkdownGovernance` | CommonMark Java 0.29.0, noduri GFM și Jsoup 1.23.2. Căi cu capitalizare exactă, fragmente UTF-8, cardinalitatea celulelor și details/summary echilibrate. |
| `SpeechAssertionSourceRules` | Import JUnit direct, apeluri calificate, referințe de metodă și assert Java în zonele de test selectate. Comentariile și literalii sunt ignorați. |
| `SpeechBuildFactsTest` | Inventarul Maven declarat și scope-ul Kit față de afirmațiile din documentație. Refuză afirmațiile lipsă, duplicate sau greșite. |
| `ProjectReferenceGovernanceTest` | Verifică referințele la producători și matricea nivelurilor de testare cu instrumentele J0. Vezi [guvernanța documentației](../docs/governance/README.md#shared-documentation-governance) pentru cerințe și comenzi. |

<a id="ancore-tabele-și-disclosures"></a>

## Citirea unui eșec

- Ancorele locale guvernate includ ATX/Setext, Unicode, sufixe duplicate și id/name HTML. Verifică UTF-8, capitalizarea exactă și existența fragmentului. Căile locale trebuie să rămână în workspace.
- Păstrează antetul, separatorul și rândurile tabelului contigue, cu același număr de celule. Escape pentru bare verticale literale. Păstrează un summary direct și vizibil în details echilibrat și închide toate fence-urile.
- Exemplele de cod și comentariile sunt opace. Parserul citește UTF-8 strict până la 1 MiB per document. Disponibilitatea URL-urilor externe și randarea Mermaid cer verificări separate.
- La execuție, o invocare de componentă sau E2E trecută are nevoie de o comparație în TEST BODY. Proba verifică prezența minimă a auditului. Evaluează acoperirea de business față de contractul selectat.

## Scripturi de diagnostic

SpeechDiagnosticScriptsTest verifică sintaxa a patru scripturi în Windows PowerShell 5.1. Probele funcționale cer un executabil permis, transmis cu `-Datf.speech.diagnostics.powershell=<absolute executable path>`. În lipsa lui, invocarea funcțională înregistrează SKIP.

Runnerul controlat simulează granița privată a hostului și probează fișiere, lease-uri, dovezi și procese auxiliare mărginite. ETW, dispozitivele fizice și logurile VM de pe host au acceptanță separată. [Atlasul instrumentelor](../tools/speech/diagnostics/README.md) · [Baza de revizie](../docs/governance/ATF_Test_Changes_Baseline.md)
