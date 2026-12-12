# ATF Core — distribuție și consum binar

## Pe scurt

J0 păstrează implementarea și toate testele native Core. J1–J5 consumă
aceeași bibliotecă `atf.api:atf-core`, cu versiunea declarată în POM-ul consumerului, fără modul sursă ori teste
native copiate în live. Reporting are publicare și acceptanță separate.

| Contract | Regulă curentă |
|---|---|
| runtime | Java 21; Jackson Databind și YAML 2.17.2 |
| independență | POM fără parent de reactor; zero dependențe ATF/JUnit/Extent de producție |
| consumator de layout | `lib/atf-core-${atf.core.version}.jar` și `.pom`; [lib](../../../lib/README.md) păstrează câte o pereche per bibliotecă |
| proveniență | `coreLibrary` în `library-provenance.json`; hash JAR/POM, intrări și catalog native; istoricul build-urilor rămâne distinct |
| sursă și teste | ownerul sursei J0; niciun Core shadow în consumer |

## Maven și IntelliJ

Din rădăcina unui staging TMP al consumerului, `mvn -B validate` instalează
cele cinci perechi în repository-ul Maven selectat. Apoi reîncarcă POM-ul rădăcină
în IntelliJ, folosind același repository Maven ca la bootstrap. Nu se folosesc
`systemPath`, repository file cu ierarhie ori un JAR adăugat manual în IDE.

<details>
<summary><strong>Instalează perechile de biblioteci și verifică proiectul consumator</strong></summary>

```powershell
mvn -B validate
mvn -B -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

WholeAtfGovernanceSuiteTest este selecția J1/J2; J3 folosește SpeechWorkspaceGovernanceTest în aceeași comandă. Comenzile sunt pentru staging-ul propriu; adaugă `-Dmaven.repo.local=<TMP>/m2`
la ambele. Un `-pl` care omite rădăcina necesită bootstrap-ul anterior.

Core este acum dependență externă, astfel `-pl atf-core` se rulează doar în J0.
Reactorul sursă rămâne la `1.0.0-SNAPSHOT`; numai dependențele Core ale
consumerilor folosesc `atf.core.version` din POM-ul rădăcină.

## Publicare și verificare

1. Reconciliază schimbarea și probele la ownerul J0; păstrează codul și testele locale.
2. Construiește în TMP cu POM parentless; transformarea de publicare schimbă numai versiunea proiectului, nu versiunea Test Kit de test.
3. Rulează nativele și apoi aceleași teste pe JAR în harness TMP fără surse Core. Kit/JUnit rămân dependențe de test.
4. Verifică separat J1–J5: compile, contracte afectate, guvernanță, CodeSource/hash și rapoarte; J2 MOCK nu certifică un broker Kafka.
5. Livrează o singură pereche nouă per bibliotecă și proveniența verificată; retrage perechea anterioară fără versiuni paralele.

Guvernanța verifică coordonata, POM-ul inclus byte cu byte, hash-urile,
catalogul nativ, namespace-urile bytecode și încărcarea reală. Probele negative
refuză lipsa coordonatei, sursa shadow, fișiere extra/imbricate, dependențe ATF
de producție și metadata alterată. Analiza sursei Core rămâne responsabilitatea
J0; consumerul păstrează probele binare și testele propriei integrări.

Împachetarea nu schimbă preview-ul de 240 de caractere, aserțiunile
colapsabile, ownership-ul business ori backlog-ul funcțional existent.
Procedura completă este în [sincronizare](../../execution/ATF_Workspace_Synchronization.md)
și [build izolat](../../execution/ATF_Build_And_Execution_Safety.md).

## Harta livrării Core

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Owner["J0<br/>sursă + native"] -->|verifică| Binary["Core<br/>JAR + POM"]
    Binary -->|adoptă| J1["J1<br/>6 module sursă"]
    Binary -->|adoptă| J2["J2 WIP<br/>5 module sursă"]
    Binary -->|adoptă| J3["J3 speech<br/>4 module sursă"]
    Binary -->|adoptă| J4["J4 Android<br/>3 module sursă"]
    Binary -->|adoptă| J5["J5 WIP<br/>2 module sursă"]
```

<details>
<summary><strong>Legendă — aceeași bibliotecă, acceptanțe distincte</strong></summary>

- Muchiile descriu publicarea și adoptarea, nu dependențe Maven între workspace-uri.
- J0 păstrează implementarea și toate nativele; testele pe JAR se copiază numai într-un harness TMP.
- J1 verifică integrarea web; J2 verifică MOCK fără browser; J3 verifică speech fără descărcare de modele. Aceste probe nu certifică un broker sau ASR real.
- Reporting are propria versiune și proveniență; Core și Reporting nu au dependență de producție între ele.

</details>

## Limita acceptanței Reporting

Reporting deține profilul explicit, timing-ul capturat/publicare și disclosure-ul standard.
Aceste probe sunt distincte de Core și de acceptanțele aplicațiilor; the [Reporting owner contract](ATF_Platform_Libraries.md#reporting-evidence-contract) defines the independent publication boundaries.

## Document JSON complet și evidence fidel

| Boundary | Contract |
|---|---|
| JsonDocuments | un document complet, fără trailing content sau chei duplicate, inclusiv nested; reader imuabil, arbore nou per apel |
| sintaxă și write | scalarii și literalul null sunt JSON; fabrica POST/PUT JSON refuză null înainte ca request-ul să poată fi expediat |
| cerere explicită | căile form/text rămân disponibile; executorul nu deduce JSON doar din metoda HTTP |
| egalitate Mock | decimale BigDecimal fără narrowing; număr/string și integer/decimal păstrează distincțiile existente; raw body rămâne intact |
| redactare Core | tokenuri numerice și câmpuri publice duplicate păstrate; fiecare valoare sensibilă este mascată integral |
| display Reporting | proiecție streaming autonomă, fără dependență Core; numerele și duplicatele se păstrează înaintea truncării configurate |
| assertions | expected/actual se redactează separat; verdictul callerului rămâne independent de preview-ul implicit 240 |

- Parserul strict refuză documentul ambiguu pentru decizii; proiecția evidence păstrează toate aparițiile câmpurilor.
- Mock acceptă literalul null ca sintaxă, separat de interdicția fabricii write.
- JSON invalid de diagnostic nu devine payload valid.

Nativele Core și regresiile generice Reporting rămân numai în J0. Harness-urile
temporare verifică JAR-urile fizice, fără surse de implementare shadow.

## Core — console și anulare upstream

Lifecycle-ul complet și string-urile JSON publice folosesc politica de redactare declarată. Future-ul HTTP păstrează o legătură best effort către operația upstream; cursele au un singur owner terminal, iar eșecul cleanup rămâne suppressed.

- URLConnection deține body-ul, workerul virtual și conexiunea; colectarea body-ului, connect și citirea consumă același deadline. Un body livrat după terminare nu poate porni request-ul.

- Anularea nu confirmă rollback server-side și nu autorizează replay al unei mutații incerte. Nativele controlate, GET-ul local blocat și proba pe JAR rămân verificări distincte de E2E-ul consumerului.


<a id="shared-platform-libraries"></a>
## Biblioteci de platforme partajate

Reactorul actual are 4 module sursă. [Consumul bibliotecii platformei](ATF_Platform_Libraries.md) definește cei cinci proprietari de biblioteci, distribuția plată, Maven/IntelliJ bootstrap și acceptarea independentă a consumatorilor. Testele native Console/Mock rămân în J0; adaptoarele pentru consumatori și cataloagele rămân locale.
