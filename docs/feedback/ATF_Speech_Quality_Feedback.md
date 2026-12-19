# ATF Speech — corpus EN și validare independentă

## Pe scurt

Smoke-ul original este rezolvat pe Kroko, fără schimbarea expected-urilor sau a pragurilor. Pilotul [EdAcc V1](../audio/ATF_Speech_Holdout.md) este acum executat: 32 de surse umane, 16 vorbitori, 96 de variante corelate. Prima rulare are 94/96 de clipuri FAIL și micro-WER 48,41% / 49,68% / 53,38% pe clean / 20 dB / 10 dB. Nu există acceptanță pentru engleză conversațională generală.

## SPEECH-CORPUS-01 — de la smoke la acceptanță reprezentativă

**Prioritate:** 97/100 = impact 40 + lacună 29 + lucrabil 20 + documentare 8.
**Owner:** corpus/oracle în test-ul consumerului; evaluatorul pur în Speech.

Selecția, referințele, bytes audio și condițiile au fost fixate înaintea inferenței. Micro-WER exact, inserțiile pe empty-reference, proveniența și refuzul manifestului editat sunt contracte livrate în [Speech](../../atf-speech/README.md#micro-wer-pe-corpus) și [consumer](../../atf-test-speech/README.md#holdout-en-explicit). Nu rămân ToDo-uri de implementare. Cele două probe ritmate fixate au raw/final și PCM identice cu replay-ul accelerat.

- [ ] **Închideți review-ul acustic independent, nu încă o comparație de texte.** STM/segments/utt2spk originale confirmă toate cele 32 de referințe și intervale; cele 96 de receipt-uri se reconciliază. La edacc-06607, intervalul de 41,92 s este chiar cel upstream. Ascultați sursa integrală și atestați scope-ul interlocutorilor; o corespondență structurală nu certifică adnotarea. Nu eliminați cazul sau rescrieți expected după ASR.
- [ ] **Calificați un candidat pe development, apoi deschideți V2 o singură dată.** Selecția disjunctă, pinurile, cele 84 de variante, pregătirea explicită și gate-ul blind sunt livrate în [atlas](../assessment/ATF_Speech_Reference_Study.md). V2 are 12 surse/voci și nu a primit inferență. Lipsesc review-ul independent și un candidat justificat; existența manifestului nu închide acceptanța. V1 rămâne regresie.
- [ ] **Reduceți erorile reale, fără a masca verbatim-ul.** Diagnosticul fără punctuație de margine rămâne aproximativ 38,60% clean; cu etichetele eliminate doar diagnostic, 38,17%. Nu este acceptanță și nu schimbă EN_CASE_WHITESPACE_NFC_V1. Păstrați ezitări, negații, numere și textul integral în diagnostice.
- [ ] Extindeți pilotul de apeluri adulte cu voci slabe, muzică și zgomot ne-staționar; adăugați numere apropiate, nume și negații cu criterii pe termeni critici, stabilite înainte de tuning. WER global nu poate ascunde fifteen → fifty.
- [ ] Clarificați înaintea distribuției licența fixture-ului sintetic SAPI; proveniența generatorului nu este singură drept de redistribuire. Pentru EdAcc păstrați atribuirea CC-BY-SA și hashes ale derivatelor. Overlap-ul de antrenare al modelului rămâne necunoscut.
- [ ] Repetați împreună calitatea, continuitatea și latența pe vorbitori independenți. Două perechi ritmate nu certifică toate cazurile, p95/RSS, ore de audio sau device-uri reale. Segmentele trebuie să rămână în coordonatele audio originale.
- [ ] Extindeți comparația cu oracle extern și cazurile lungi ale evaluatorului fără a depăși bugetele declarate. Folosiți [politica de performanță](../assessment/ATF_Speech_Performance.md), cu număr de cazuri/repetări și matricea pe familii explicită.

**Închidere:** referințele sunt auditate independent, candidatul trece pragurile originale per clip și corpus pe V2 orb, iar rezultatele sunt reproductibile pe familiile declarate. Smoke-ul, codul verde și o normalizare mai permisivă nu certifică recognizerul. Nu reparăm propoziții prin reguli literale.

## Diferența Sherpa observată

Cele cinci eșecuri corelate ale vechiului profil sunt închise în smoke prin Kroko și politica explicită de text nativ. Detaliile stabile sunt în [atlas](../assessment/ATF_Speech_Sherpa_Prototype.md#formatting-and-refusal-policy); [STREAM-02](ATF_Speech_Live_Audio_Feedback.md#speech-stream-02--sesiune-persistentă-și-text-incremental-verificabil) păstrează endpointing, resurse și continuitate. Noile FAIL-uri EdAcc sunt o altă dovadă, fără a redeschide artificial vechiul defect today/to day.

Controlul tehnic verificat este arhivat în [baseline](../governance/ATF_Test_Changes_Baseline.md). Acesta validează pilotul și auditul; nu închide gate-ul ASR roșu.

## Auditul și development-ul livrate

[Atlasul de referințe/study](../assessment/ATF_Speech_Reference_Study.md) deține verificarea
32/96, selecția fără conversații comune, review-ul fără ipoteze ASR și coverage-ul
explicit al sumarului. Aceste implementări nu mai sunt ToDo-uri. Review-ul uman,
calitatea și acceptanța V2 rămân deschise.

Controlul JFK pin-uit verifică separat pragul 0,15 și ultimul token; nu
înlocuiește cazul EdAcc incert în V1 și nu condiționează continuarea de o
atestare a utilizatorului. Inventarul integral din raportul de audit are
URI/SHA și aceleași bytes ca inputul citit; preview-ul 240 rămâne prezentare.

Pe cele 48 de variante development, EOF 0,8 s are micro-WER 45,64%, iar 1,6 s
45,80%; toate clipurile depășesc 0,15. EOF 2 s are numai 22 evaluări înainte
de un exchange deadline și nu este eligibil după rata parțială. Nu măriți
timeout-ul sau padding-ul pe presupunerea că un rezultat mai lung este mai bun.
Următorul increment trebuie să testeze un candidat acustic/decoder justificat,
cu completitudine, erori critice și resurse, conform ENGINE-CHOICE-02.

<a id="whisper-dialogue-review"></a>
### Profilul de dialog și regresia pentru replica târzie

Profilul opțional `Dialogue` a recuperat ambele replici finale din
`ed-eyes-command`. WER strict a scăzut de la 44,44% în rularea anterioară cu
profilul de bază la 33,33%, peste pragul fix de 20%. Parserul de producție a
respins pozițiile care depășeau durata fișierelor `ed-safety-interruption` și
`ami-short-handoff`. Cazul AMI complet s-a încadrat în prag, cu WER de 16,67%.
Calificarea pe un corpus mai larg de dialog rămâne deschisă. [Reluarea nativă și dovezile pe caz](../execution/ATF_Speech_Implementation_Journal.md#native-dialogue-replay)

```yaml
testChanges:
  - id: J3-WHISPER-DIALOGUE-RO
    status: ACTIVE
    base: 4980710d8b5e3686d42996ce018bbfd965d11552
    expires: 2027-01-19
    reason: Verifică argumentele VAD pentru dialog, păstrarea replicilor târzii și a pozițiilor lor, precum și independența comparației cu subtitrarea publicată.
    proof: 'mvn -B -ntp -pl atf-test-speech -am -Dtest=WhisperSettingsTest,WhisperJsonTest,ElephantsDreamDialogueCorpusComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-speech/src/test/java/atf/speech/whisper/WhisperJsonTest.java
      - atf-speech/src/test/java/atf/speech/whisper/WhisperSettingsTest.java
      - atf-test-speech/src/test/java/atf/speech/tests/component/corpus/ElephantsDreamDialogueCorpusComponentTest.java
```
