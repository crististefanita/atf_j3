# ATF Speech — cerințe și limite verificate

## Pe scurt

J3 servește două fluxuri distincte: transcriere operațională și acceptanță cu
referință independentă. Domeniul rămâne **EN → EN, local**, cu șapte module.
Nu confundăm succesul tehnic al unei transcrieri cu acuratețea dovedită.

| ID | Cerință | Owner / criteriu observabil |
|---|---|---|
| FILE-01 | WAV canonic, MP3 și MP4 către text UTF-8 | Speech validează/convertește; comanda salvează implicit lângă sursă |
| FILE-02 | intrarea și rezultatele existente nu sunt suprascrise | preflight înainte de inferență; publicare fără replace, probată negativ |
| MEDIA-01 | conversie explicită, locală și auditabilă | FFmpeg pin SHA/version; primul track audio; original și normalizat au hash-uri distincte |
| MODEL-01 | runtime, ASR și VAD verificabile | pinning verificat; profiluri strict typed, un singur document fără coerciții; pregătire explicită, fără download din Maven/teste |
| SILENCE-01 | fără cuvinte ori timestamps inventate | VAD real; tăcere/zgomot fără segmente; vocea slabă și pauzele păstrează referința |
| QUALITY-01 | expected independent și evaluare integrală | WER conservator S/D/I calculat o singură dată; pragurile nu se relaxează după rulare |
| AUDIT-01 | metadate neutre și assertions colapsabile | J10 consumat; TEST BODY cu comparație Kit per invocare component/E2E, pregătire independentă de ASR și preview 240 |
| DOC-01 | documentație locală navigabilă și fără celule pierdute | ancore CommonMark/HTML, tabele GFM stricte și details echilibrat; proza și Mermaid au verificare separată |
| OPERATION-01 | o comandă pentru un fișier | script PowerShell → aplicație Speech fără JUnit; TXT/JSON și adaptor Reporting opțional |
| OPERATION-02 | rezultat și limite explicate separat | rezultat, probleme observate, UX/tehnic și priorități la consolă; fără PASS de calitate fără oracle |
| LONGFILE-01 | fără plafon arbitrar al duratei clipului | Speech planifică segmente după RAM/VRAM, disc și throughput; fără trunchiere; acceptanță și benchmark înaintea eliminării guard-urilor actuale |
| LIVE-01 | explicit microphone and selected Windows system-output capture | isolated WASAPI child, bounded PCM, STOP/cancel and count/hash proof; native/acoustic acceptance remains separate |
| STREAM-01 | audio EN continuu către text incremental local | cerință deschisă: sesiune persistentă, partial/final, finish/cancel, fără samples pierdute; calitate și latență probate împreună |
| WEB-01 | sesiuni cumulative și controale explicite pentru microfon | Start păstrează textul; partial-urile se actualizează în segmentul activ, finalul se concatenează o singură dată; Pauză/Continuă și Curăță au efecte distincte, probate în componentă/E2E |
| SPEAKER-01 | detectarea locală a schimbării de voce în audio EN | o schimbare suficient de sigură începe un nou segment de vorbitor; nu atribuie identitate și nu decide punctuația; evaluare multi-vorbitor independentă |
| STRUCTURE-01 | responsabilități și build izolat | șapte module; Reporting la J0; suport în main; JUnit/fixture în test; build în TMP |

## Fluxuri și coordonate

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Source["WAV / MP3 / MP4"] -->|păstrează| Original["Original + hash"]
    Original -->|normalizează explicit| PCM["PCM16 · mono · 16 kHz"]
    PCM -->|VAD + ASR| Text["Text complet"]
    Text -->|operațional| Files["TXT + JSON / Extent"]
    Text -->|acceptanță| Oracle["Referință independentă"]
    Oracle -->|verdict auditat| Tests["JUnit + Extent"]
```

<details>
<summary><strong>Legendă — procesare și verdicturi</strong></summary>

- Conversia păstrează durata, fără `-t` ori clipping ascuns; formatele/limitele neacceptate sunt refuzate.
- Se selectează explicit primul track audio; video fără audio și media coruptă nu produc un TXT valid.
- Segmentele ASR sunt în timeline-ul WAV-ului normalizat. PTS-ul, întârzierea track-ului și edit lists din video nu sunt mapate înapoi; chunking-ul viitor cere și el mapping propriu.
- Observația operațională este INFO; nu are WER și nu inventează un verdict de test.
- Bufferul de captură refuză overflow/gap/duplicate; sesiunea ASR și sursele Windows explicite au lifecycle separat. Proba bufferului nu certifică device-ul sau calitatea.

</details>

## Limite deschise

MODEL-01 și auditul pregătirii independente din AUDIT-01 au contracte și
regresii la owner. Validarea strictă nu pornește runtime-uri. Matricea media
acoperă conversii reale și WAV canonic fără ASR în Extent/fallback.
[Feedback engine](../feedback/ATF_Speech_Engine_Feedback.md) și
[feedback audit](../feedback/ATF_Speech_Reporting_Feedback.md) păstrează
containment, loguri parțiale, timing și erori simultane încă nedemonstrate.

Corpusul smoke nu certifică generalizarea, accentele, muzica, diarizarea sau
toate vocile slabe. Comanda are bugetele profilului local; nu fragmentează
fișierele lungi și nu ascunde refuzul prin trunchiere. LONGFILE-01 este o cerință
de produs deschisă: durata nu justifică singură un refuz. Profilul generat implicit are 120 s audio, 8.000.000 bytes și timeout 120 s. Guard-urile actuale
(WhisperSettings: maximum 1800 s / 64.000.000 bytes pentru o intrare și timeout
de proces de cel mult 3600 s) sunt limite ale implementării actuale, nu ținta
produsului. [SPEECH-LONGFILE-01](../feedback/ATF_Speech_Usability_Feedback.md#speech-longfile-01--durată-fără-plafon-arbitrar)
cere procesare în ferestre adaptate resurselor și verificarea performanței.
Limba nu se autodetectează.
STREAM-01 are acum un prototip opt-in cu sesiune sherpa persistentă,
partial/final și politici de formatare explicite. Profilul Kroko EN trece
smoke-ul original, inclusiv cele cinci eșecuri anterioare, fără relaxarea pragurilor.
Pilotul holdout EN este executat, dar gate-ul de calitate și acceptanța continuă rămân deschise. [Atlasul](../assessment/ATF_Speech_Sherpa_Prototype.md)
delimitează contractele livrate de device, endpointing și calitatea încă deschisă.
[Decizia streaming](../assessment/ATF_Speech_Streaming_Decision.md) fixează metoda de comparație,
iar [STREAM-02](../feedback/ATF_Speech_Live_Audio_Feedback.md#speech-stream-02--sesiune-persistentă-și-text-incremental-verificabil)
deține adaptorul, auditul și criteriile de închidere. Microfonul nu pornește implicit.
WEB-01 păstrează conținutul între porniri, oferă pauză/continuare și curățare
explicită; SPEAKER-01 cere segmentarea schimbărilor de vorbitor fără a le
confunda cu sfârșitul propoziției. Ambele sunt deschise, cu criterii în
[feedback-ul de interfață](../feedback/ATF_Speech_Interface_Feedback.md#speech-web-01--sesiuni-cumulative-și-controale-explicite)
și [feedback-ul live](../feedback/ATF_Speech_Live_Audio_Feedback.md#speech-speaker-01--schimbarea-vocii-și-segment-nou).
Output-ul de agent/build rămâne în TMP; TXT-ul cerut explicit de utilizator și
sidecar-urile sale sunt rezultate operaționale și pot fi salvate lângă sursă.

[Folosire](../../tools/speech/README.md) · [teste](../execution/ATF_Speech_Testing.md) ·
[feedback activ](../feedback/README.md) · [jurnal](../execution/ATF_Speech_Implementation_Journal.md).

## Holdout și utilizări reale

CORPUS-01 are acum [pilot EN preregistrat](../audio/ATF_Speech_Holdout.md), 16 voci și 96 de variante corelate; micro-WER exact este livrat, dar pragul original nu este trecut. Referințele și selecția nu se repară retrospectiv după ASR. Se auditează separat alinierea audio–referință și se fixează un V2 orb după development disjunct.

[Fluxurile YouTube/Teams/Windows](../execution/ATF_Speech_Source_Workflows.md) disting fișierul finit, replay-ul incremental și captura live. J3 nu pretinde export sau captură live dintr-o facilitate externă de subtitrare. STRUCTURE-01 înseamnă șapte module Maven plus Core binar, opt componente logice acceptate; Reporting rămâne binar la ownerul J0.

## Independența corpusului și completitudinea evaluării

Development și blind folosesc conversații disjuncte de V1 și între ele, cu surse/referințe înghețate înaintea inferenței. Un caz semantic neconfirmat nu este folosit pentru alegerea parametrilor și nu se rescrie după ASR. Un control independent are criteriu și scope proprii.

Expected/evaluated/missing sunt facts de audit. O rată parțială nu decide un câștigător complet, iar callerii fără expected rămân UNKNOWN. Pragul 0,15, politica WER, preview-ul 240 și structura șapte module + Core binar sunt păstrate. [Criterii și dovezi](../assessment/ATF_Speech_Reference_Study.md).
