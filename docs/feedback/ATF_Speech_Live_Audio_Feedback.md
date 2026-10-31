# ATF Speech — microfon după acceptanța pe fișiere

## Pe scurt

Captura de device nu este implementată. Există acum port PCM, frame-uri
imuabile, replay determinist și buffer bounded cu overflow/gap/duplicate
explicite, fără activarea microfonului. Inferența pe ferestre și reconcilierea
textului rămân distincte de aceste contracte.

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
- [ ] Versionați VAD, chunk, overlap și reconcilierea textului; probați cuvinte tăiate la graniță, duplicări și omisiuni.
- [ ] Păstrați timestamps în coordonatele audio originale și diferențiați parțial/revizuit/final.
- [ ] Extindeți replay-ul PCM verificat (continuitate, ultim fragment, imutabilitate) la același fișier prin VAD/chunks/ASR; probați fraza finală și lipsa duplicării independent de wall-clock.
- [ ] Probați pauze lungi, tăcere, zgomot, deconectare, CPU lent, overflow și final de înregistrare cu fragment incomplet.
- [ ] După probele controlate, rulați smoke explicit pe microfonul real; retenția audio și transcriptului este configurată, fără upload cloud.
- [ ] Loopback-ul Windows și transcrierea mai multor vorbitori primesc cerințe și probe separate dacă sunt solicitate ulterior.

**Închidere:** replay-ul și smoke-ul real dovedesc continuitatea, latența și
eliberarea device-ului; o transcriere reușită din fișier nu certifică acest boundary.
