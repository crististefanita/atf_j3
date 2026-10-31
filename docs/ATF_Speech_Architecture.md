# ATF Speech — arhitectură și ownership

## Pe scurt

`atf-speech` deține fișierul PCM, adaptorul whisper.cpp și evaluarea pură.
`atf-test-speech` compune produsul cu Kit și JAR-ul Reporting.
JUnit și fixture-urile rămân în source-set-ul de test. Catalogul are opt module.

## Traseul contractelor

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    File["WAV + limite"] -->|capturează| Snapshot["Input + SHA"]
    Pin["Runtime + model"] -->|verifică hash| Engine["Proces local"]
    Snapshot -->|argumente separate| Engine
    Engine -->|validează JSON| Result["Transcript + evidence"]
    Result -->|evaluează| Oracle["Referință + WER"]
    Oracle -->|publică verdict| Report["Reporting JAR"]
```

<details>
<summary><strong>Legendă — responsabilități și refuzuri</strong></summary>

- Fișierul original nu se modifică; snapshot-ul mărginit previne schimbarea accidentală a intrării între validare și procesare.
- Procesul primește argumente separate, fără shell; stdout/stderr și JSON au bugete.
- Parserul refuză output incomplet, limbă/task/model străine și intervale imposibile.
- Referința nu este produsă de recognizer; rendererul primește verdicturi deja evaluate.
- `TranscriptAssessment` calculează o singură dată WER și acceptanța; JUnit și assertion-step reutilizează rezultatul.
- Proveniența fixture și inferența locală rămân distincte.

</details>

| Owner | Contract implementat | Limită rămasă |
|---|---|---|
| `atf-speech` | PCM, configurație strictă, proces, JSON, evidence și WER | alte formate, VAD, load/inference separat și worker persistent |
| `atf-test-speech/src/main` | compoziție report și observații speech | publicare/flush și scenarii de cleanup simultan |
| `atf-test-speech/src/test` | JUnit, corpus smoke, componente, E2E și probe negative | corpus reprezentativ, holdout și microphone |
| `atf-test-kit` | clasificare, assertion audit, scope, timing și notificare | primitive neutre numai când reutilizarea este demonstrată |
| `atf-tests` | catalog, boundaries, integritate J6, corpus și linkuri | guvernanța semantică a documentației |
| J0 Reporting | renderer și regresii generice | orice defect comun de randare |

## Lifecycle și timp

Fiecare transcriere deține un director extern și un proces proaspăt.
Runtime-ul și modelul se verifică înainte de lansare; bibliotecile sistemului
de operare rămân dependențe ale platformei, nu hash-uri furnizate de J3.

Cleanup-ul termină procesul și descendenții observați. Testele probează un copil
real, timeout și interrupt; nu demonstrează containment Windows Job Object
pentru copii detașați foarte rapid. Bugetul JSON este verificat periodic și
înainte de parsare; nu este o cotă de disc impusă de sistemul de operare.

Procesul include încărcarea rece. Durata audio vine din frame-uri, iar
validarea, version probe, process și parsing au surse distincte.
Faza JUnit nu este confidence sau timp pur de inferență.

J6 afișează comparația transcrierii prin assertion-step. Observațiile complete
și intervalele sunt păstrate în JSON extern; `Phase.detail` este context intern,
nu publicare vizibilă. Canalul public non-transport este feedback la ownerul J0.

## Starea acceptanței

Cele două mostre cu vorbire au WER 0 pe profilul smoke. Pentru tăcere,
output-ul nativ are `[BLANK_AUDIO]` și segment 0–10000 ms într-un WAV de 2000 ms;
parserul îl refuză. [Feedback-ul](feedback/ATF_Speech_Engine_Feedback.md)
ține această problemă deschisă; [jurnalul](ATF_Speech_Implementation_Journal.md)
păstrează proba și selecțiile reproductibile.
