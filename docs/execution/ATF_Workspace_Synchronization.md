<a id="atf-j3--reutilizare-selectivă"></a>
# ATF J3 — selective reuse

[Owner, feedback and synchronization](../../lib/README.md) describes the five library contract; this page preserves the workspace protocol.

<a id="pe-scurt"></a>
## In short

| Source | Role in J3 |
|---|---|
| J0 | Source of the shared platform and Reporting implementation |
| J2 | Reference for acceptance composition in a consumer without a UI |
| J3 | Speech domain, test corpus and project-specific acceptance |

The [POM](../../pom.xml) declares the four source modules. Core, Reporting,
Console, Mock and Test Kit have JAR/POM pairs in [lib](../../lib/README.md).
Small audio fixtures are versioned in the test sources with hashes and provenance.
Models, captures, the operational corpus and reports stay external.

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

This section records the earlier migration. The POM defines the current catalog.

- The pre-migration comparison found identical Java, POM and native inputs in J0 and J3.
- At that checkpoint, Core and Reporting were delivered in lib with the same bytes as in J1/J2/J4.
- The previous Core directory is archived in TMP for recovery.
- The original bootstrap stays recorded in bootstrap-provenance.json. The coreLibrary entry records the binary provenance and preserves the original import.

## Current navigation library

[current library provenance](../../library-provenance.json) separates the delivered
binary, local PCM/component checks and acoustic/device execution. The flat
Core pair and this checkout's speech scope are preserved.

## Release evidence retention

- Project README files, atlases and `docs` describe current contracts and ownership; they do not accumulate per-release Reporting verification notes.
- Keep only `ATF_Reporting_Verification.md` for the current Reporting JAR in its producer packaging stage, beside the effective publication POM. Builds, logs and HTML evidence stay in owned TMP.
- Consumer `library-provenance.json` records the coordinate, hashes and build stage. The current delivery points to its verification note. Consumer `lib` retains the latest Core, Reporting, Console, Mock and Test Kit JAR/POM pairs plus its dedicated README; no release notes are stored there.
- Superseded notes are retired after their durable contracts have been reconciled. Historical build/test facts and original evidence paths remain provenance, explicitly marked as retired; they are not current document targets or fresh acceptance.

`artifacts/` retains its policy README. Generated reports and raw diagnostics belong to the run that produced them, in owned TMP or workflow artifacts. Record the selection, result and digest in the journal. Keep deterministic fixture checks at unit level when they observe the entire contract. Android source builds use the Gradle wrapper and the RAG review route. The Android preview keeps its signed APK and checksum together. [Qualification record](ATF_Speech_Implementation_Journal.md#qualification-and-retention)

Use the [current provenance](../../library-provenance.json) to locate the note. Its coordinate and JAR/POM hashes must match the delivered pair.
