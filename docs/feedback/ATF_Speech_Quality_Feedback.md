# ATF Speech — corpus EN și validare independentă

## Pe scurt

Există un [corpus smoke](../../atf-test-speech/src/test/resources/audio/README.md)
cu trei WAV-uri fixate prin hash și praguri definite înaintea inferenței.
Două clipuri cu vorbire trec; tăcerea rămâne defect acustic.
Acest set nu reprezintă o măsurare generală de acuratețe.

## SPEECH-CORPUS-01 — de la smoke la acceptanță reprezentativă

**Prioritate:** 93/100 = impact 39 + lacună 27 + lucrabil 20 + documentare 7.
**Owner:** corpus/oracle în `atf-test-speech/src/test`; evaluarea pură în `atf-speech`.

- [ ] Definiți vocile, accentele, zgomotul, duratele și vocabularul țintă; adăugați referințe EN independente, cu licențe clare.
- [ ] Clarificați înaintea distribuției statutul fixture-ului sintetic SAPI; proveniența generatorului nu este singură o licență de redistribuire.
- [ ] Separați development/tuning de holdout. JFK și promptul sintetic sunt probe de integrare cunoscute, nu holdout de generalizare.
- [ ] Includeți numere apropiate, negații și nume proprii; WER global nu poate ascunde `fifteen → fifty`.
- [ ] Includeți zgomot, muzică și vorbire slabă; închideți separat SPEECH-SILENCE-01, fără expected generat de recognizer.
- [ ] Comparați S/D/I și WER cu un oracle extern pe editări cunoscute, documentând tokenizarea și convenția empty-reference.
- [ ] Implementați micro-WER din suma erorilor și suma cuvintelor cu denominator valid; raportați separat inserțiile pe tăcere.
- [ ] Definiți pragurile pe familii și câmpuri critice înainte de tuning; nu mediați procentele clipurilor ca substitut pentru micro-WER.
- [ ] Pentru corpusuri peste bugetul WER actual, probați o strategie bounded echivalentă, fără trunchiere ori bucăți arbitrare.
- [ ] Măsurați RTF și p50/p95 cu repetări și număr de cazuri declarat; două clipuri nu stabilesc un SLA.
- [ ] Confirmați segmentele în coordonatele audio originale după orice viitoare transformare/VAD/chunking.

**Închidere:** manifestul, holdout-ul, pragurile și metricile au dovezi
reproductibile pe familiile declarate, inclusiv negative. Scorul unui smoke
nu este promovat ca notă generală a recognizerului.
