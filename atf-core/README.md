# atf-core — baza comună în J3

## Pe scurt

Modulul păstrează contracte runtime, configurație, redactare și promovare guarded.
Sursele și testele au fost preluate selectiv din referința J0; hash-urile
copiei sunt în `bootstrap-provenance.json` la root.

## Ownership și limită

Implementarea comună are owner în J0. J3 compune aceste contracte pentru
acceptanța speech; modulul nu primește modele audio, decoder ASR sau logică
de transcriere numai pentru a evita ownerul dedicat.

[Arhitectura J3](../docs/ATF_Speech_Architecture.md) delimitează consumerul.
[Sync-ul selectiv](../docs/ATF_Workspace_Synchronization.md) păstrează
diferențele locale și interzice mirror-ul altui deployment.
