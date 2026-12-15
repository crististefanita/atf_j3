# ATF libraries

J3 uses Java 21 and Maven. It consumes five local JAR/POM pairs owned by J0. The root POM selects the versions and the provenance manifest records identities.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Pom["Maven POM"] -->|selects| Pair["Local JAR/POM"]
    Pair -->|pins| Proof["Provenance"]
    Pair -->|used by| J3["J3 consumer"]
```

<details>
<summary><strong>Legend — responsibilities and limits</strong></summary>

- Maven installs the declared binaries into the selected repository.
- Consumer tests verify the package on the J3 classpath. Producer evidence covers the delivered binary.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Build and bootstrap](../pom.xml)
- [Package provenance](../library-provenance.json)

</details>

| Guide | Artifact in atf.api | Use |
| --- | --- | --- |
| [Core](README.Core.md) | `atf-core` | HTTP, configuration, JSON and lifecycle. |
| [Reporting](README.Reporting.md) | `atf-reporting` | Extent/fallback and auditable evidence. |
| [Console](README.Console.md) | `atf-console` | Maven and IntelliJ diagnostics. |
| [Mock](README.Mock.md) | `atf-mock` | Offline HTTP component checks. |
| [Test Kit](README.TestKit.md) | `atf-test-kit` | Neutral JUnit classification, audit and lifecycle. |

Use the [reactor POM](../pom.xml) for current versions and the [package provenance](../library-provenance.json) for the corresponding hashes.

Documentation CI uses the separate [Governance Kit distribution](../config/atf-governance-tools/) and its [toolkit profile](../config/atf-documentation-tools.json). The five Maven pairs above serve the speech consumer.

## Integration

From an owned TMP copy of an ATF consumer, run `mvn -B -ntp -N validate` to install the pairs into the selected Maven repository. Use the same JDK and Maven repository in IntelliJ, then reload the root POM.

<details>
<summary><strong>Commands — consumer without the ATF reactor</strong></summary>

From the new project in TMP after copying the pairs to lib:

```powershell
Get-ChildItem lib\*.pom | ForEach-Object {
    mvn org.apache.maven.plugins:maven-install-plugin:3.2.0:install-file "-Dfile=$([IO.Path]::ChangeExtension($_.FullName,'jar'))" "-DpomFile=$($_.FullName)" -DgeneratePom=false
    if ($LASTEXITCODE) { throw "Installation failed: $($_.Name)" }
}
```

</details>

Read coordinates and version from the POM beside each JAR. Use compile scope when main code depends on the library and test scope for test-only use. Maven resolves transitive dependencies.

<a id="mentenanță-și-feedback"></a>

## Maintenance and feedback

- Keep one pair per library, this index and the five guides in lib. Verify the selected profile and classpath in the consumer stage.
- For an incompatibility capture coordinates, JAR and POM hashes, a minimal reproduction, and expected and observed behavior.

<a id="shared-library-source"></a>

> [Local provenance manifest](../library-provenance.json)

> [Producer catalog · ATF J0](https://github.com/crististefanita/atf_j0/blob/HEAD/lib/README.md).
