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
