# J3 · diagnostic host și guest

Folosește pe hostul Windows un PowerShell pe 64 de biți deja elevat pentru colectare WPR reală. Folosește exportatorul din guest după proba selectată. Planul, colectarea, exportul, continuitatea pachetelor și acceptanța acustică au rezultate distincte.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Wpr["WPR numit"] --> Host["Dovezi host"]
    VBox["VBox.log"] -->|prefix limitat| Host
    Guest["O probă guest"] -->|același ID| Review["Corelare locală"]
    Host --> Review
```

<details>
<summary><strong>Legendă — responsabilități și limite</strong></summary>

- Fiecare acțiune WPR folosește exact instanța ATFJ3Host_<GUID>. Recuperarea se limitează la același proprietar.
- ID-urile de corelare selectează experimentul. Diferențele dintre ceasurile host și guest și incertitudinea cer dovezi independente.

</details>

<details>
<summary><strong>Referințe — surse și probe</strong></summary>

- [Gazdă colecționar](Collect-HostAudioTrace.ps1)
- [Exportator guest](Export-GuestProbeEvidence.ps1)
- [Profil WPR](HostAudio.wprp)

</details>

| Proprietar | Ieșire |
| --- | --- |
| [Compoziția colectării](SpeechDiagnostics.psm1) | Colectare, recuperare și export. |
| [Funcții pentru dovezi](DiagnosticEvidence.ps1) | Căi locale, snapshot-uri read-only, hash-uri și operații native mărginite. |
| [Profil WPR](HostAudio.wprp) | Evenimente audio/glitch, context proces/fir/imagine, CSwitch, ReadyThread, DPC și ISR. |

## Pregătire și colectare pe host

<details>
<summary><strong>Comenzi — plan și colectarea unei ferestre</strong></summary>

```powershell
$vbox = 'C:\Users\Cristi\Documents\Codex\Windows 11 VM Clean\Windows 11 VM Clean\Logs\VBox.log'
$plan = Join-Path $env:TEMP ('ATF-J3-plan-' + [Guid]::NewGuid())
./Collect-HostAudioTrace.ps1 -VBoxLog $vbox -Destination $plan -PlanOnly
```

```powershell
$run = Join-Path $env:TEMP ('ATF-J3-host-' + [Guid]::NewGuid())
./Collect-HostAudioTrace.ps1 -VBoxLog $vbox -Destination $run -DurationSeconds 120
```

</details>

- Păstrează împreună cele cinci fișiere de script și profil. Folosește directoare noi pe disc fix în afara checkout-ului, pachetului și căilor VM/sursă. Căile reparse sunt refuzate. PlanOnly nu cere elevare, nu citește logul și nu pornește ETW.
- Construiește J3 în TMP înaintea probei. Fereastra host este implicit de 60 de secunde și acceptă 5–180 de secunde. Așteaptă ATF_HOST_TRACE_READY, păstrează ATF_CORRELATION_ID, apoi rulează o singură intrare guest explicită.
- Snapshot-urile acoperă VBox.log și rotațiile .1/.2/.3 înainte și după fereastră, cu lungimea inițială a handle-ului deschis, până la 64 MiB per fișier. Intrările lipsă, scurtate ori supradimensionate sunt vizibile.
- Profilul WPR în memorie cere 64 MiB pentru bufferele de sistem și 8 MiB pentru evenimente, plus overhead. Păstrează dovezile de acoperire și pierderi. Comenzile de control au termen de 60 de secunde, stdout/stderr brute și identitatea binarului WPR.

## Export guest și rulări întrerupte

<details>
<summary><strong>Comenzi — proba exactă din guest și recuperare limitată</strong></summary>

```powershell
$id = 'PASTE-THE-HOST-CORRELATION-GUID'
$export = Join-Path $env:TEMP ('ATF-J3-guest-' + [Guid]::NewGuid())
./Export-GuestProbeEvidence.ps1 -CorrelationId $id -ProbeLabel 'component.MICROPHONE' `
    -CaptureDirectory 'C:\external\device-runs\device-capture-EXACT-ID' -Destination $export
```

```powershell
./Collect-HostAudioTrace.ps1 -RecoverRunDirectory $run
```

</details>

- Furnizează exportatorului directorul exact al artefactelor. Lista permisă include cererea/comanda, dovezi wire/JSON, trasarea pachetelor, stderr și datele eșecului. PCM, înregistrările, transcripturile și modelele rămân în afara exportului.
- Recuperarea verifică tipul și schema dovezii, directorul original, instanța și hash-ul profilului. Lease-ul exclusiv refuză recuperarea cât timp colectorul e activ. Se poate opri doar o rulare incompletă eligibilă.
- RECOVERED_PARTIAL păstrează logurile anterioare și un ETL nou. O oprire eșuată încearcă anularea doar pe instanța proprie. Eliberarea neconfirmată rămâne eroare.

## Corelare și calificare

- Verifică hash-urile și ID-urile, apoi identifică instanța și pornirea VM. Tratează timpul relativ VBox, UTC, QPC host și QPC guest drept domenii distincte.
- În WPA, inspectează acoperirea prin markeri, pierderile și istoricul bufferului circular înaintea planificării și evenimentelor audio. Păstrează flagurile, pozițiile, QPC și cauza originală a pachetului guest.
- Colectarea elevată reală, calibrarea ceasurilor și analiza cauzală cer dovezi de la perechea host/guest vizată. Fixture-urile controlate stabilesc pregătirea și contractele scripturilor.

Pentru selectorul instalat, rulează [calificarea explicită pe Windows](../../../docs/execution/ATF_Speech_Testing.md#explicit-windows-qualification) fără a porni o captură.

[Comenzile WPR](https://learn.microsoft.com/en-us/windows-hardware/test/wpt/wpr-command-line-options) · [Locația logului VirtualBox](https://docs.oracle.com/en/virtualization/virtualbox/7.2/user/Troubleshooting.html)
