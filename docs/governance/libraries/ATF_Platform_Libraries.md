# ATF — platform library consumption

[Owner, feedback and synchronization](../../../lib/README.md) describes the joint flow with J0; this page details the technical integration.

<a id="pe-scurt"></a>
## In short

This workspace is a 5-module binary consumer. J0 owns Core, Reporting, Console, Mock and Test Kit implementation and native tests. J1–J5 consume exactly one current JAR/POM pair per library directly in `lib`; their application adapters, configuration and acceptance remain local.

| Workspace | Source modules | Domain |
|---|---|---|
| J0 | 12 | Producer and native library contracts |
| J1 | 6 | Shop and AutoEx browser/API journeys |
| J2 | 5 | SQL, Setup and Eventuate messaging WIP; no browser modules |
| J3 | 4 | Speech framework and acceptance |
| J4 | 3 | Android framework and acceptance |

## Console and Mock boundaries

| Library | Production dependencies | Ownership |
|---|---|---|
| Console | Core, Jackson YAML, JUnit API; optional Test Kit for the JUnit bridge | Neutral event formatting, configured stdout and JUnit lifecycle projection |
| Mock | Core and Jackson YAML; Kit and JUnit are test-only | Deterministic HTTP-port replacement, strict JSON and exact route/query/numeric matching |
| Reporting | No ATF module dependency | HTML/Extent/fallback, audit projection and rendering |

Console retains its existing JUnit bridge. Consumers using that bridge declare Kit themselves; an optional Maven dependency does not provide Kit transitively. 

Console and Mock do not depend on Reporting, Validation or application modules. Business fixtures and YAML catalogs remain at their consumer.

## Source and binary flow

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Source["J0<br/>source + native tests"] -->|package| Pair["One candidate<br/>JAR + standalone POM"]
    Pair -->|adopt| Lib["J1–J5<br/>flat lib"]
    Lib -->|validate| Acceptance["Per-consumer<br/>contracts + components"]
```

<details>
<summary><strong>Legend — one package, independent acceptance</strong></summary>

- Arrows describe publication and acceptance, not extra Maven modules.
- J0 keeps all native test classes; binary acceptance reuses them only in an owned TMP harness, with no production source on its classpath.
- Every consumer retains its own Git base and domain scope; a passing J1 gate is not J2/J3/J4 evidence.
- Root POM properties select the current coordinates. The publication POM pins the tested Core dependency; its version is independent of the consumer reactor version.

</details>

## Maven and IntelliJ

Run from the consumer root, in an owned TMP copy:

<details>
<summary><strong>Install the platform libraries and compile tests</strong></summary>

```powershell
mvn -B -ntp -N validate
mvn -B -ntp -DskipTests test-compile
```

</details>

The root validate phase installs the five real POM/JAR pairs into the selected Maven local repository. Use the same Maven settings and local repository in IntelliJ, then reload the root POM. Dependencies use `atf.core.version`, `atf.reporting.version`, `atf.console.version`, `atf.mock.version` and `atf.testkit.version`; source modules must not be restored to satisfy imports.

Native library commands run at J0 only. Acceptance against a published JAR compiles the native tests in TMP without copying production classes, verifies the actual CodeSource, and preserves negative oracles. Do not select nested JUnit fixture classes directly: their intentional failures are asserted by their enclosing test.

## Integrity and maintenance

- `lib` contains ten binary artifacts plus the index and five per-library usage guides: five JAR/POM pairs, no nested repository, old versions, source or verification notes.
- Root `library-provenance.json` retains original Core/Reporting provenance and adds `platformLibraries.console`, `platformLibraries.mock` and `platformLibraries.test-kit`: coordinates, binary/POM hashes, producer-input digest, native catalog and current package evidence.
- The embedded Maven POM must equal the adjacent published POM byte for byte. Consumer governance verifies the physical JAR, source-shadow rejection, dependency boundary and flat inventory.
- Builds, caches, recovery copies and the latest package verification note stay in the owned producer TMP stage. Official docs describe contracts rather than iterative release history.
- Changes start at J0, preserve the 240-character default preview and auditable collapsible assertions, then receive separate component acceptance in every affected consumer. No device, external broker or ASR acceptance is inferred from offline checks.

See [workspace synchronization](../../execution/ATF_Workspace_Synchronization.md) and [isolated execution](../../execution/ATF_Build_And_Execution_Safety.md). Source implementation and native tests are maintained in J0 at atf-console and atf-mock; this consumer contract remains readable without the sibling checkout.


## Reporting evidence contract

The consumer supplies the original action/observation phase, setup facts and independent assertion results. Reporting projects those facts consistently in Extent and fallback; it must retain original values before preview, navigable failures and collapsible assertions.

- A phase owns its observations; attribution must not create extra sibling flows or merge unrelated scenarios.
- Timing reflects actual phase work rather than publication or dispatch overhead.
- Screenshots retain their complete captured frame and context; evidence budgets must not silently crop an image or discard assertions.
- Large reports use bounded navigation and local disclosure. The [navigation guide](ATF_Large_Report_Navigation.md) defines the consumer interaction contract.

## Maintenance ownership

J0 owns the implementation, native tests, packaging, and feedback of all five libraries. [The library guide](../../../lib/README.md) indicates canonical destinations and native J3 support, without a duplicate local backlog.
