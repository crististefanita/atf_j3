# ATF J3 workspace rules

- This workspace transcribes local English audio into English text. File transcription remains the default; Windows microphone/system loopback are explicit opt-in prototypes with separate physical acceptance.
- J3 has seven modules. Do not copy Shop, AutoEx, Eventuate, Setup, UI, Debug UI, Playwright, Reporting source or the Reporting harness into this consumer.
- Read docs/ATF_Build_And_Execution_Safety.md, docs/ATF_Workspace_Synchronization.md and docs/ATF_Speech_Architecture.md before changing code.
- J0 owns common platform code and Reporting implementation/regressions. J3 consumes the delivered Core and Reporting JAR/POM pairs in lib; keep historical provenance intact.
- atf-speech owns production audio/ASR adapters and pure quality evaluation. atf-speech owns the production file command and a renderer-neutral optional report port. atf-test-speech owns acceptance composition and the optional Reporting adapter in main; tests, fixtures, oracles and JUnit adapters remain in test.
- Test Kit remains renderer-neutral; generic Reporting regressions remain in J0. A rendering gap found here becomes feedback at that owner.
- Build and test in a unique owned TMP stage. Preserve concurrent live changes and use the Core promotion guard with an explicit source manifest.
- Keep models, native binaries, virtual environments, captures, generated reports and intermediate output outside live source. Do not start recording or download models in default tests.
- Preserve complete transcripts for evaluation, the 240-character reporting preview, independent references and auditable collapsible assertions.
- Never call a fixture pass acoustic recognition or E2E acceptance. The local whisper.cpp file adapter exists; the six-file VAD smoke passes, including silence/noise; a representative benchmark, joint physical capture/ASR acceptance and a Python worker remain open. Device delivery PASS is not acoustic quality PASS.
- Small pinned test WAVs belong only in atf-test-speech/src/test/resources/audio. Operational audio, models, native binaries and run outputs stay external. Keep the implementation journal and active feedback synchronized with demonstrated results.
- Add Python only after the documented controlled comparison justifies its deployment cost. Do not train a speech model or implement a second decoder inside the ATF.

- Keep project README files and docs focused on current contracts. Retain only the current Reporting verification note beside its producer package in owned TMP; record its location in current consumer provenance. Do not accumulate per-release verification Markdown in docs or consumer lib. Preserve historical build/test provenance.

- Console and Mock are J0-owned source/native-test libraries alongside Core/Reporting. J1–J4 keep four flat JAR/POM pairs; retain local adapters/configuration and validate each consumer independently. Read `docs/ATF_Platform_Libraries.md` before publication.
