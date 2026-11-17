# Speech Lab — feedback pentru interfețe

[Contractul Web și Android](../ATF_Speech_Interfaces.md) descrie captura din
browser, transcrierea de fișier și criteriile pentru Android. Proba Web folosește
aceleași repere de navigare și dimensionare ca meniul Chess Lab.

| Prioritate | Criteriu deschis | Dovadă necesară |
|---:|---|---|
| 1 | Califică microfonul fizic în browser și pornirea la rece. | Repetă cu o frază de referință pe un microfon real. Măsoară prima actualizare, timpul până la textul final și diferențele față de referință. Verifică pornirea sub același termen după ce workerul a fost închis. |
| 2 | Verifică sesiuni lungi și întreruperi de conexiune. | Confirmă pozițiile PCM, oprirea imediat după vorbire, deschiderea unei a doua sesiuni și refuzul de a exporta un rezultat parțial după o întrerupere. |
| 3 | Califică APK-ul pe telefon. | Adaugă și instalează clientul Android. Verifică certificatul și cheia, selectorul de fișiere, TalkBack și exportul TXT. Captura Android necesită propriile permisiuni și o probă fizică. |
| 4 | Separă blocajul Whisper din fluxul de fișier. | Reproduce profilul fixat direct și prin HTTP. Închide cu un WAV de referință, un TXT real și limitele profilului curent. |

În Chromium, audio-ul de referință livrat prin dispozitivul de test a
trecut prin AudioWorklet, HTTP și Sherpa. Un test separat cu 70 de rânduri
a verificat poziția de scroll în timpul actualizărilor și revenirea la
final de la tastatură. Vezi [jurnalul](../ATF_Speech_Implementation_Journal.md).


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
