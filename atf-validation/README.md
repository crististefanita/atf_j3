# atf-validation — baza comună în J3

## Pe scurt

Modulul păstrează validarea semantică a răspunsurilor API.
Sursele și testele au fost preluate selectiv din referința J0.
`bootstrap-provenance.json` păstrează snapshot-ul inițial; sincronizările
ulterioare sunt reconciliate separat și nu rescriu istoricul.

## Ownership și limită

Implementarea comună are owner în J0. Validatorul API și WER sunt contracte separate.
Fluxul ASR actual folosește evaluatorul din Speech; copia Validation are lacunele
descrise în feedback-ul comun.
Modulul nu primește modele audio, decoder ASR sau logică de transcriere
pentru a evita ownerul Speech.

[Arhitectura J3](../docs/ATF_Speech_Architecture.md) delimitează consumerul.
[Sync-ul selectiv](../docs/ATF_Workspace_Synchronization.md) păstrează
diferențele locale și interzice mirror-ul altui deployment.
