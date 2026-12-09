<a id="json-și-biblioteci-core-c2--reporting-j9--acceptanță"></a>
# JSON and Core C2 / Reporting J9 libraries — support

<a id="pe-scurt"></a>
## In short

Historical C2/J9 evidence. The current disclosure and governance contract is
described by the [current Reporting contract](ATF_Platform_Libraries.md#reporting-evidence-contract). These C2/J9 results remain historical.

J0 preserves sources and natives; J1/J2/J3 consumes the same bytes as C2/J9. JAR/POM pairs are directly in
the lib, one version per library; J3 has seven modules and no longer keeps Core source.

| Library | SHA-256 JAR |
|---|---|
| atf.api:atf-core:1.0.0-c2 | 91080FE996CCB358B7E42B8F147322B3D4468D84C364DFD259371EEEF9AFD5DB |
| atf.api:atf-reporting:1.0.0-j9 | 2B58E5B871CCB78AF53C5BF77F1A21B6F6EAE92D18EF5F66CAC6FF9CCA154322 |

<a id="contract-și-dovadă"></a>
## Contract and evidence

| Surface | Result and limit |
|---|---|
| Core source and JAR C2 | 276 native PASS on each; complete document, duplicates, null/write, exact redaction and factory before submission |
| control Core C1 | 37 new cases, 20 FAIL expected; same regression on old source and physical JAR |
| Mock and Validation | full suites on source and separately in J1/J2/J3; independent route fallback, exact YAML scalar, preserved types and raw body |
| Reporting nativ | 64 PASS per build; editor and formatter tested separately, with numbers and duplicates |
| control Reporting J8 physical | 16 cases, 15 expected FAIL; numerical error and multiplicity loss are reproduced |
| Reporting J9 fizic | 39 PASS: native JSON, browser JSON, API disclosure and CodeSource; no Reporting implementation in harness |
| Reporting unit tests from source | 486 PASS; distinct from the eight JSON components and the 22 API disclosures |
| Kit | 133 separate PASS in each workspace; the two requirement samples are semantically separated, without a relaxed threshold |
| J1 | full governance and one Shop/AutoEx component each; does not declare a new external journey execution |
| J2 | MOCK individual/suite, Extent/fallback, plus the new embedded SQL suite; without Kafka remote certification |
| J3 | modelless governance and Speech component suite; does not represent ASR rerun or microphone |
| Publication | two identical clean builds for each JAR; API comparison does not remove public symbols |

<a id="randare-și-limite-rămase"></a>
## Rendering and remaining limits

- The automatic browser checks for Extent/fallback, individual/agregat, active owner, numeric tokens, and all duplicate occurrences.
- Mouse, Enter and Space keep disclosure audited; last row and FAIL/FAIL/PASS verdicts are accessible.
- Assertions keep default 240; fixture numeric declares body 240, no change default standalone 100.
- The oracle refuses to round or remove a duplicate even when the statuses remain identical.
- TAB MCP confirms values and keyboard fallback; closing a neighbor after Expand all exposes REPORT-SIBLING-DISCLOSURE-114 separately.

The four pre-existing Reporting criteria of coeziune/importuri remain at J0. Timing capturat/publicare,
inspector profile, contrast and fallback width keep their criteria; JSON fidelity does not close them by
default.

<a id="reproducere-și-sincronizare"></a>
## Playback and synchronization

[Core Consumer](ATF_Core_Consumer.md) describes the contract, bootstrap Maven/IDE and record keeping.
[Sincronizarea](../../execution/ATF_Workspace_Synchronization.md) requires explicit manifest, drift
verification and selective promotion.

Evidence of this increment is in the external staging ATF_JSON_C2_J9_ACTIVE_DO_NOT_CLEAN_f8f75e12:
acceptance-evidence.json, the logs, the publication manifests, and the four HTML-uris in the publication.
Retired source and old pairs archive recoverable; output not going live.
