# ATF Speech — corpus EN și validare independentă

## Pe scurt

Există un [corpus smoke](../../atf-test-speech/src/test/resources/audio/README.md)
cu șase WAV-uri fixate prin hash și praguri definite înaintea inferenței.
Pe baza Whisper, vorbirea, tăcerea/zgomotul și două derivate trec; numărul vocilor independente
rămâne limitat.
Acest set nu reprezintă o măsurare generală de acuratețe.

## SPEECH-CORPUS-01 — de la smoke la acceptanță reprezentativă

**Prioritate:** 93/100 = impact 39 + lacună 27 + lucrabil 20 + documentare 7.
**Owner:** corpus/oracle în `atf-test-speech/src/test`; evaluarea pură în `atf-speech`.

- [ ] Definiți vocile, accentele, zgomotul, duratele și vocabularul țintă; adăugați referințe EN independente, cu licențe clare.
- [ ] Clarificați înaintea distribuției statutul fixture-ului sintetic SAPI; proveniența generatorului nu este singură o licență de redistribuire.
- [ ] Separați development/tuning de holdout. JFK și promptul sintetic sunt probe de integrare cunoscute, nu holdout de generalizare.
- [ ] Includeți numere apropiate, negații și nume proprii; WER global nu poate ascunde `fifteen → fifty`.
- [ ] Extindeți zgomotul și vocea atenuată demonstrate cu muzică și voci slabe independente; urmăriți SPEECH-SILENCE-02 fără expected generat de recognizer.
- [ ] Comparați S/D/I și WER cu un oracle extern pe editări cunoscute, documentând tokenizarea și convenția empty-reference.
- [ ] Implementați micro-WER din suma erorilor și suma cuvintelor cu denominator valid; raportați separat inserțiile pe tăcere.
- [ ] Definiți pragurile pe familii și câmpuri critice înainte de tuning; nu mediați procentele clipurilor ca substitut pentru micro-WER.
- [ ] Extindeți oracle-ul exhaustiv existent la corpusuri reale lungi și raportarea micro-WER; păstrați bugetele explicite și textul integral.
- [ ] Atașați metricilor de calitate benchmark-ul din [politica de performanță](../ATF_Speech_Performance.md), cu număr de cazuri și repetări declarat; smoke-ul nu stabilește un SLA.
- [ ] Confirmați segmentele în coordonatele audio originale după orice viitoare transformare/VAD/chunking.
- [ ] Folosiți [surse publice și referințe fixate](../ATF_Speech_Streaming_Decision.md#corpus-public-și-youtube), nu un link mutabil sau subtitrarea automată drept oracle. Declarați drepturile, intervalul exact și hash-ul audio.
- [ ] Păstrați separat scorul sub politica J3, care reține punctuația, și scorul lexical de benchmark cu normalizare versionată. O îmbunătățire produsă numai prin normalizare nu este progres acustic.
- [ ] Evaluați transcriptul final și în replay ritmat. Viteza accelerată, WER bun ori confidence generic nu certifică stabilitatea și lipsa pierderilor în streaming.

**Închidere:** manifestul, holdout-ul, pragurile și metricile au dovezi
reproductibile pe familiile declarate, inclusiv negative. Scorul unui smoke
nu este promovat ca notă generală a recognizerului.

## Diferența sherpa observată

Gate-ul nativ sherpa folosește aceleași șase cazuri și praguri, fără o nouă
normalizare WER. Cele trei variante sintetice rămân FAIL din cauza graniței
`today → to day`; lifecycle-ul verde nu le compensează.
[STREAM-02](ATF_Speech_Live_Audio_Feedback.md#speech-stream-02--sesiune-persistentă-și-text-incremental-verificabil)
deține rezolvarea, fără backlog duplicat sau expected rescris din recognizer.
