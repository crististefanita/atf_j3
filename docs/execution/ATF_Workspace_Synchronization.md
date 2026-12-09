<a id="atf-j3--reutilizare-selectivă"></a>
# ATF J3 — selective reuse

[Owner, feedback and synchronization](../../lib/README.md) describes the five library contract; this page preserves the workspace protocol.

<a id="pe-scurt"></a>
## In short

J0 is the current reference for the common platform and Reporting implementation. J2 is the example
consumer without UI and the source of the already distributed binary pair. J3 has a speech domain and its
own catalog; Eventuate and Setup are not copied.

| Entrance | What we take | What we keep separate |
|---|---|---|
| J0 | sources and tests Kit/Mock/Validation/Console; Core binary | source Reporting, its harness and web consumers |
| J2 | binary consumer structure and audit composition model | broker, Kafka, Eventuate, Docker and their support |
| JAR Reporting | J20 pair of `lib`, with J6/J7 history preserved | J3 support and any future release |
| J3 | port speech, evaluator, acceptance and feedback | corpus, models and output-uri runtime |

The operational corpus remains external; fixture smaller than component/E2E are exclusively versioned in
test source-set with manifest and provenance. The log is in
[ATF_Speech_Implementation_Journal.md](ATF_Speech_Implementation_Journal.md).

<a id="proveniență"></a>
## Provenance

`bootstrap-provenance.json` records the actual commit and hash of the copied common sources, including the
dirty state. README locales are adapted to the domain; do not reproduce Shop/AutoEx or backlog J2
contracts.

`library-provenance.json` describes the current Core and Reporting and preserves the original J6/J7
objects in `history` without overwriting the historical data. Its build and accept fields are not renamed
as if J6 was now built in J0 or already checked in J3.

<a id="increment-viitor"></a>
## Future increment

1. Reread J3 live and affected J0 owner; capture the differences before any writing.
2. Create own TMP staging and validate on chosen physical JAR.
3. Fix the behavior in the owner and keep the permanent sample there.
4. Reconcile hash and promote selectively, with manifest; without propagating POM or Git to another deployment.
5. Update J3 documentation only with your own consumer proof.

A sole documentation change does not warrant a new Reporting version. A generic reporting defect
identified in J3 is raised in feedback J0; the adapter and speech tests remain in J3.

<a id="retragerea-core-sursă"></a>
## Withdrawal Core source

- Java/POM/native comparison between J0 and J3 is identical before migration.
- J3 retains five modules; Core and Reporting are the same bytes as in J1/J2/J4, directly in the lib.
- The previous Core folder is archived recoverable in TMP.
- The original Bootstrap remains historically in bootstrap-provenance.json; the new binary provenance is in coreLibrary, without rewriting the original import.

## Current navigation library

[current library provenance](../../library-provenance.json) separates the delivered
binary, local PCM/component checks and acoustic/device execution. The flat
Core pair and this checkout's speech scope are preserved.

## Release evidence retention

- Project README files, atlases and `docs` describe current contracts and ownership; they do not accumulate per-release Reporting verification notes.
- Keep only `ATF_Reporting_Verification.md` for the current Reporting JAR in its producer packaging stage, beside the effective publication POM. Builds, logs and HTML evidence stay in owned TMP.
- Consumer `library-provenance.json` records the current coordinate, hashes, original `buildStage` and `currentAcceptance.evidence` location. Consumer `lib` retains the latest Core, Reporting, Console, Mock and Test Kit JAR/POM pairs plus its dedicated README; no release notes are stored there.
- Superseded notes are retired after their durable contracts have been reconciled. Historical build/test facts and original evidence paths remain provenance, explicitly marked as retired; they are not current document targets or fresh acceptance.

The current note is retained with the J20 package; its coordinate and JAR/POM hashes must match the distributed pair. Documentation maintenance alone neither rebuilds a library nor repeats its recorded tests.
