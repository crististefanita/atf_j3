<a id="atf-core--distribuție-și-consum-binar"></a>
# ATF Core — binary distribution and consumption

<a id="pe-scurt"></a>
## In short

J0 retains the implementation and all native Core tests. J1–J5 consume the same `atf.api:atf-core`
library, with the version declared in the POM consumer, without source mode or native tests copied to
live. Reporting has separate publication and acceptance.

| Contract | Current rule |
|---|---|
| runtime | Java 21; Jackson Databind and YAML 2.17.2 |
| independence | POM without reactor parent; zero production ATF/JUnit/Extent dependencies |
| layout consumer | `lib/atf-core-${atf.core.version}.jar` and `.pom`; [lib](../../../lib/README.md) keeps one pair per library |
| provenance | `coreLibrary` in `library-provenance.json`; JAR/POM hash, native entries and catalog; history build remains distinct |
| source and tests | owner of source J0; no Core shadow in consumer |

<a id="maven-și-intellij"></a>
## Maven and IntelliJ

From the root of a consumer TMP staging, `mvn -B validate` installs the five pairs in the selected
repository Maven. Then reload root POM in IntelliJ, using the same Maven repository as bootstrap. Do not
use `systemPath`, repository file with hierarchy or a JAR added manually in the IDE.

<details>
<summary><strong>Install the library pairs and verify the consumer</strong></summary>

```powershell
mvn -B validate
mvn -B -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

</details>

WholeAtfGovernanceSuiteTest is the selection of J1/J2; J3 uses SpeechWorkspaceGovernanceTest in the same
order. Orders are for own staging; add `-Dmaven.repo.local=<TMP>/m2` to both. A `-pl` that omits the root
requires the previous bootstrap.

Core is now an external dependency, so `-pl atf-core` only runs in J0. The source reactor remains at
`1.0.0-SNAPSHOT`; only consumer Core dependencies use `atf.core.version` from root POM.

<a id="publicare-și-verificare"></a>
## Publishing and verification

1. Reconcile change and samples to J0 owner; keep code and tests local.
2. Build in TMP with parentless POM; the publish transform only changes the project version, not the test Test Kit version.
3. Run native and then same tests on JAR in TMP harness without Core sources. Kit/JUnit test dependencies remain.
4. Separately check J1–J5: compile, affected contracts, governance, CodeSource/hash and reports; J2 MOCK does not certify a Kafka broker.
5. Deliver only one new pair per library and provenance verified; withdraw the previous pair without parallel versions.

Governance checks the coordinate, POM included byte by byte, hash, the native catalog, namespace bytecode
and the actual load. Negative samples reject missing coordinate, shadow source, extra/imbricate files, ATF
production dependencies, and altered metadata. Analysis of the Core source remains the responsibility of
J0; the consumer keeps the binary samples and tests of its own integration.

Wrapping does not change existing preview 240-character, collapsible, ownership business, or functional
backlog assertions. The complete procedure is in
[sincronizare](../../execution/ATF_Workspace_Synchronization.md) and [build
izolat](../../execution/ATF_Build_And_Execution_Safety.md).

<a id="harta-livrării-core"></a>
## Delivery map Core

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Owner["J0<br/>source + native"] -->|check| Binary["Core<br/>JAR + POM"]
    Binary -->|adopt| J1["J1<br/>6 source modules"]
    Binary -->|adopt| J2["J2 WIP<br/>5 source modules"]
    Binary -->|adopt| J3["J3 Speech<br/>4 source modules"]
    Binary -->|adopt| J4["J4 Android<br/>3 source modules"]
    Binary -->|adopt| J5["J5 WIP<br/>2 source modules"]
```

<details>
<summary><strong>Legend — same library, distinct acceptances</strong></summary>

- Edges describe publication and adoption, not Maven dependencies between workspaces.
- J0 keeps the implementation and all natives; the tests on the JAR are only copied to a TMP harness.
- J1 checks web integration; J2 checks MOCK without a browser; J3 verifies speech without downloading models. These samples do not certify a real broker or ASR.
- Reporting has its own version and provenance; Core and Reporting have no production dependency on each other.

</details>

<a id="limita-acceptanței-reporting"></a>
## Reporting acceptance limit

Reporting has the explicit profile, timing capturat/publicare and disclosure standard. These samples are
distinct from Core and application acceptances; the [Reporting owner
contract](ATF_Platform_Libraries.md#reporting-evidence-contract) defines the independent publication
boundaries.

<a id="document-json-complet-și-evidence-fidel"></a>
## Complete JSON document and true evidence

| Boundary | Contract |
|---|---|
| JsonDocuments | a complete document, without trailing content or duplicate keys, including nested; immutable reader, new tree per call |
| syntax and write | scalars and the null literal are JSON; factory POST/PUT JSON rejects null before request can be shipped |
| request explicit | form/text tracks remain available; the executor does not infer JSON only from method HTTP |
| equality Mock | decimals BigDecimal without narrowing; number/string and integer/decimal retain existing distinctions; raw body remains intact |
| redactare Core | Numeric tokens and duplicate public fields kept; each sensitive value is fully masked |
| display Reporting | Core stand-alone streaming projection without dependency; numbers and duplicates are kept before configured truncation |
| assertions | expected/actual is written separately; the caller's verdict remains independent of the default 240 preview |

- The strict parser rejects the ambiguous document for decisions; the evidence projection preserves all occurrences of the fields.
- Mock accepts the null literal as a syntax, separate from the write factory prohibition.
- JSON invalid diagnostic does not become valid payload.

Core natives and Reporting generic regressions remain in J0 only. Temporary Harnesss check physical JARs
without shadow deployment sources.

<a id="core--console-și-anulare-upstream"></a>
## Core — consoles and upstream override

Lifecycle full and string JSON public use the stated redaction policy. Future HTTP maintains a best effort link to the upstream operation; races have only one terminal owner, and the cleanup failure remains suppressed.

- URLConnection owns body, the virtual worker and the connection; body collection, connect and reading consume the same deadline. A body delivered after termination cannot start request.

- Cancellation does not confirm rollback server-side and does not authorize replay of an uncertain mutation. Controlled natives, GET local locked, and sample on JAR remain separate checks from consumer E2E.


## Shared platform libraries

The current reactor has 4 source modules. [Platform library consumption](ATF_Platform_Libraries.md) defines the five library owners, flat distribution, Maven/IntelliJ bootstrap and independent consumer acceptance. Console/Mock native tests stay in J0; consumer adapters and catalogs stay local.
