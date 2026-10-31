# ATF Speech — niveluri de dovadă și lansare

## Pe scurt

Unit-urile păstrează JUnit obișnuit. Componentele și E2E-ul folosesc assertions
auditabile, colapsabile, cu preview 240; textul complet precede evaluarea și
preview-ul. Reporting are regresiile sale la J0, ca bibliotecă distinctă.

| Nivel | Selecție | Dovadă și limită |
|---|---|---|
| unit | WER, PCM, config, pinning, proces, JSON, replay, output plan și UTF-8 | fără ASR/device; procesele Java auxiliare probează lifecycle/CLI |
| component fără model | `SpeechFileComponentSuite` | 10 cazuri, 2 clase, 6 WAV-uri și refuzuri; un singur HTML |
| component nativ | `SpeechSilenceGuardComponentTest` | 2 cazuri: tăcere/zgomot, zero inserții și zero segmente |
| component media | `MediaFileComponentTest` | 6 cazuri: MP4, MP3, WAV stereo, no-audio, corupție și profil lipsă; fără ASR |
| E2E audio | `SpeechFileE2eTest` / `SpeechFileE2eSuite` | 6 fișiere reale; include voce atenuată și pauze, cu pragurile originale |
| E2E media | `MediaTranscriptionE2eTest` | MP4 → PCM → text, referință independentă și proveniență |
| control FAIL | `SpeechWrongReferenceProbe` | un FAIL, fără ERROR, exit Maven non-zero obligatoriu |
| control SKIP | `SpeechAbortProbe` | un SKIP și Abort reason; metadate inclusiv fără TEST BODY |
| operațional | scriptul `Transcribe-Speech.ps1` | TXT/JSON și Extent INFO; nu este test de acuratețe fără oracle |
| microfon | port/replay/buffer în Speech | nu certifică device-ul sau un recognizer streaming |

## Componente și lansare individuală

Dintr-un staging TMP cu JDK 21 și Maven:

```powershell
mvn -B "-Dtest=SpeechFileComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.report.directory=C:/TEMP/j3-component" test
```

Pentru clasă individuală selectează `PcmFileComponentTest` sau
`SpeechBootstrapComponentTest`; pentru un singur caz adaugă `#numeleMetodei`.
Suitele folosesc `atf.test.run.scope=suite` și execuție serială. Ownerul este
partajat între clase, iar observația rămâne izolată per invocare parametrizată.

## Inferență reală, explicită

[Pregătește profilul](ATF_Speech_Usage.md) extern, apoi selectează motorul:

```powershell
mvn -B "-Dtest=SpeechFileE2eSuite,SpeechSilenceGuardComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.native=true" "-Datf.speech.config=C:/ATF-runtime/runtime.yaml" "-Datf.speech.report.directory=C:/TEMP/j3-native" test
```

Pentru media, adaugă `atf.speech.media=true`, `atf.speech.media.config` și
`atf.speech.media.inputs`. Directorul de input este un corpus de probe extern:
MP4/MP3/stereo derivate din promptul sintetic, video fără audio și MP4 corupt.
Nu folosi fișiere private ca expected ori generator de referințe automate.

Aceleași clase pot fi selectate în IntelliJ. VM options folosesc aceleași
proprietăți; JDK 21, classpath-ul Maven și directorul de lucru al modulului
trebuie păstrate. Niciun test implicit nu pregătește modele ori microfonul.

## Matricea observată

Incrementul VAD/observations J7 a verificat separat Extent și fallback:

| Lansare | Cazuri / renderer | Rezultat |
|---|---:|---|
| component determinist, suită cu 2 clase | 10 | PASS; 1 HTML agregat |
| component nativ individual | 2 | PASS |
| component media individual | 6 | PASS |
| E2E audio, suită | 6 | PASS |
| E2E media individual | 1 | PASS |
| referință deliberat greșită | 1 | FAIL; cauza și transcrierea rămân vizibile |
| abort controlat | 1 | SKIP; fără ASR inventat |

Nominal: **25 PASS per renderer**. Cele două controale negative sunt raportate
separat; nu sunt transformate în PASS pentru un build verde. Numele reportului
este nou la fiecare owner; `ATF_REPORT_PATH=` se tipărește după close reușit.

Proba operațională folosește un MP4 generat din corpus, nume cu spații,
diacritice și CJK, TXT implicit lângă sursă și output explicit. Cererea JSON și
consola UTF-8 sunt verificate separat; un rezultat existent este refuzat.

## Randare și limite

La J0, regresia permanentă verifică două invocări distincte, escaping,
redacție, 240, stări neutre și conservarea FAIL. Browserul verifică disclosure
imbricat, Enter/Space, End până la ultimul rând și separarea alpha/beta.
Fixul glyph-ului este limitat la summary-ul propriului disclosure; bulk expand
deschide arborele semantic și păstrează starea locală a dovezilor.

J3 verifică artifacte Extent/fallback noi, compoziția, metadata reale și
legăturile la raw. Corpurile folosesc bugetul J3 12000; câmpurile/assertions
rămân 240. Referințele complete și raw-ul nu sunt trunchiate la evaluare.

Smoke-ul nu certifică acuratețe generală, stabilitate pe multe repetări,
muzică, voci independente slabe, fișiere lungi sau microfon. Timpii cold
nu devin timp pur de inferență. PTS-ul video nu este mapat înapoi din WAV.

[Corpus](../atf-test-speech/src/test/resources/audio/README.md) ·
[jurnal](ATF_Speech_Implementation_Journal.md) · [feedback](feedback/README.md).
