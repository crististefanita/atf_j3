# ATF Speech — audit și matricea rămasă

## Pe scurt

Biblioteca publică observații tipizate pentru câmpuri, corpuri și referințe în Extent și
fallback. Assertions folosesc evaluarea unică a textului complet; preview 240
nu schimbă verdictul. Contractele sunt în [acceptanță](../../atf-test-speech/README.md)
și [ghidul operațional](../execution/ATF_Speech_Usage.md).

## SPEECH-AUDIT-01 — robustețe și măsurare dincolo de smoke

**Prioritate:** 85/100 = impact 37 + lacună 22 + lucrabil 19 + documentare 7.
**Owner:** compoziție în main-ul consumerului; renderer/regresii generice la J0.

- [ ] Măsurați publicarea artifactelor și flush-ul fără a le aduna peste intervale care deja le conțin. Load/decoder sunt deținute de [SPEECH-PERFORMANCE-02](ATF_Speech_Engine_Feedback.md#speech-performance-02--cost-repetat-și-măsurători-comparabile).
- [ ] Extindeți acoperirea numerică/logurile parțiale Whisper la toate întreruperile. Sherpa și decodorul incremental au receipt-uri terminale schema 1 cu sample-uri/timpi numerici; observația consumerului rămâne schema 3, iar receipt-ul operațional schema 2. Nu confundați schemele sau probele lor.
- [ ] Probați setup incomplet/container failure, crash și cleanup eșuat simultan. Abortul simplu și receipt persistence failure păstrează acum metadatele/cauza originală; acestea nu certifică toate combinațiile.
- [ ] Completați matricea individual/suită și renderere pentru erori de publicare, disk-full și teardown real. Nu fabricați o fază TEARDOWN goală.
- [ ] Definiți retenția/redacția operațională și accesul portabil la referințe. Un browser HTTP poate bloca file links; URI-ul complet rămâne inspectabil.
- [ ] Extindeți probele la metadatele transformărilor temporale; PTS-ul original al unui video nu este mapat din WAV.
- [x] `SpeechReportRun` folosește etichetele `Component assertions` și
  `E2E assertions` în funcție de categoria scenariului. Extent și fallback
  afișează aceleași valori așteptate și observate și același verdict.
  [Dovada etichetelor](../execution/ATF_Speech_Implementation_Journal.md#diagnostic-failures-and-report-categories)

Completitudinea sumarului și inventarul auditului au acum contracte în
[atlasul de referințe](../assessment/ATF_Speech_Reference_Study.md#coverage-și-rapoarte).
Sumarul incomplet și referințele URI/SHA pentru textele integrale au contracte livrate. Criteriul deschis de mai sus privește accesul portabil la acele referințe.

**Închidere:** fiecare verdict și măsurătoare se urmăresc până la input,
configurație și expected independent, pe ramurile declarate. Un HTML existent
nu certifică singur randarea ori execuția.

[Matrice observată](../execution/ATF_Speech_Testing.md#matricea-observată) ·
[jurnal](../execution/ATF_Speech_Implementation_Journal.md).

[Contractul de testare](../execution/ATF_Speech_Testing.md#holdout-edacc-v1) păstrează proba
pentru transcriptul complet și preview-ul de 240. Perechea activă și scope-ul
acceptanței binare sunt în [proveniența consumerului](../../library-provenance.json).
Geometria Warning și matricea erorilor au acceptanțe separate.

<a id="doc-reporting-history-01--readable-historical-acceptance"></a>
## DOC-REPORTING-HISTORY-01 — acceptare istorică lizibilă

Curățarea release-note a expus constatările pre-existing prose-governance din documentele istorice Speech și fișierele README ale proprietarului acestora. Faptele lor de execuție datate rămân înregistrări valabile; curățarea narativă este o sarcină de documentare J3, separată de publicația bibliotecii Reporting.

- [ ] Rafinați fișierele [evaluare](../assessment/ATF_Speech_Assessment.md), [captura dispozitivului](../audio/ATF_Speech_Device_Capture.md) și [jurnal de implementare](../execution/ATF_Speech_Implementation_Journal.md) și fișierele README ale proprietarului lor asociat utilizând regulile de proză existente: cel mult trei propoziții per alineat rapid-scan și fără blocuri narative dense consecutive.
- [ ] Restabiliți orientarea README lipsă și formatarea canonică Mermaid edge/legend, păstrând în același timp sensul original.
- [ ] Păstrați datele, încercările nereușite, limitele originale și acceptarea independentă device/ASR; mutați cerințele durabile în contractele de proprietar și plasați istoricul detaliat sub dezvăluire explicită.
- [ ] Verificați documentele afectate cu proza, stilul, linkul și guvernanța ancorați neschimbate în TMP; nu recreați notele per-release Reporting în documente și nu revendicați o nouă execuție de rulare.

## Selectarea pachetului Reporting

```yaml
testChanges:
  - id: J3-REPORT-ASSERTION-CATEGORY-RO
    status: ACTIVE
    base: e5f68e7377afa537ddc0d9c20e6c69027503bcb5
    expires: 2027-01-26
    reason: Verifică etichetele aserțiunilor pentru componente și E2E în ambele formate Speech.
    proof: 'mvn -B -ntp -pl atf-test-speech -am -Dtest=SpeechReportRunObservationTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-speech/src/test/java/atf/speech/acceptance/reporting/SpeechReportRunObservationTest.java
```

```yaml
testChanges:
  - id: J3-REPORTING-J35-EN
    status: ACTIVE
    base: 954b870cd7224ad1e3a5d0f1102eff8b6e55a6d8
    expires: 2027-01-16
    reason: Selectează perechea Reporting calificată de producător și verifică publicarea rapoartelor Speech.
    proof: 'mvn -B -ntp -pl atf-tests,atf-test-speech -am -Dtest=SpeechReportRunObservationTest,PreparationReportTest,SpeechWorkspaceGovernanceTest#deliveredReportingMatchesCurrentProvenance,SpeechProtectedTestChangesTest#protectedChangesHaveAnEligibleControl -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml
  - id: J3-REPORTING-J35-RO
    status: ACTIVE
    base: f3bf7148b9073455e382db64b90a1a39915855aa
    expires: 2027-01-16
    reason: Selectează perechea Reporting calificată de producător și verifică publicarea rapoartelor Speech.
    proof: 'mvn -B -ntp -pl atf-tests,atf-test-speech -am -Dtest=SpeechReportRunObservationTest,PreparationReportTest,SpeechWorkspaceGovernanceTest#deliveredReportingMatchesCurrentProvenance,SpeechProtectedTestChangesTest#protectedChangesHaveAnEligibleControl -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml
```
