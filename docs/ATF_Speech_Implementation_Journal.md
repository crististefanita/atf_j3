# ATF Speech — jurnal de implementare și reconciliere

## Pe scurt

Jurnalul păstrează deciziile și probele incrementelor. Contractele stabile
aparțin README-urilor ownerilor; lacunele active aparțin
[feedback-ului](feedback/README.md). Niciun PASS de fixture nu închide ASR-ul real.

## 2026-10-31 — fișier real, proces nativ și colecție component

| Boundary | Schimbare / dovadă | Stare |
|---|---|---|
| surse | staging TMP propriu, baseline live și sync hash pentru cele 296 de fișiere comune | verificat înainte de promovare |
| runtime | pachet oficial b5454 / 1.9.5 și base.en fixate prin SHA-256; scriptul a fost executat într-o cale cu spații | pregătire verificată |
| fișier | WAV strict, limite, snapshot mărginit și hash | unit/component |
| engine | argumente fără shell, configurație strictă, version probe, proces, parser JSON și evidence | implementat |
| lifecycle | stdout/stderr concurente, output limit, timeout și interrupt cu un proces copil real | unit |
| corpus | JFK 11 s, SAPI 4,47 s și tăcere 2 s; expected și praguri fixate înainte de inferență | smoke, fără holdout |
| calitate | cele două fișiere cu vorbire au fost transcrise exact | WER 0 pe fiecare |
| tăcere | motorul produce [BLANK_AUDIO], 0–10000 ms pentru un input de 2000 ms; parserul refuză | E2E ERROR/FAIL; SPEECH-SILENCE-01 deschis |
| audit negativ | referință deliberat greșită produce FAIL; refuzul JSON invalid are componentă separată | fără transformarea bug-ului acustic în PASS |
| abort controlat | diagnosticul SKIP folosește EXECUTION_ABORTED; controlul nu devine FAIL sau PASS | probă individuală Extent/fallback |
| Reporting | component/E2E, individual/suite, Extent/fallback, câte un HTML per owner | matrice explicită în ghidul de testare |
| audit TAB | comparație de transcript vizibilă, expand/collapse cu tastatura, scroll până la ultimul rând, două celule de exact 240 și corelare Fails → diagnostic | verificate pe artifacte noi Extent/fallback |

Cele 77 de execuții deterministe ale incrementului au trecut, inclusiv zece repetări ale regresiei de cleanup.
Cazurile native se raportează separat: E2E-ul complet are două PASS și un
ERROR/FAIL; proba de referință greșită trebuie să fie FAIL.
Modelul, executabilele, logurile și rapoartele rămân în TMP.

<details>
<summary><strong>Decizii și limite care nu trebuie pierdute</strong></summary>

- `base.en` a fost ales ca profil de integrare CPU înaintea rulării; nu înlocuiește benchmark-ul `small.en` / Distil / alte motoare.
- Tăcerea nu este ascunsă prin filtrarea textului sau ajustarea timestamp-urilor.
- Guard-ul de refuz verde demonstrează contractul parserului, nu un transcript corect pentru tăcere.
- Auditul TAB a arătat că `Phase.detail` este context intern J6, nu evidence public. Comparația transcrierii folosește acum assertion-step, cu verdictul `TranscriptAssessment` calculat o singură dată; observațiile complete sunt în `acceptance-observation.json` extern.
- Cerința unui canal public non-transport a fost ridicată și la owner, în `atf_j0/docs/feedback/ATF_Reporting_Feedback.md`, sub REPORT-PUBLIC-API-43. Nu se modifică J6 și nu se fabrică request-uri HTTP.
- Cleanup-ul copiilor observați este probat; containment-ul copiilor detașați foarte rapid rămâne deschis.
- O repetare a surprins o cursă Windows la cleanup după output overflow: procesul era raportat mort, dar CWD rămânea blocat. Se așteaptă explicit terminarea și drain-urile; regresia repetă de zece ori și verifică eliberarea directorului înainte de return.
- Timed waitFor din JDK-ul Windows poate întoarce la publicarea exit-code-ului; verificarea sursei JDK locale și regresia au cerut un wait nativ netemporizat, executat pe virtual thread cu așteptare bounded a callerului. Prima încercare cu timed wait nu a închis cursa.
- Sync-ul periodic a reconciliat trei fișiere Core din J0: POM independent și două clase de teste cu deadline determinist. Cele 15 cazuri Core afectate au trecut; sursa production Core este neschimbată.
- Numărul modulelor rămâne opt, iar Reporting J6 și proveniența sa istorică rămân neschimbate.
- O eroare de cale a staging-ului a creat opt fișiere într-un director nou din demo2; au fost mutate în TMP și directoarele eliminate numai după verificarea că erau goale.
- Audio-ul de test este inclus în source; capturile și transcripturile operaționale rămân externe.
- Guvernanța verifică folosirea API-urilor de assertion auditat în component/E2E/probe; assertion-urile JUnit simple rămân permise în unit tests. Refuzurile WAV folosesc și ele assertThrows auditat.

</details>

## Regula de actualizare

La fiecare increment: recitește codul live, capturează baseline-ul, fixează
expected/pragurile înaintea inferenței, rulează proba minimă, inspectează raportul
nou, actualizează ownerul și apoi elimină numai criteriile de feedback demonstrate.
Un raport verde parțial nu închide un criteriu cu familii rămase roșii.

[Build și promovare](ATF_Build_And_Execution_Safety.md) ·
[sincronizare](ATF_Workspace_Synchronization.md) ·
[testare](ATF_Speech_Testing.md).
