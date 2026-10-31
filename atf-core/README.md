# atf-core — baza comună în J3

## Pe scurt

Modulul păstrează contracte runtime, configurație, redactare și promovare guarded.
Sursele și testele au fost preluate selectiv din referința J0.
`bootstrap-provenance.json` păstrează snapshot-ul inițial; sincronizările
ulterioare sunt reconciliate separat și nu rescriu istoricul.

## Ownership și limită

Implementarea comună are owner în J0. Core rămâne în catalogul sursă J3 și deține
primitivele comune; nu execută decodarea audio sau calculul WER.
Modulul nu primește modele audio, decoder ASR sau logică de transcriere
pentru a evita ownerul Speech.

[Arhitectura J3](../docs/ATF_Speech_Architecture.md) delimitează consumerul.
[Sync-ul selectiv](../docs/ATF_Workspace_Synchronization.md) păstrează
diferențele locale și interzice mirror-ul altui deployment.

## Probele deadline-ului și ownership-ul future-ului

Un deadline poate expira înainte ca transportul să fie apelat. Probele native
verifică separat cele două stări, fără să mărească bugetul de execuție.

| Boundary | Criteriu executabil |
|---|---|
| înainte de dispatch | clock controlat 11 ms pentru buget 10 ms; zero apeluri, zero attempts/history, fără răspuns și future-ul callerului rămâne incomplet |
| după dispatch | clock controlat consumă exact 10 ms prin get; un apel/attempt, o singură anulare, TIMED_OUT și fără răspuns inventat |
| diagnostice pe clock real | 20 repetări la 10 ms; calls observate decid ownership-ul, iar anularea, istoricul și snapshot-ul trebuie să corespundă acelei stări |
| cauză | TimeoutException și diagnosticul original suppressed rămân vizibile; expirarea trebuie confirmată de durata snapshot-ului |
| protecția probei | failsafe JUnit 5 s previne o probă blocată; nu schimbă deadline-ul produsului de 10 ms |

[ApiTerminalExecutionEvidenceTest](src/test/java/atf/core/http/execution/ApiTerminalExecutionEvidenceTest.java)
forțează ambele stări; [ApiDiagnosticIsolationTest](src/test/java/atf/core/http/diagnostics/ApiDiagnosticIsolationTest.java)
verifică integrarea diagnosticului. Probele externe refuză mutații fără
cancel, fără verificare înainte de dispatch și fără atașarea diagnosticului.
Implementarea Core și API-ul său rămân neschimbate; acest increment nu cere
un binar Core nou.
