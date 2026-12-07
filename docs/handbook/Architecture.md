# Arhitectură și ciclu de viață

J3 are trasee distincte pentru media finită și PCM live. Ambele produc text în engleză. Integritatea intrării, finalizarea fluxului și acuratețea acustică se verifică la granițe diferite.

<a id="ownership"></a>

## Responsabilități și direcția dependențelor

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Client["CLI și clienți"] -->|apelează| Speech["atf-speech"]
    Speech -->|deține| Adapters["Adaptoare audio și ASR"]
    Acceptance["atf-test-speech"] -.->|compune| Speech
    Acceptance -->|proiectează| Reporting["J0 Reporting"]
    Governance["atf-tests"] -.->|verifică| Acceptance
```

<details>
<summary><strong>Legendă — responsabilități și verificare</strong></summary>

- Săgețile continue arată apeluri sau responsabilități la execuție. Cele punctate arată compoziția acceptanței și controalele de guvernanță.
- Raportul operațional opțional trece printr-un port din Speech, implementat în modulul de acceptanță.
- J0 deține rendererul Reporting și regresiile generale. J3 deține observațiile și scenariul de acceptanță Speech.

</details>

<details>
<summary><strong>Referințe — implementare și contracte</strong></summary>

- [Reactor](../../pom.xml)
- [Port neutru de raportare](../../atf-speech/src/main/java/atf/speech/operation/SpeechReportPublisher.java)
- [Adaptor de raport Extent](../../atf-test-speech/src/main/java/atf/speech/acceptance/reporting/operation/ExtentSpeechReportPublisher.java)
- [Arhitectura consumatorului](../ATF_Speech_Architecture.md)

</details>

| Proprietar | Contract | Graniță |
| --- | --- | --- |
| `atf-validation` | Validare comună livrată ca sursă. | Parte din reactorul Maven. |
| `atf-speech` | Pregătire PCM, inferență, adaptoare, transcrieri și evaluare pură a calității. | Portul raportului operațional este independent de renderer. |
| `atf-test-speech` | Main conține compoziția raportului. Testele conțin JUnit, fixture-uri și oracole de referință. | Comparația JUnit stabilește verdictul de acceptanță. |
| `atf-tests` | Reguli de workspace, identitate binară, fixture-uri și verificări ale documentației. | Probele structurale stabilesc conformitatea cu regulile workspace-ului. |
| J0 | Core, Reporting, Console, Mock și Test Kit. | Cinci perechi binare fixate în POM-ul și proveniența consumatorului. |

<a id="file-contract"></a>

## Contractul pentru media finită

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    File["WAV / MP3 / MP4"] -->|validează sau decodifică| Pcm["PCM canonic"]
    Pcm -->|verifică identitatea| Profile["Profil fixat"]
    Profile -->|lansează| Native["whisper.cpp + Silero"]
    Native -->|validează JSON| Result["Transcript și dovezi"]
    Result -->|scrie| Output["TXT / JSON / Extent"]
```

<details>
<summary><strong>Legendă — pregătirea fișierului și publicare</strong></summary>

- Copia mărginită a intrării și PCM-ul canonic au dovezi de pregătire. FFmpeg este folosit pe traseul de conversie media.
- Runtime-ul nativ, modelul și artefactele profilului sunt verificate înainte de inferență. Ieșirea nativă este validată înainte de publicare.
- TXT este livrabilul obișnuit. JSON și Extent sunt ieșiri opționale pentru cititori și scopuri diferite.

</details>

<details>
<summary><strong>Referințe — implementare și contracte</strong></summary>

- [Pregătire media](../../atf-speech/src/main/java/atf/speech/media/LocalMediaPreparation.java)
- [Adaptor Whisper](../../atf-speech/src/main/java/atf/speech/whisper/WhisperCppTranscriber.java)
- [Planul ieșirilor operaționale](../../atf-speech/src/main/java/atf/speech/operation/SpeechOutputPlan.java)

</details>

- Durata audio vine din numărul de cadre PCM. Timpii pentru pregătirea media, pornirea motorului și decodare măsoară lucrări diferite.
- Fiecare apel Whisper pornește un proces într-un director extern. Timpul procesului și mărimea JSON sunt limitate de contractul adaptorului.
- Comanda operațională și traseul de fișier prin HTTP în Java folosesc aceeași pregătire media și inferență locală.

<a id="stream-contract"></a>

## Contractul sesiunii de streaming

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Source["Sursă PCM"] -->|alimentează| Session["Sesiune persistentă"]
    Session -->|emite revizii| Partial["PARTIAL"]
    Session -->|oprire verificată sau EOF| Final["FINAL"]
    Session -.->|eroare sau anulare| Abort["Abandon și eliberare"]
```

<details>
<summary><strong>Legendă — stările sesiunii și finalizarea</strong></summary>

- PARTIAL poate revizui finalul încă neconfirmat. FINAL este emis după verificările de finalizare ale intrării și motorului.
- Prototipul Windows acceptă STOP după ce granița de captură furnizează dovezile de finalizare cerute.
- O eroare de captură sau o anulare duce la eliberarea resurselor. Traseul Windows nu finalizează un prefix ca și cum întreaga captură ar fi reușit.

</details>

<details>
<summary><strong>Referințe — implementare și contracte</strong></summary>

- [Interfața sesiunii](../../atf-speech/src/main/java/atf/speech/streaming/SpeechStreamSession.java)
- [Sesiunea Sherpa nativă](../../atf-speech/src/main/java/atf/speech/sherpa/SherpaStreamSession.java)
- [Atlasul capturii Windows](../ATF_Speech_Device_Capture.md)
- [Decizia profilului de streaming](../ATF_Speech_Streaming_Decision.md)

</details>

Browserul rulează modelul EN într-un worker WASM. HTTP în Java transmite PCM către Sherpa nativ. Prototipul Windows introduce un worker WASAPI izolat înaintea motorului de recunoaștere. [Contractele interfețelor](Operations.md)

<a id="limits"></a>

## Limite tehnice deschise

| Graniță | Dovada încă necesară |
| --- | --- |
| Fișiere lungi | Segmentare în limitele resurselor și dovadă pentru durata integrală a intrării. |
| Captură fizică | Continuitate, calitatea transcriptului final și latență, verificate împreună pe un dispozitiv și o configurație identificate. |
| Motor alternativ | O comparație controlată care justifică costul de deployment înaintea introducerii unui worker Python. |

[Cerințe](../ATF_Speech_Requirements.md) · [Prototip de streaming](../ATF_Speech_Sherpa_Prototype.md) · [Decizia motorului](../ATF_Speech_Engine_Decision.md)

[Manual](../README.md) · [Prezentarea proiectului](../../README.md)
