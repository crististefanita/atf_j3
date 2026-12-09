<a id="core-c3-și-profilurile-consumer-j2--verificare-2026-11-02"></a>
# Core C3 and J2 consumer profiles — check 2026-11-02

<a id="pe-scurt"></a>
## In short

J0 keeps the source of Core and Reporting and their permanent tests. J1–J4 consume the same Core C3 pair;
Reporting remains J12, no artificial release to adopt an existing API.

| Artifact | Identitate |
|---|---|
| Core | atf.api:atf-core:1.0.0-c3 |
| SHA-256 JAR Core | 605407B9D40E67C9C352EE6E94DA758E50BD3CFB14CC0D7A0DE3359C71088447 |
| SHA-256 POM Core | 7853373300E588B2EA25F6A07C927ECAC1FB06044073AD75FDA8D6B7CFF275E0 |
| Reporting neschimbat | atf.api:atf-reporting:1.0.0-j12 |
| SHA-256 JAR Reporting | 1F1B7B5502FEFEA02F500C2FC80494859D4E57E38261306B57FA7AD2D5AB38B1 |

<a id="contracte-probate"></a>
## Proven contracts

- Core redacts public START/COMPLETE and string JSON decoded names using configured policy; The original request and response remain intact.
- HttpClientTransport transmits the best effort cancellation to the upstream, once for the caller, with the interrupt flag preserved; concurrent completion does not supersede the final verdict.
- The cleanup failure is suppressed on the primary undo. Local locked GET retains only one dispatch, CANCELLED, and the absence of a contrived response.
- J2 profiles are declared by the author, before reading HTML; the identity oracles, business effects, SQL typed and full values ​​remain independent.

<a id="matricea-executată"></a>
## The matrix executed

| Sample | Result / limit |
|---|---|
| Core source | 286 native, zero fail/error/skip |
| Core parentless | two independent builds, 286 native each, byte-identical JAR |
| Core Physical JAR | same native 286 plus a CodeSource control; without sources Core |
| API C2 → C3 | zero symbols public/protected removed |
| Reporting on Core C3 | 16 source cases, 43 JAR cases and an identity check; zero fail/error/skip in gate supported |
| J2 Events | 14 reports, 18 summons, six failures JUnit controlled |
| J2 Mock | 14 reports, comparisons and verdicts from independent trials; without dummy HTTP |
| J2 SQL | 12 reports, 36 invocations, four JDBC exceptions caught |
| Profiles J2 | 40/40 compliant; each CURRENT mutant denied; five additional unit contracts |
| Browser | Extent suite/FAIL, combined Mock and mesaje/SQL fallback; mouse, Enter/Space, last row and exact backlink |

<a id="limite-și-documentație"></a>
## Limits and Documentation

SQL has no runtime dependency Core or Reporting. Eventuate loads Core C3, and both modules consume
physical Reporting J12. Canceling a future does not prove rollback server-side; these samples do not
certify the Kafka application, ASR or Android.

- Feedback active J0 keeps only Core/Reporting. Test Kit, joint governance, AI and consumer coordination are transferred to the J1 register.
- The audit history remains a dated document; the proven contracts are read by the owner. Transfer does not close criteria without implementation and trial.

TMP evidence: ATF_ADOPTION_CORE_C3_ACTIVE_DO_NOT_CLEAN_HjeEfO — checks, XML, core-binary-api.json, C3
matrices, inventory and promotion guarded. Reporting source/JAR regressions and final governance are
recorded in the increment receipts.


<details>
<summary><strong>Excluded Runs and Limits of Acceptance</strong></summary>

- A source replay reached the 5s DOM limit at JsonEvidenceFidelityComponentTest in concurrent context. The isolated repeat has 16/16 greens, with the same threshold; the original log is preserved.
- Two documentation gates targeted other staging and are excluded in invalid-documentation-gates.json. Correct Gate explicitly checks the identity of the project; runner rejects a mismatch between the project name and working directory.
- Cache TMP J4 copied contained invalid POM/JAR; accepted check uses new cache and two green Core/Reporting contracts.
- The intermediate Core publisher was replaced prior to delivery. Only publisher-3/4 produce the final candidate, byte-identic, with all 149 inputs fixed.
- New Reporting high volume memory and full ACTION/OBSERVE requirements remain open in J0; the J4 and Core C3 mitigations do not close them.

</details>
