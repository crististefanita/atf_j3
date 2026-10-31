# ATF Speech — evidence acustic și raport auditabil

## Pe scurt

Adaptorul consumerului publică source, audio/model hashes și comparația
reference/transcript cu S/D/I și denominator. Intervalele și observațiile complete
sunt în JSON extern. Componentele și E2E-ul au selecții individual/suite,
cu Extent și fallback. Contractul stabil este în
[README-ul acceptanței](../../atf-test-speech/README.md).

FAIL-ul unei referințe greșite și ERROR/FAIL-ul tăcerii sunt păstrate; nu mai
cerem din nou existența unui artifact negativ sau a adaptorului real.

## SPEECH-AUDIT-01 — matricea și timing-ul rămase

**Prioritate:** 85/100 = impact 37 + lacună 22 + lucrabil 19 + documentare 7.
**Owner:** compoziția în `atf-test-speech/src/main`, probele în test.
Rendererul și regresiile generice rămân în J0.

- [ ] Adăugați comparațiile câmpurilor critice și proiecția empty-reference pentru un rezultat acustic valid; acum tăcerea este refuzată înaintea evaluării.
- [ ] Separați load, inferență/decodare, artifact publication și report flush. Timpul nativ actual include încărcarea rece și nu reprezintă confidence.
- [ ] Arătați TEARDOWN numai când cleanup-ul este executat și măsurat; nu fabricați o fază goală pentru simetrie vizuală.
- [ ] Extindeți controlul simplu de abort la setup incomplet, crash și cleanup eșuat simultan; cauza primară și cele secundare trebuie să rămână inspectabile. Abortul simplu are deja probe individuale și diagnosticul EXECUTION_ABORTED.
- [ ] Completați toate combinațiile lipsă din matricea lansare/renderer pe stările FAIL/SKIP și eroare de publicare; matricea actuală este în ghidul de testare.
- [ ] Probați transcript nativ lung și accesul la artifactul complet; fixture-ul textual demonstrează limita 240, dar nu acoperă un rezultat acustic lung.
- [ ] Versionați observațiile JSON existente și extindeți-le la toate eșecurile, inclusiv timeout/output limit, cu intervale numerice și proveniență; acum succesul și guard-ul explicit au observații, iar alte erori păstrează diagnostic/artifact brut.
- [ ] Probați retenția și redactarea transcripturilor operaționale; raw complet și preview redactat au scopuri și politici diferite.
- [ ] La orice modificare de compoziție, refaceți auditul TAB pe output nou: expand/collapse, tastatură, scroll, ultimul rând și corelare Fails → test.
- [ ] Păstrați un ID scurt și o referință completă de artifact în erori: preview-ul diagnostic de 240 poate ascunde finalul căii absolute. Nu măriți limita pentru a substitui un canal typed de referințe.

**Închidere:** fiecare verdict și măsurătoare se urmăresc până la input,
configurație și expected independent, pe matricea declarată; existența unui
HTML nu substituie proba de randare sau de execuție.

## SPEECH-EVIDENCE-02 — observații vizibile fără transport

**Prioritate:** 90/100 = impact 36 + lacună 27 + lucrabil 19 + documentare 8.
**Owner:** API/renderer și regresii generice în J0; J3 rămâne consumer.

Auditul TAB a demonstrat că `Phase.detail` nu afișează metadatele speech.
Contractul J6 îl declară context intern. Comparația transcrierii este publicată
prin assertion-step, fără reevaluare; restul observațiilor sunt în JSON extern.

- [ ] Adăugați la owner un canal public typed pentru câmpuri/corp/artifact fără transport, cu capabilitate declarată și proiecție Extent/fallback.
- [ ] Nu transformați contextul intern în log public și nu inventați HTTP requests ori assertions tautologice pentru simple observații.
- [ ] Probați două invocări parametrizate cu date diferite, text lung, redactare, tastatură și accesul până la ultimul rând.
- [ ] Livrați și verificați JAR/POM nou numai după regresiile J0 și acceptanțele distincte J1/J2/J3.

Feedback-ul este înregistrat și în `atf_j0/docs/feedback/ATF_Reporting_Feedback.md`,
sub REPORT-PUBLIC-API-43. `acceptance-observation.json` rămâne dovadă completă
externă; existența sa nu certifică afișarea tuturor metadatelor în HTML.
