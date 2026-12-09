<a id="sherpa--worker-nativ-persistent"></a>
# Sherpa · lucrător nativ persistent

SherpaStreamEngine deține o JVM externă cu motorul EN și resursele de formatare fixate. Păstrează modelele încărcate și creează un flux nativ nou pentru fiecare sesiune serială. Profilul de text nativ a trecut smoke-ul inițial. Holdout-ul reprezentativ rămâne deschis.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Open["OPEN"] -->|PCM / revizie| Open
    Open -->|finish validat| Final["FINAL"]
    Open -->|anulare sau close| Cancel["Anulat"]
    Open -.->|schimb eșuat| Failed["Eșuat"]
```

<details>
<summary><strong>Legendă — responsabilități și limite</strong></summary>

- Finish validează textul terminal și dovada. Anularea eliberează fluxul nativ fără publicarea prefixului.
- Un schimb incert invalidează proprietarul. Eliberarea păstrează eroarea originală și diagnosticul mărginit.

</details>

<details>
<summary><strong>Referințe — surse și probe</strong></summary>

- [Motor](SherpaStreamEngine.java)
- [Sesiune](SherpaStreamSession.java)
- [Protocol](WorkerProtocol.java)

</details>

| Clasă | Responsabilitate |
| --- | --- |
| `SherpaSettings` · `PinnedSpeechFile` | Profiluri tipizate, compatibilitate, căi, hash-uri și bugete. |
| `SherpaStreamEngine` · `SherpaStreamSession` | Proprietar încărcat, excluderea sesiunilor concurente, PCM contiguu, revizii, buget de artefacte și dovadă. |
| `SherpaWorkerConnection` · `WorkerProtocol` | Proces, pipe-uri mărginite, termene și cereri/răspunsuri JSONL UTF-8 stricte. |
| `SherpaWorkerMain` | Pornire SDK/JNI și eliberarea resurselor native. |
| `SherpaTextFormatter` · `FinalTextIntegrity` | Mod nativ/restaurare și capitalizare/punctuație cu granițele cuvintelor păstrate. |

## Selecția modelului și pornirea

| Profil | Selecție nativă |
| --- | --- |
| 1 / 2 | AUTO moștenit. modelType absent migrează la AUTO înaintea mapării stricte. |
| 3 | modelType exact obligatoriu. Refuză AUTO, null, numere ordinale, nume necunoscute sau cu spațiere alterată. |

- Kroko declară ZIPFORMER2. Ambele JVM verifică fiecare pin. Metadatele consemnează declarația. Constructorii Java vechi folosesc AUTO sau dovezi explicit nespecificate.
- Copilul primește JSON canonic mărginit la 65536 de octeți. Câmpurile duplicate sau necunoscute, coerciția scalară, câmpurile lipsă sau null, trunchierea și tokenurile suplimentare sunt refuzate. Migrarea YAML rămâne la părinte.
- READY confirmă pornirea într-un singur buget monoton. Schimburile folosesc același termen pentru codare, scriere în pipe și parsarea răspunsului. Firele platformă dedicate din Java 21 izolează pipe-urile Windows blocante.
- WorkerStartupTrace consemnează faze mărginite și nanosecunde relative la worker. Ultima fază oferă diagnostic. CLOSE reține overflow-ul tardiv sau eliberarea incertă.
- Schema 2 folosește text nativ. Schema 1 păstrează politica de restaurare cu opt pinuri. Formatarea păstrează textul brut și granițele cuvintelor. Beam search a fost respins după inserții pe audio fără vorbire.

[Portul sesiunii](../streaming/README.md) · [Profil, probe și timpi în VM](../../../../../../../docs/assessment/ATF_Speech_Sherpa_Prototype.md#guest-startup-investigation)
