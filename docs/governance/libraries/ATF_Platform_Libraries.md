<a id="atf--platform-library-consumption"></a>
# ATF — consumul bibliotecii platformei

[Owner, feedback și sincronizare](../../../lib/README.md) descrie fluxul comun cu J0; această pagină detaliază integrarea tehnică.

## Pe scurt

Acest spațiu de lucru este un consumator binar cu 5 module. J0 deține implementarea Core, Reporting, Console, Mock și Test Kit și teste native. J1–J5 consumă exact o pereche curentă JAR/POM per bibliotecă direct în `lib`; adaptoarele pentru aplicații, configurația și acceptarea acestora rămân locale.

| Workspace | Source modules | Domain |
|---|---|---|
| J0 | 12 | Contracte de producător și bibliotecă nativă |
| J1 | 6 | Cumpărături și călătorii AutoEx browser/API |
| J2 | 5 | SQL, configurare și eventual WIP de mesagerie; fără module de browser |
| J3 | 4 | Cadru de vorbire și acceptare |
| J4 | 3 | Android cadrul și acceptarea |

<a id="console-and-mock-boundaries"></a>
## Consolă și limite simulate

| Library | Dependențe de producție | Ownership |
|---|---|---|
| Console | Core, Jackson YAML, JUnit API; opțional Test Kit pentru podul JUnit | Formatare neutră a evenimentelor, stdout configurat și proiecția ciclului de viață JUnit |
| Mock | Core și Jackson YAML; Kitul și JUnit sunt test-only | Înlocuire deterministă HTTP-port, potrivire strictă JSON și route/query/numeric exactă |
| Reporting | Fără dependență de modulul ATF | HTML/Extent/fallback, proiectare de audit și randare |

Consola își păstrează bridge-ul JUnit existent. Consumatorii care folosesc acel bridge declară ei înșiși Kit; o dependență opțională Maven nu oferă Kitul în mod tranzitiv.

Consola și Mock nu depind de modulele Reporting, de validare sau de aplicație. Fixările de afaceri și cataloagele YAML rămân la consumatorii lor.

<a id="source-and-binary-flow"></a>
## Sursă și flux binar

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Source["J0<br/>sursă + teste native"] -->|package| Pair["Un candidat<br/>JAR + POM independent"]
    Pair -->|adopt| Lib["J1–J5<br/>flat lib"]
    Lib -->|validate| Acceptance["Per-consumer<br/>contracte + componente"]
```

<details>
<summary><strong>Legendă — un pachet, acceptare independentă</strong></summary>

- Săgețile descriu publicarea și acceptarea, nu modulele suplimentare Maven.
- J0 păstrează toate clasele de testare native; acceptarea binară le reutiliza numai într-un cablaj TMP deținut, fără nicio sursă de producție pe calea sa de clasă.
- Fiecare consumator își păstrează propria bază Git și domeniul său de aplicare; o poartă J1 care trece nu este o dovadă J2/J3/J4.
- Proprietățile POM rădăcină selectează coordonatele curente. Publicația POM fixează dependența testată Core; versiunea sa este independentă de versiunea reactorului de consum.

</details>

<a id="maven-and-intellij"></a>
## Maven și IntelliJ

Rulați de la rădăcina consumatorului, într-o copie TMP deținută:

<details>
<summary><strong>Instalează bibliotecile platformei și compilează testele</strong></summary>

```powershell
mvn -B -ntp -N validate
mvn -B -ntp -DskipTests test-compile
```

</details>

Faza de validare rădăcină instalează cele cinci perechi POM/JAR reale în depozitul local Maven selectat. Utilizați aceleași setări Maven și depozit local în IntelliJ, apoi reîncărcați POM-ul rădăcină. Dependențe folosesc `atf.core.version`, `atf.reporting.version`, `atf.console.version`, `atf.mock.version` și `atf.testkit.version`; modulele sursă nu trebuie restaurate pentru a satisface importurile.

Comenzile bibliotecii native rulează numai la J0. Acceptarea împotriva unui JAR publicat compilează testele native în TMP fără a copia clasele de producție, verifică CodeSource real și păstrează oracolele negative. Nu selectați direct clasele de dispozitive de fixare JUnit imbricate: defecțiunile lor intenționate sunt confirmate de testul lor de închidere.

<a id="integrity-and-maintenance"></a>
## Integritate și întreținere

- `lib` conține zece artefacte binare plus indexul și cinci ghiduri de utilizare per-library: cinci perechi JAR/POM, fără depozit imbricat, versiuni vechi, sursă sau note de verificare.
- Rădăcina `library-provenance.json` păstrează proveniența originală Core/Reporting și adaugă `platformLibraries.console`, `platformLibraries.mock` și `platformLibraries.test-kit`: coordonate, hash-uri binary/POM, digest producer-input, catalog nativ și dovezi ale pachetului actual.
- POM-ul Maven încorporat trebuie să fie egal cu octet pentru octet POM publicat adiacent. Guvernanța consumatorilor verifică JAR-ul fizic, respingerea source-shadow, limita de dependență și inventarul plat.
- Compilările, memoriile cache, copiile de recuperare și cea mai recentă notă de verificare a pachetului rămân în stadiul TMP deținut de producător. Documentele oficiale descriu mai degrabă contractele decât istoricul iterativ al lansărilor.
- Modificările încep de la J0, păstrează previzualizarea implicită de 240 de caractere și afirmațiile restrânse auditabile, apoi primesc acceptare separată a componentelor pentru fiecare consumator afectat. Niciun dispozitiv, broker extern sau acceptare ASR nu este dedusă din verificările offline.

Vezi [sincronizarea spațiului de lucru](../../execution/ATF_Workspace_Synchronization.md) și [executare izolata](../../execution/ATF_Build_And_Execution_Safety.md). Implementarea sursei și testele native sunt menținute în J0 la atf-console și atf-mock; acest contract cu consumatorul rămâne lizibil fără plata pentru frați.


<a id="reporting-evidence-contract"></a>
## Reporting evidență contract

Consumatorul furnizează faza originală action/observation, fapte de configurare și rezultate independente de afirmare. Reporting proiectează aceste fapte în mod consecvent în Extent și alternativ; trebuie să păstreze valorile originale înainte de previzualizare, eșecuri navigabile și aserțiuni restrânse.

- O fază deține observațiile sale; atribuirea nu trebuie să creeze fluxuri suplimentare de frați sau să îmbine scenarii care nu au legătură.
- Timpul reflectă faza reală de lucru, mai degrabă decât cheltuielile generale de publicare sau de expediere.
- Capturile de ecran își păstrează cadrul complet capturat și contextul; bugetele pentru probe nu trebuie să decupeze în tăcere o imagine sau să renunțe la afirmații.
- Rapoartele mari folosesc navigarea limitată și dezvăluirea locală. [ghid de navigare](ATF_Large_Report_Navigation.md) definește contractul de interacțiune cu consumatorul.

<a id="maintenance-ownership"></a>
## Proprietatea de întreținere

J0 deține implementarea, testele native, împachetarea și feedback-ul tuturor celor cinci biblioteci. [Ghidul bibliotecilor](../../../lib/README.md) indică destinațiile canonice și acceptanța proprie J3, fără un backlog local duplicat.
