# ATF J3 — guvernanță

## Pe scurt

Guvernanța protejează catalogul J3, boundary-urile și corpusul livrat.
Nu importă acceptanța produsului sau infrastructura J0/J2.

| Guard | Protejează |
|---|---|
| `SpeechWorkspaceGovernanceTest` | exact opt module, independența production/JUnit/Reporting, hash-urile J6 și linkurile locale |
| `SpeechCorpusGovernanceTest` | inventarul WAV, hash-uri, dimensiuni, proveniență, split smoke, lansarea nativă explicită și assertion-uri auditate în component/E2E/probe |

Modelele și executabilele native nu sunt livrabile source. Singurele WAV-uri
versionate sunt fixture-urile mici declarate în manifest.
Nu se relaxează guard-urile existente pentru a ascunde o regresie.

Guard-ul Markdown verifică fișierele țintă, nu ancorele, proza sau randarea
diagramelor. [Jurnalul](../docs/ATF_Speech_Implementation_Journal.md) și
[feedback-ul](../docs/feedback/README.md) separă dovezile și restanțele.
