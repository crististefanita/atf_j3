# atf-test-kit — baza comună în J3

## Pe scurt

Modulul păstrează clasificarea și auditul runnerului, fără renderer.
Sursele și testele au fost preluate selectiv din referința J0.
`bootstrap-provenance.json` păstrează snapshot-ul inițial; sincronizările
ulterioare sunt reconciliate separat și nu rescriu istoricul.

## Ownership și limită

Implementarea comună are owner în J0. Kit este folosit de adaptorul JUnit din
source-set-ul de test; produsul Speech și comanda operațională rămân fără JUnit.
Modulul nu primește modele audio, decoder ASR sau logică de transcriere
pentru a evita ownerul Speech.

[Arhitectura J3](../docs/ATF_Speech_Architecture.md) delimitează consumerul.
[Sync-ul selectiv](../docs/ATF_Workspace_Synchronization.md) păstrează
diferențele locale și interzice mirror-ul altui deployment.

### Toleranță numerică auditată

`AuditedAssertions.assertEquals(expected, actual, delta, message)` pentru
`double` execută JUnit o singură dată și publică expected ± delta, actual
și mesajul în assertion-step-ul standard. Nu reduce comparația la true/true;
preview-ul rămâne 240, iar verdictul și cauza JUnit sunt păstrate.
