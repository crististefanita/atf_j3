# Speech Lab — feedback pentru interfețe

[Contractul Web și Android](../architecture/ATF_Speech_Interfaces.md) descrie captura din
browser, transcrierea de fișier și criteriile pentru Android. Proba Web folosește
aceleași repere de navigare și dimensionare ca meniul Chess Lab.

| Prioritate | Criteriu deschis | Dovadă necesară |
|---:|---|---|
| 1 | Închide calitatea fragmentului Sintel C, după auditul audio–referință. | Replay-ul WASM real are WER strict 12/29 = 41,38%, față de 13/29 pe baseline. Sunt prezente substituții, segmentarea `some one` și finalul `lonely` în loc de `lone hunter`. Separă alinierea ferestrei de decoder printr-o probă cu context fixată înaintea inferenței; păstrează cazul C și pragul 0,20. Owner: referințe în test, motor/endpoint în Speech. |
| 2 | Califică punctuația semantică și numele proprii. | Prezentarea cu litere mici, punctul la endpoint și păstrarea segmentelor sunt implementate. Sintel B rămâne 3/17 erori, inclusiv `travelling`/`traveling` și punctuație; Sintel C nu trece. Un model de punctuație trebuie să păstreze integritatea lexicală/numerică și să justifice costul, fără reguli dependente de referință. |
| 1 | Califică traseul fizic VM și Web-ul găzduit. | Repetă pe URL-ul din README cu o frază identificabilă la intrarea microfonului real. Înregistrează dispozitivul, nivelul, prima revizie, STOP și TXT. Compară textul complet cu referința independentă prin evaluatorul Java. PCM livrat sau un motor deschis nu închid calitatea acustică. |
| 2 | Verifică sesiuni lungi și întreruperi de conexiune. | Confirmă pozițiile PCM, oprirea imediat după vorbire, deschiderea unei a doua sesiuni și refuzul de a exporta un rezultat parțial după o întrerupere. |
| 2 | Compară profilul Web cu Kroko și corpusul reprezentativ. | Pachetul oficial Web folosește modelul EN din 2023, distinct de Kroko din JVM. Rulează manifestul nemodificat, tăcere/zgomot și EN non-nativ. Publică WER Java, latența, memoria și costul primei descărcări; păstrează fiecare eșec explicit. |
| 2 | Califică STOP sub încărcare și recuperarea după timeout. | O probă HTTP concurentă cu build-ul nu a ajuns la starea finală; repetarea izolată a trecut. Corelează starea AudioContext și flush-ul workletului, păstrând bugetele. Un worker închis după timeout cere acum reîncărcarea paginii; rezultatul parțial nu trebuie exportat ca final. |
| 3 | Califică APK-ul pe telefon. | Adaugă și instalează clientul Android. Verifică certificatul și cheia, selectorul de fișiere, TalkBack și exportul TXT. Captura Android necesită propriile permisiuni și o probă fizică. |
| 4 | Separă blocajul Whisper din fluxul de fișier. | Reproduce profilul fixat direct și prin HTTP. Închide cu un WAV de referință, un TXT real și limitele profilului curent. |
| 5 | [iOS — amânat](#ios-deferred) | Reia evaluarea când iOS revine pe lista de lucru activă. |

<a id="ios-deferred"></a>
## iOS — amânat

**Prioritate 1/100.** iOS are cea mai mică prioritate. Lucrul la interfețe se
concentrează acum pe Web și Android. Când iOS revine pe lista de lucru, stabilește
traseul pentru dispozitivul acceptat și programează acceptanța.

## SPEECH-WEB-01 — sesiuni cumulative și controale explicite

**Prioritate:** 89/100 = impact 36 + lacună 27 + lucrabilitate 18 + documentare 8.
**Owner:** lifecycle-ul Web în `atf-speech`; compoziția și probele component/E2E
în `atf-test-speech`. Cerința este deschisă; interfața curentă nu o implementează.

- [ ] Start păstrează transcriptul existent. Fiecare partial actualizează
  segmentul activ în loc să-l concateneze repetat; STOP finalizează acel
  segment o singură dată, apoi îl adaugă separat de textul anterior.
- [ ] Adaugă **Pauză/Continuă**. Pauza nu finalizează sesiunea și nu șterge
  textul; nu mai acceptă audio nou până la reluare. Dacă motorul nu poate
  continua aceeași sesiune ASR, delimitarea noii sesiuni trebuie să fie
  explicită și fără pierderea textului finalizat.
- [ ] Adaugă **Curăță textul**. Curăță editorul și bufferul exportului următor,
  fără a șterge TXT-uri deja salvate. Callback-urile întârziate ale generației
  vechi nu trebuie să refacă textul; vorbirea de după curățare poate fi afișată.
- [ ] Componentează secvența Start → mai multe partial-uri → STOP → Start →
  partial-uri → STOP; verifică exact o copie din fiecare text final și
  separatorul dintre sesiuni. Probează și pauză, reluare, curățare, callback
  întârziat și exportul TXT după curățare.
- [ ] E2E-ul Web verifică interacțiunea și stările vizibile, nu calitatea
  acustică. Calificarea microfonului real și WER-ul rămân porți separate.

## Limită de calibrare YouTube

Recepțiile curente sunt replay incremental WASM al audio-ului MDN Sintel,
comparat cu VTT-ul EN public. Nu reprezintă captură live din playerul YouTube
și nu confirmă offsetul acelui excerpt în filmul întreg. Următorul gate trebuie
să fixeze aceeași fereastră audio YouTube și subtitrarea umană originală,
apoi să verifice alinierea cue-urilor înainte de a atribui o pauză sau o
eroare decoderului. Offsetul reviziei este capătul blocului PCM confirmat
când apare, nu o aliniere exactă pe cuvinte. Comanda YouTube Live acceptă broadcast-uri active; nu
dovedește fluxul pentru un VOD. Până la acea probă, rezultatele rămân
calibrare de replay, nu acceptanță YouTube live.

## Scope și calibrare — 17 noiembrie 2026

Recunoașterea Web rămâne EN-only. Profilul RO și selectorul de limbă sunt
suspendate la cererea utilizatorului; diacriticele păstrate de formatter nu
înseamnă recunoaștere română.

Pentru punctuație s-a măsurat un candidat Sherpa Online Punctuation separat,
fără a-l lega de produs. Folosind aceleași trei transcripturi reale și
subtitrări publicate Sintel, cu WER strict și pragul 0,20 neschimbat:

| Fragment | Formatator curent | Candidatul pe segmentul final | Prag |
|---|---:|---:|---:|
| Sintel A | 0/12 | 0/12 | 0,20 |
| Sintel B | 3/17 | 2/17 | 0,20 |
| Sintel C | 12/29 | 12/29 | 0,20 |

Câștigul este un token într-un singur fragment. Candidatul păstrează cuvintele,
dar nu rezolvă elipsa din „So...”, întrebările retorice sau finalul omis din C.
Procesarea transcriptului deja punctuat, ca text întreg, a degradat A la 1/12
și C la 13/29; nu o folosim ca fallback. Nu adoptăm încă al doilea runtime de
14,9 MB WebAssembly plus modelul de punctuație de 7,1 MB. Recalibrarea cere
mai multe filme EN și comparații complete înainte de orice integrare.

Gap-urile timestamp-urilor VTT sunt 1300 ms în A; 300/450 ms în B; și
400/1200/500/1200/2850 ms în C. Energia PCM RMS mediană pe ferestre de 10 ms
din aceste intervale variază între 0,00071 și 0,00290. Măsurarea nu este un
VAD și nu stabilește un prag de tăcere; timestamp-urile subtitrării nu sunt
granițe exacte ale fonemelor. Harness-ul nou leagă fiecare revizie de poziția
PCM sursă, ca să putem compara timpul audio cu timpul de procesare fără a
deduce pauza doar din text.

În Chromium, audio-ul de referință livrat prin dispozitivul de test a
trecut prin AudioWorklet, HTTP și Sherpa. Un test separat cu 70 de rânduri
a verificat poziția de scroll în timpul actualizărilor și revenirea la
final de la tastatură. Vezi [jurnalul](../execution/ATF_Speech_Implementation_Journal.md).


Proba fizică Web a deschis microfonul High Definition Audio al VM-ului și
a finalizat captura. La redarea locală a referinței cu volum 1%, ambele
variante de captură au dat text gol. Maximele PCM au fost 354 și 483 din
32768. Reglajul automat de nivel și reducerea zgomotului au fost verificate
în proba B. Amplificarea separată fără clipping a acelei capturi a dat
tot text gol. Închiderea criteriului fizic cere o frază identificabilă la
intrarea microfonului VM și aceeași referință independentă.

Indicatorul din pagină arată nivelul PCM capturat, iar timerul arată
audio-ul confirmat de server. Comparația HTTP cu motorul real a procesat
80 de fragmente în 2256 ms, cu mediană 10 ms per fragment.

## Găzduire și fidelitatea probelor

Varianta statică folosește workerul oficial Sherpa WebAssembly și același
ecran de microfon. Linkul găzduit nu depinde de serviciul Java al VM-ului.
Modelul și runtime-ul se încarcă local în browser; permisiunea și comanda
de captură rămân explicite. APK-ul semnat este publicat, iar instalarea pe
emulatorul API 35 este consemnată. Pregătirea motorului și acceptanța vorbirii
pe un dispozitiv fizic rămân deschise. [Starea APK-ului](../architecture/ATF_Speech_Interfaces.md#aplicația-android)

A/B-ul dispozitivului Chromium de test a izolat `NotSupportedError` la
lipsa opțiunii sale `--use-fake-ui-for-media-stream`. Cu aceeași captură,
activarea acestei opțiuni deschide atât WAV-ul original, cât și o copie
cu header simplificat. Produsul păstrează permisiunile reale ale browserului.
Această problemă a harness-ului nu explică semnalul fizic slab al VM-ului.

Proba WebAssembly pe JFK a produs 21 de revizii, prima la 921 ms și
STOP la 519 ms. WER contractual este 3/22, adică 13,64%, cu pragul original
20%. Punctuația se păstrează în comparație. Nota anterioară de zero erori
pentru proba JVM/Web a folosit o comparație exploratorie fără punctuație;
nu trebuie citată ca WER canonic. `SpeechBrowserEvidenceComponentTest`
reevaluează recepția Web cu evaluatorul Java și publică assertions Extent.

Repetarea calificării la AudioContext forțat la 16 kHz a dat și un eșec:
6/22 = 27,27%, cu final de frază incomplet la 13 s confirmate. Acest rezultat
nu este ascuns de proba anterioară reușită. Varianta cu rata nativă 44,1 kHz
și resamplerul oficial Sherpa a păstrat fraza completă: 3/22 = 13,64%,
20 de revizii și STOP 347 ms, cu 590.976 eșantioane trimise și confirmate.
Este o probă A/B favorabilă, nu demonstrarea cauzei unice a tuturor
discontinuităților VM. Capturile PCM și offseturile per fragment rămân
externe. Cere repetări la 44,1/48 kHz și fraze fizice independente înainte
de închiderea robusteții. Nu crește timpul de captură până trece WER și nu
elimina punctuația din evaluator.
## APK Android și review de impact

- Califică WebView pe Android cu conectivitate confirmată înainte de lansare.
  Sanity-ul inițial a instalat build-ul de test și a pornit Activity. WebView
  nu a încărcat pagina în prima rulare. Repetarea cu APK-ul public a afișat
  interfața EN la Loading local engine. Verifică READY și urmărește
  descărcarea modelului și callback-urile Worker dacă motorul nu pornește.
- Califică pe telefon acordarea și refuzul microfonului, STOP, TXT în
  directorul ales și WER cu referință independentă.
- Verifică regăsirea lexicală RAG pe parafraze independente și măsoară relevanța.
  Abținerea, deriva sursei și selecția de impact au teste de componentă.
  [Strategia RAG](../assessment/ATF_Speech_Rag_Review.md#matrice-de-verificare)
