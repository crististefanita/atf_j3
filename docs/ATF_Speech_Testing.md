# ATF Speech — niveluri de dovadă și lansare

## Pe scurt

Componentele deterministe validează contracte fără model.
E2E-ul explicit citește WAV-uri și rulează whisper.cpp local.
Cele două clipuri cu vorbire trec; tăcerea rămâne ERROR/FAIL și este urmărită în feedback.

| Nivel | Selecție | Limită |
|---|---|---|
| unit | WER, PCM, config, integritate, proces și JSON | fără model; procesele Java auxiliare probează lifecycle, nu ASR |
| component | `SpeechFileComponentSuite` | șapte cazuri, inclusiv cele trei WAV-uri, fără inferență |
| component nativ | `SpeechSilenceGuardComponentTest` | confirmă refuzul output-ului invalid al pinului smoke, nu acceptanța tăcerii |
| E2E | `SpeechFileE2eTest` / `SpeechFileE2eSuite` | trei fișiere reale: două PASS, un ERROR/FAIL |
| probă negativă | `SpeechWrongReferenceProbe` | comparație deliberat greșită; FAIL și exit Maven non-zero sunt obligatorii |
| abort controlat | `SpeechAbortProbe` | prerequisite verificat, apoi SKIP cu Abort reason; nu certifică ASR |
| microfon | neimplementat | captură/replay/VAD/device explicit, fără UI de produs |

## Componente fără model

Dintr-un staging TMP cu JDK 21 și Maven:

```powershell
mvn -B -N validate
mvn -B "-Dtest=WordErrorRateTest,TranscriptAssessmentTest,SpeechObservationTest,PcmWaveFileTest,WhisperSettingsTest,RuntimeIntegrityTest,NativeProcessTest,WhisperJsonTest,SpeechFileComponentSuite,SpeechWorkspaceGovernanceTest,SpeechCorpusGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.report.directory=C:/TEMP/j3-component" test
```

Pentru o clasă individuală: `PcmFileComponentTest` sau
`SpeechBootstrapComponentTest`. `SpeechFileComponentSuite` agregă ambele clase
într-un singur HTML; `SpeechBootstrapComponentSuite` păstrează selecția inițială.

## Inferență reală, explicită

[Pregătește runtime-ul](../tools/speech/README.md) într-un director extern nou,
apoi folosește calea absolută a configurației generate:

```powershell
mvn -B "-Dtest=SpeechFileE2eSuite" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.native=true" "-Datf.speech.config=C:/TEMP/j3-runtime/runtime.yaml" "-Datf.speech.report.directory=C:/TEMP/j3-e2e" test
```

Pentru individual selectează `SpeechFileE2eTest`. Pentru controlul negativ
selectează `SpeechWrongReferenceProbe`; pentru refuzul observat pe tăcere
selectează `SpeechSilenceGuardComponentTest`. Acesta din urmă este legat de
pinul smoke `base.en`; nu se folosește ca oracol al tuturor modelelor.

Suita E2E completă **iese momentan non-zero**, din cauza tăcerii.
Nu există `ignoreFailures` sau conversie a acestui rezultat în PASS.
După rezolvare, acceptanța cere zero FAIL/ERROR pe toate cele trei fișiere.

<details>
<summary><strong>IntelliJ, renderer și path</strong></summary>

- Importul Maven și bootstrap-ul JAR-ului J6 preced lansarea directă JUnit.
- Clasa/suita folosește aceeași extensie; la E2E se adaugă explicit VM options `-Datf.speech.native=true`, configurația și directorul raportului.
- `-Datf.speech.report.renderer=FALLBACK` alege rendererul HTML alternativ.
- `ATF_REPORT_PATH=` apare cu calea absolută numai după close/flush reușit.
- Build-urile agentului rămân în TMP; fiecare rulare alege output propriu.

</details>

## Matricea observată a incrementului

| Selecție | Renderer / lansare | Rezultat observat |
|---|---|---|
| component suite | Extent, suite | 7 PASS, 1 HTML |
| PCM component | Extent, individual | 4 PASS, 1 HTML |
| component suite | fallback, suite | 7 PASS, 1 HTML |
| E2E toate fișierele | Extent, suite | 2 PASS + 1 ERROR/FAIL, 1 HTML |
| E2E toate fișierele | fallback, individual | 2 PASS + 1 ERROR/FAIL, 1 HTML |
| silence guard | Extent, individual | 1 PASS de refuz, 1 HTML |
| wrong reference probe | Extent, individual | 1 FAIL intenționat, 1 HTML |
| abort probe | Extent/fallback, individual | 1 SKIP intenționat per lansare, 1 HTML per owner |

Această matrice certifică probele enumerate, nu toate combinațiile posibile
de renderer, abort, teardown sau motor. [Jurnalul](ATF_Speech_Implementation_Journal.md)
ține continuitatea; output-urile și capturile rămân în TMP.

## WER și expected independent

- Politica `EN_CASE_WHITESPACE_NFC_V1`: NFC, lowercase ROOT, trim și whitespace ASCII.
- Punctuația, numerele, apostrofurile și cuvintele nu se rescriu.
- WER = (S+D+I)/cuvintele referinței; nu este confidence și poate depăși 100%.
- Pentru referință goală rata lipsește; inserțiile sunt verificate separat.
- Egalitățile de cost preferă diagonala, apoi ștergerea, apoi inserția.
- Limite: 10.000 cuvinte/text și 4.000.000 celule; refuz peste buget, fără trunchiere.
- `manifest.json` fixează expected și pragurile înaintea inferenței.

[JiWER](https://jitsi.github.io/jiwer/) este un oracle extern posibil; cross-check-ul
complet rămâne deschis. Convenția sa numerică pentru empty reference diferă de
rata absentă J3 și trebuie tratată explicit.

## Matricea rămasă

Zgomot/muzică, accente variate, numere/nume/negații, alte formate,
audio lung/chunk boundaries, holdout, repeated cold/warm, peak process-tree RSS,
abort/cleanup simultan și microfonul sunt în [feedback](feedback/README.md).
Un smoke mic nu stabilește un SLA sau o notă generală de acuratețe.
