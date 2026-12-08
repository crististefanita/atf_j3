# Biblioteci ATF

J3 folosește Java 21 și Maven. Consumă cinci perechi locale JAR/POM deținute de J0. POM-ul rădăcină selectează versiunile, iar manifestul de proveniență consemnează identitățile.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Pom["POM Maven"] -->|selectează| Pair["JAR/POM local"]
    Pair -->|fixează| Proof["Proveniență"]
    Pair -->|folosit de| J3["Consumatorul J3"]
```

<details>
<summary><strong>Legendă — responsabilități și limite</strong></summary>

- Maven instalează binarele declarate în depozitul selectat.
- Testele consumatorului verifică pachetul pe classpath-ul J3. Dovezile producătorului acoperă binarul livrat.

</details>

<details>
<summary><strong>Referințe — surse și probe</strong></summary>

- [Build și bootstrap](../pom.xml)
- [Proveniența pachetelor](../library-provenance.json)

</details>

| Ghid | Artefact și versiune în atf.api | Utilizare |
| --- | --- | --- |
| [Core](README.Core.md) | `atf-core` · `1.0.0-c4` | HTTP, configurare, JSON și ciclu de viață. |
| [Reporting](README.Reporting.md) | `atf-reporting` · `1.0.0-j24` | Extent/fallback și dovezi auditabile. |
| [Console](README.Console.md) | `atf-console` · `1.0.0-c2` | Diagnostic Maven și IntelliJ. |
| [Mock](README.Mock.md) | `atf-mock` · `1.0.0-m2` | Probe de componentă HTTP offline. |
| [Test Kit](README.TestKit.md) | `atf-test-kit` · `1.0.0-k2` | Clasificare, audit și ciclu de viață JUnit neutru. |

## Integrare

Dintr-o copie TMP proprie a unui consumator ATF, rulează `mvn -B -ntp -N validate` pentru a instala perechile în depozitul Maven selectat. Folosește același JDK și depozit Maven în IntelliJ, apoi reîncarcă POM-ul rădăcină.

<details>
<summary><strong>Comenzi — consumator fără reactorul ATF</strong></summary>

Din proiectul nou în TMP, după copierea perechilor în lib:

```powershell
Get-ChildItem lib\*.pom | ForEach-Object {
    mvn org.apache.maven.plugins:maven-install-plugin:3.2.0:install-file "-Dfile=$([IO.Path]::ChangeExtension($_.FullName,'jar'))" "-DpomFile=$($_.FullName)" -DgeneratePom=false
    if ($LASTEXITCODE) { throw "Instalare eșuată: $($_.Name)" }
}
```

</details>

Citește coordonatele și versiunea din POM-ul de lângă fiecare JAR. Folosește scope compile pentru dependențele codului main și test pentru utilizare exclusivă în teste. Maven rezolvă dependențele tranzitive.

<a id="mentenanță-și-feedback"></a>

## Întreținere și feedback

- Păstrează în lib o pereche per bibliotecă, acest index și cele cinci ghiduri. Verifică profilul selectat și classpath-ul în staging-ul consumatorului.
- Pentru o incompatibilitate, consemnează coordonatele, hash-urile JAR și POM, o reproducere minimă și comportamentul așteptat și observat.

<a id="shared-library-source"></a>

> [Manifestul local de proveniență](../library-provenance.json)

> [Catalogul producătorului · ATF J0](https://github.com/crististefanita/atf_j0/blob/HEAD/lib/README.md).
