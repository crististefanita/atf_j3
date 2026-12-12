# Captura Windows · contracte de dispozitiv și finalizare

Captura Windows explicită livrează PCM dintr-un microfon sau o sursă de redare selectată. Workerul WASAPI deține dispozitivele și resursele native. Părintele Java deține transportul, admiterea STOP și compoziția cu motorul persistent.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Device["Muncitor WASAPI"] -->|copiază| Queue["Intrare PCM"]
    Queue -->|cadre ordonate| Session["Sesiune ASR"]
    Queue -->|dovadă STOP| Gate["Controlul livrării"]
    Gate -->|permite terminarea| Session
    Gate -.->|eșec| Cancel["Anulare"]
```

<details>
<summary><strong>Legendă — responsabilități și limite</strong></summary>

- Un writer separat publică PCM. Producătorul nativ pune în coadă fără să aștepte scrieri în pipe.
- STOP verificat corelează dovada, pozițiile livrate, contoarele și SHA-256 cu intrarea ASR înainte de finish.
- Un eșec anulează prefixul existent. Nicio repornire ori reluare ascunsă nu furnizează PCM de înlocuire.

</details>

<details>
<summary><strong>Referințe — surse și probe</strong></summary>

- [Proprietatea dispozitivului](wasapi/WasapiDevice.java)
- [Granița worker–părinte](windows/WindowsPcmSource.java)
- [Compoziția ASR](LiveSpeechTranscriber.java)

</details>

| Graniță | Proprietar și contract |
| --- | --- |
| `CaptureSettings` | Sursă, ID de endpoint sau rol, cadru/coadă/buffer nativ și bugete de rulare, pornire și oprire. Profil strict. |
| `WasapiDevice` | Deține STA, captura în mod partajat, eliberarea pachetelor native și resursele COM/handle. Loopback poate deservi un ceas propriu de redare silențioasă. |
| `CaptureIngress` · `CapturePipe` | BoundedPcmBuffer și publicare separată READY/PCM. Overflow-ul respinge prefixul. |
| `CaptureWire` · `CaptureProtocol` | Cerere, READY și dovadă binare, versionate și mărginite, cu UTF-8 strict. Părintele proiectează în JSON datele binare verificate. |
| `LiveSpeechCommand` · `LiveSpeechTranscriber` | Pornire explicită, rezultate parțiale revizuibile, drain terminal și verificare înaintea FINAL compus. |

<a id="explicit-profile-and-operation"></a>

## Sursă explicită și operare

<details>
<summary><strong>Exemplu — mix de redare selectat</strong></summary>

```json
{
  "source": "SYSTEM_LOOPBACK",
  "endpointId": "",
  "role": "CONSOLE",
  "workDirectory": "C:/external/speech-runs",
  "frameSamples": 2560,
  "queueSamples": 32000,
  "nativeBufferMillis": 100,
  "maximumWallMillis": 60000,
  "startupTimeoutMillis": 10000,
  "stopTimeoutMillis": 5000
}
```

</details>

- MICROPHONE selectează intrarea. Un endpointId gol rezolvă la pornire rolul ales. CONSOLE, MULTIMEDIA și COMMUNICATIONS sunt explicite. --list enumeră fără a porni captura.
- SYSTEM_LOOPBACK selectează un endpoint de redare partajată. Furnizează un ID de redare valid sau rezolvă la pornire valoarea implicită pentru rolul declarat.
- Rulează `LiveSpeechCommand <capture.yaml> <sherpa.yaml>` pe classpath-ul rezolvat al aplicației. `Capturing` identifică endpoint-ul pregătit. Enter cere STOP și drain. Ctrl+C, stdin EOF, limita de timp sau eroarea de captură anulează.
- O rulare verificată afișează `FINAL /` și `Local evidence /`. Directorul capturii conține `live-speech-receipt.json`. Pentru un fișier TXT, folosește comanda pentru fișiere sau exportul Web.

<a id="bounded-packet-timing-diagnostics"></a>

## Integritatea și timpii pachetelor

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Packet["Pachet nativ"] -->|copiere / release| Ingress["Intrare strictă"]
    Ingress -->|terminal instantaneu| Trace["TSV diagnostic"]
    Qpc["QPC din VM"] -->|corelează| Trace
    Ingress -.->|pierdere| Fail["Eroare de captură"]
```

<details>
<summary><strong>Legendă — responsabilități și limite</strong></summary>

- Inelul de 32 de rânduri păstrează finalul diagnosticului, inclusiv pachetul respins. Nu elimină PCM.
- ACCEPTED etichetează un rezultat de intrare. Numai dovada STOP demonstrează finalizarea sursei.

</details>

<details>
<summary><strong>Referințe — surse și probe</strong></summary>

- [Trasarea pachetelor](windows/CapturePacketTrace.java)
- [Politica intrării](windows/CaptureIngress.java)
- [Verificarea dispozitivului](../../../../../../../../docs/audio/ATF_Speech_Device_Capture.md)

</details>

- Workerul nativ copiază și eliberează fiecare pachet pe firul STA. Doar flagul WASAPI SILENT autorizează PCM zero fără citirea pointerului de date.
- Primul pachet definește granița observată. Glitch-urile ulterioare, erorile de timestamp, flagurile necunoscute sau poziția nativă regresivă resping prefixul. Pozițiile repetate sunt distincte de regresiile QPC. Regresia ceasului singură nu dovedește pierderea PCM.
- Pozițiile canonice numără PCM livrat. Pozițiile brute și QPC rămân distincte după resampling. Lipsa pachetelor înseamnă sursă respinsă. Un pachet SILENT autentic contribuie eșantioane și hash.
- Implicit, cadrul are 160 ms, coada 2 s și bufferul nativ cerut 100 ms. Captura salvează bufferul efectiv. Pornirea, captura/drain, STOP, CPU-ul workerului și finalizarea ASR după verificare folosesc ceasuri distincte.
- Workerul scrie `capture-packet-trace.tsv` la eliberarea terminală. Versiunea 1 consemnează pozițiile, QPC în unități de 100 ns, flagurile, octeții și rezultatul intrării. Timpii indisponibili folosesc -1.
- La timeout de transport, păstrează cauza originală și diagnosticul terminal. O dovadă a copilului sau exit zero singur nu demonstrează că părintele a primit PCM complet. Păstrează logurile, dovezile și artefactele ASR în afara checkout-ului.

## Acceptanță fizică

Ținta declarată este un guest Windows VirtualBox cu endpoint High Definition Audio emulat. Probele din VM stabilesc granița observată. Continuitatea microfonului fizic, loopback sub sarcină și fidelitatea acustică cer încă dovezi comune. Mixul partajat acoperă redarea audibilă pe endpoint-ul selectat. Audio-ul de origine browser și diarizarea cer propriile contracte.

[Investigația în VM](../../../../../../../../docs/audio/ATF_Speech_Device_Capture.md#virtualbox-capture-investigation) · [Traseele surselor](../../../../../../../../docs/execution/ATF_Speech_Source_Workflows.md) · [Sesiuni ASR](../../streaming/README.md)
