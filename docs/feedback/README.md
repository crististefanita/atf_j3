# ATF J3 · feedback activ pentru Speech

Fiecare criteriu aparține unui proprietar de contract și numește dovada încă necesară. Prioritățile ordonează lucrul fără să înlocuiască pragurile de acceptanță.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Observation["Rezultat observat"] -->|triere| Owner["Proprietar de contract"]
    Owner -->|definește| Check["Dovada de închidere"]
    Check -->|consemnează| Journal["Jurnal"]
```

<details>
<summary><strong>Legendă — responsabilități și limite</strong></summary>

- Reproducerea sau eșecul rămâne legat de dovada originală. Închiderea criteriului cere proba declarată.
- Defectele bibliotecilor comune merg la J0. Integrarea specifică Speech rămâne la J3.

</details>

<details>
<summary><strong>Referințe — surse și probe</strong></summary>

- [Cerințe](../architecture/ATF_Speech_Requirements.md)
- [Proprietarii bibliotecilor](../../lib/README.md)
- [Jurnal de implementare](../execution/ATF_Speech_Implementation_Journal.md)

</details>

| Ordine | Criteriu | Prioritate /100 | Dovada rămasă |
| --- | --- | --- | --- |
| 1 | [YouTube live](ATF_Speech_Live_Audio_Feedback.md#speech-source-live-03--acceptanță-youtube-live) | 99 | Previzualizarea pe pipe există. Verifică o transmisie reală, continuitatea și poziția față de live edge. |
| 2 | [Microfon și continuitate](ATF_Speech_Live_Audio_Feedback.md#speech-microphone-01--captură-și-transcript-final-fără-pierderi-ascunse) | 98 | PCM-ul este verificat înainte de FINAL. Acceptanța fizică cere împreună continuitate, calitate și latență. |
| 3 | [Benchmark de model](ATF_Speech_Engine_Feedback.md#speech-engine-choice-02--default-pe-holdout) | 98 | Califică un candidat pe date de dezvoltare și protejează V2 orb de reglaj. |
| 4 | [Corpus și oracol](ATF_Speech_Quality_Feedback.md#speech-corpus-01--de-la-smoke-la-acceptanță-reprezentativă) | 97 | Auditul structural acoperă 32/96. La [reluarea dialogurilor](ATF_Speech_Quality_Feedback.md#whisper-dialogue-review), un fragment din șase s-a încadrat în prag. Revizia semantică, alegerea candidatului și acceptanța V2 oarbă rămân deschise. |
| 5 | [Fișiere lungi și resurse](ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar) | 95 | Demonstrează planificarea adaptivă și îmbinarea fără pierderi pe durata completă. |
| 6 | [Sesiune în timp real](ATF_Speech_Live_Audio_Feedback.md#speech-stream-02--sesiune-persistentă-și-text-incremental-verificabil) | 94 | Smoke-ul Kroko a trecut și 5 eșecuri anterioare au fost remediate. Verifică endpointing, holdout și calitatea/latența continuă. |
| 7 | [Distribuție și publicare](ATF_Speech_Usability_Feedback.md#speech-ux-02--distribuție-publicare-și-operare-reproductibilă) | 92 | Califică lansatorul împachetat, erorile parțiale, PTS și retenția. |
| 8 | [Prezența vorbirii](ATF_Speech_Engine_Feedback.md#speech-silence-02--robustețe-dincolo-de-smoke) | 91 | Probează muzică, zgomote și rezultate fals negative pe vorbitori diferiți. |
| 9 | [Performanță repetabilă](ATF_Speech_Engine_Feedback.md#speech-performance-02--cost-repetat-și-măsurători-comparabile) | 90 | Măsoară costurile sesiunii, workerului și procesului cu ceasuri comparabile. |
| 10 | [Robustețea motorului](ATF_Speech_Engine_Feedback.md#speech-engine-01--integrarea-rămasă-după-pcm-canonic) | 88 | Păstrează diagnosticul fazelor de pornire și dovezile pentru izolarea procesului, containment și concurență. |
| 11 | [Dovezile scripturilor de diagnostic](ATF_Speech_Engineering_Feedback.md#speech-diagnostics-03--retain-failed-script-contract-evidence) | 87 | Dovezile de eșec se păstrează după curățarea JUnit. Măsoară pornirea sub sarcina reactorului și verifică selectorul WPR instalat în mod read-only. |
| 12 | [Schimbările de vorbitor](ATF_Speech_Live_Audio_Feedback.md#speech-speaker-01--schimbarea-vocii-și-segment-nou) | 86 | Califică detectorul local în engleză, referința independentă cu mai mulți vorbitori, pragurile și costul măsurat. |
| 13 | [Auditul eșecurilor și timpilor](ATF_Speech_Reporting_Feedback.md#speech-audit-01--robustețe-și-măsurare-dincolo-de-smoke) | 85 | Probează publicarea, flush-ul și erorile simultane. |
| 14 | [Responsabilitățile implementării](ATF_Speech_Engineering_Feedback.md#speech-oop-02--separați-noile-motive-de-schimbare-înainte-de-chunking) | 82 | Fă orchestrarea injectabilă înainte de segmentare. Dovada și proiecția au deja proprietari separați. |
| 15 | [Guvernanță](ATF_Speech_Engineering_Feedback.md#speech-governance-02--un-guard-verde-trebuie-să-aibă-un-scope-precis) | 78 | Validează fidelitatea factuală, ONNX și ramurile de publicare. Controalele pentru ancore, tabele și audit minim sunt livrate. |
| 16 | [iOS — amânat](ATF_Speech_Interface_Feedback.md#ios-deferred) | 1 | Reia evaluarea când iOS revine pe lista de lucru activă. |

## Reconciliere și responsabilități

- [Sesiunile Web cumulative](ATF_Speech_Interface_Feedback.md#speech-web-01--sesiuni-cumulative-și-controale-explicite) sunt livrate pentru ciclul de viață al interfeței. Acceptanța fizică și cea acustică rămân deschise.
- [Verificarea ieșirii la închiderea procesului și verificările raportului canonic](../execution/ATF_Speech_Implementation_Journal.md#process-and-report-checks) sunt livrate cu probe de regresie.
- Validation strictă și CONFIG-02, MEDIA-AUDIT-03 și WER-02 au contracte și acceptanțe distincte. SILENCE-01, EVIDENCE-02 și comanda de fișier din UX-01 au contracte livrate.
- SPEAKER-01 urmărește detecția schimbării de vorbitor. Verifică separat vorbitorul și punctuația și păstrează pragurile declarate ale transcrierii.
- Ia în calcul Python după ce o comparație controlată demonstrează un avantaj de deployment. Captura fizică cere împreună continuitate nativă, calitatea transcriptului și latență.
- Păstrează fișierele de feedback cu criterii deschise. Consultă evaluarea pentru scoruri istorice și jurnalul pentru domeniul probelor originale, eșecuri și dovezi ulterioare.

[Contractul Validation](../../atf-validation/README.md#contract-json-și-subset-de-schemă) · [Feedback pentru interfață](ATF_Speech_Interface_Feedback.md) · [Evaluare](../assessment/ATF_Speech_Assessment.md) · [Testare](../execution/ATF_Speech_Testing.md)
