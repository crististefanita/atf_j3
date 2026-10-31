# ATF Speech — streaming și captură explicită

## Pe scurt

Captura de device nu este implementată. Există acum port PCM, frame-uri
imuabile, replay determinist și buffer bounded cu overflow/gap/duplicate
explicite, fără activarea microfonului. Inferența pe ferestre și reconcilierea
textului rămân distincte de aceste contracte.

Cererea nouă de transcriere în timp real ridică sesiunea ASR la o prioritate
proprie. Captura fizică rămâne separată: întâi replay prin motorul real, apoi
device explicit. [Decizia și protocolul](../ATF_Speech_Streaming_Decision.md)
compară sursele publice și limitele rezultatului măsurat.

## SPEECH-STREAM-02 — sesiune persistentă și text incremental verificabil

**Prioritate:** 94/100 = impact 39 + lacună 27 + lucrabil 20 + documentare 8.
**Owner:** sesiunea/adaptorul în `atf-speech/src/main`; compoziția auditului în
main-ul consumerului; replay, oracole și JUnit în test.

`SpeechTranscriber` primește un fișier complet și întoarce un singur rezultat.
`WhisperCppTranscriber` reverifică/copiază inputul, pornește version probe și
încarcă modelul într-un proces proaspăt la fiecare apel. `PcmFrameSource` și
bufferul nu sunt conectate la inferență. Repetarea apelului pe bucăți nu
dovedește text continuu, latență stabilă sau lipsa cuvintelor pierdute.

- [ ] Fixați profilul de sesiune și bugetele operatorului: host, model/quant,
  fire, concurență, VAD/endpointing, dimensiunea frame-ului și latență/backlog.
  Rezolvați validarea CONFIG-02 înainte de a extinde configurația.
- [ ] Comparați modelul persistent cu baza pe fișiere, pe aceleași referințe,
  separând startup/integritate de procesare și publicare. Păstrați toate
  erorile de nume/numere și inserțiile pe non-speech, nu numai viteza.
- [ ] Definiți portul de sesiune fără renderer/JUnit: acceptare PCM, identitate,
  revizie, partial/final, finish, cancel și terminal unic; buffer gol nu este EOF.
- [ ] Validați protocolul extern: sesiune străină, JSON trunchiat, duplicate,
  final absent, output limit, mesaje după cancel și reset după eroare. Fără
  reluarea ascunsă a audio-ului ori publicarea prefixului drept rezultat complet.
- [ ] Extindeți replay-ul la motorul real: mod accelerat pentru continuitate
  și throughput, mod ritmat pentru latență. Nu opriți cronometrul în inferență
  și nu trimiteți mostre viitoare mai devreme în proba de latență.
- [ ] Verificați fraza finală, cuvinte tăiate la frontiere, vorbire fără pauze,
  tăcere/zgomot, CPU lent, overflow, crash și cancel; indexurile rămân în PCM-ul original.
- [ ] Publicați receipt versionat de evenimente cu timpi monotoni, totalul de
  samples primit/procesat/pierdut, revizii, finalizare și artifacte brute.
  Raportul rezumă sesiunea și assertions colapsabile; nu produce un node per frame.
- [ ] Integrați candidatul numai după criterii prestabilite și repetări pe
  hostul țintă. Smoke-ul extern din jurnal nu închide un adaptor J3 sau un SLA.
- [ ] Închideți diferența de output a profilului ales: candidatele măsurate nu
  trec integral pragurile smoke J3; sherpa confundă și `today → to day`.
  Păstrați raw-ul, oracle-ul și pragurile. O etapă de formatare finală cere
  identitate/politică și probe proprii; un scor lexical separat nu produce PASS în locul lor.

**Închidere:** același replay trece prin adaptorul produsului, probele negative
nu dau PASS implicit, iar calitatea/continuitatea și bugetele live sunt
demonstrate împreună. Captura fizică se închide separat mai jos.

## SPEECH-MICROPHONE-01 — captură și transcript final fără pierderi ascunse

**Prioritate:** 78/100 = impact 30 + lacună 24 + lucrabil 17 + documentare 7.
**Owner:** captură în `atf-speech`; replay controlat și smoke de device în
`atf-test-speech`.

### Abordare

Java Sound `TargetDataLine` poate furniza captura PCM. Bufferul trebuie citit
suficient de repede: overflow-ul poate elimina audio vechi, deci o coadă blocată
în inferență nu este un mecanism acceptabil de backpressure.
[Contractul JDK](https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/javax/sound/sampled/TargetDataLine.html).

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Capture["Captură PCM"] -->|indexează| Buffer["Buffer bounded"]
    Buffer -->|segmentează| Vad["VAD + overlap"]
    Vad -->|procesează| Engine["Motor local"]
    Engine -->|reconciliază| Text["Text final"]
```

<details>
<summary><strong>Legendă — audio continuu și inferență în ferestre</strong></summary>

- Captura nu așteaptă inferența; overflow-ul este contorizat și produce diagnostic/verdict.
- VAD-ul și limitele chunk-urilor păstrează indexul eșantioanelor originale.
- Whisper pe ferestre nu devine automat un recognizer cu streaming nativ.
- Textele parțiale sunt revizuibile; numai rezultatul final primește oracle-ul final.

</details>

### Criterii rămase

- [ ] Selectați explicit device-ul și formatul negociat; refuzați device lipsă, format incompatibil și permisiune refuzată cu diagnostic typed.
- [ ] Implementați start/stop/cancel și close idempotent; microfonul nu pornește din import, constructor sau test implicit.
- [ ] Conectați bufferul bounded verificat la captura și inferența reale; overflow-ul invalidează stream-ul și numără pierderea, iar politica nu poate fi transformată în drop tăcut.
- [ ] Reutilizați sesiunea și replay-ul din STREAM-02; device-ul schimbă sursa PCM, nu regulile de finalizare ori verdict.
- [ ] Păstrați indexurile originale și configurația efectivă a device-ului în receipt; latența capturii nu se deduce din timestamps ASR.
- [ ] Probați pauze lungi, tăcere, zgomot, deconectare, CPU lent, overflow și final de înregistrare cu fragment incomplet.
- [ ] După probele controlate, rulați smoke explicit pe microfonul real; retenția audio și transcriptului este configurată, fără upload cloud.
- [ ] Loopback-ul Windows și transcrierea mai multor vorbitori primesc cerințe și probe separate dacă sunt solicitate ulterior.

**Închidere:** replay-ul și smoke-ul real dovedesc continuitatea, latența și
eliberarea device-ului; o transcriere reușită din fișier nu certifică acest boundary.
