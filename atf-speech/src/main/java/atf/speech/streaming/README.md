# Streaming Speech · contract public

Pachetul definește API-ul incremental independent de renderer. Adaptoarele furnizează PCM. Apelanții dețin motorul, referințele și acceptanța calității.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Pcm["PCM contiguu"] -->|accept| Session["Sesiune"]
    Session --> PARTIAL
    Session -->|finish| FINAL
    Session -.->|cancel| Cancelled["Anulată"]
```

<details>
<summary><strong>Legendă — responsabilități și limite</strong></summary>

- Fiecare PARTIAL înlocuiește snapshot-ul anterior. Doar finish explicit întoarce transcriptul final.
- Închiderea sesiunii nefinalizate anulează prefixul. Apelantul păstrează motorul încărcat.

</details>

<details>
<summary><strong>Referințe — surse și probe</strong></summary>

- [Portul sesiunii](SpeechStreamSession.java)
- [Adaptor nativ](../sherpa/README.md)

</details>

| Contract | Semnificație |
| --- | --- |
| `SpeechStreamEngine` | Motor încărcat, cu sesiuni independente și seriale. |
| `SpeechStreamSession.accept` | PCM original cu poziție exactă și PARTIAL complet, revizuibil. |
| `SpeechStreamSession.finish` | EOF explicit și un singur StreamingTranscript complet. |
| `StreamUpdate` | ID sesiune, revizie monotonă, eșantioane originale confirmate, text și decalajul emiterii. |
| `StreamEvidence` | Amprente pentru intrare, politică și artefacte, padding și timpi de pornire/sesiune/finalizare/formatare. |
| `StreamingFileTranscriber` | Snapshot WAV verificat și mărginit prin același port. |
| `StreamingReplayResult` | Mod replay, identitatea WAV, primul text parțial nevid și dovada finală pe ceasul post-OPEN. |

## Timpi și responsabilități

- Replay-ul ritmat așteaptă momentul ultimului eșantion din fiecare cadru. Înregistrează decalajul media și întârzierea. Ultimul cadru scurt păstrează octeții exacți. Padding-ul nativ este separat de eșantioanele originale.
- Replay-ul accelerat măsoară debitul și continuitatea. Metricile live de scadență și EOF-tail lipsesc. În lipsa rezultatelor parțiale nevide, observația primului text lipsește.
- Ceasul post-OPEN include dovada de finalizare. Măsurarea sesiunii pornește mai devreme. Raportarea, publicarea și închiderea sursei sunt în afara replay-ului.
- StreamEvidence conține selecția declarată a modelului și politica textului final, inclusiv AUTO moștenit ori valoarea explicit nespecificată din constructor. Acceptanța acustică cere referință independentă.

[Profil operațional și limite](../../../../../../../docs/assessment/ATF_Speech_Sherpa_Prototype.md)
