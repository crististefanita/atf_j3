# Raportarea Speech · contractele consumatorului

Pachetul proiectează observațiile Speech prin perechea Reporting livrată. Consumatorul deține dovezile și proiecția. Decodorul, evaluatorul, ciclul JUnit și rendererul au proprietari proprii.

| Punct de intrare | Contract |
| --- | --- |
| `SpeechReportRun` | Raport deținut de fir, faze, comparații existente și notificare după închidere reușită. |
| `SpeechObservation` | Rezultatul invocării și câmpuri tipizate pentru speech, flux și pregătire. |
| `MediaObservationProjection` | Pregătire tipizată proiectată în câmpuri și corpuri neutre. |
| `ObservationReceiptStore` | Dovezi cu schema 3, URI-uri și amprente pentru artefacte externe. |
| `operation` | Adaptor operațional opțional, cu INFO fără comparație de calitate. |

## Streaming și captură respinsă

- recordStreaming refolosește un singur transcript evaluat, identic cu rezultatul. recordStreamContract publică finalizarea tehnică. recordReplay cere aceeași sesiune și păstrează ceasul post-OPEN până la finish.
- Păstrează identitatea motorului și sesiunii, eșantioanele originale, padding-ul, amprentele, textul brut și formatat și timpii fazelor. ASR vocabulary este eticheta publică a hash-ului. Dovada păstrează rolul original.
- Păstrează familia declarată a modelului, inclusiv AUTO ori valoarea veche nespecificată. Pornirea respinsă păstrează cauza tipizată și ultima fază. Eroarea secundară de scriere se atașează la SpeechFailure original.
- CaptureObservationProjection include timpii mărginți ai pachetelor când există. capture-packet-trace.tsv păstrează URI și SHA pentru directorul sursei, care poate diferi de ieșirea ASR. ACCEPTED descrie livrarea pachetului la acea graniță.
- Evaluează textul complet înaintea limitei efective de previzualizare, de regulă 240. Textul integral și evenimentele rămân externe. J0 deține regresiile rendererului.

[Contractul modulului](../../../../../../../README.md) · [Prototip și calitate](../../../../../../../../docs/assessment/ATF_Speech_Sherpa_Prototype.md)
