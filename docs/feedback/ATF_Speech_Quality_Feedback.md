# ATF Speech — corpus EN și validare independentă

## Pe scurt

Există un [corpus smoke](../../atf-test-speech/src/test/resources/audio/README.md)
cu șase WAV-uri fixate prin hash și praguri definite înaintea inferenței.
Vorbirea, tăcerea/zgomotul și două derivate trec; numărul vocilor independente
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
- [ ] Închideți SPEECH-WER-02 de mai jos înainte de acceptanța corpusurilor lungi; nu trunchiați textul ca să intre în buget.
- [ ] Atașați metricilor de calitate benchmark-ul din [politica de performanță](../ATF_Speech_Performance.md), cu număr de cazuri și repetări declarat; smoke-ul nu stabilește un SLA.
- [ ] Confirmați segmentele în coordonatele audio originale după orice viitoare transformare/VAD/chunking.

**Închidere:** manifestul, holdout-ul, pragurile și metricile au dovezi
reproductibile pe familiile declarate, inclusiv negative. Scorul unui smoke
nu este promovat ca notă generală a recognizerului.

## SPEECH-WER-02 — aliniere integrală cu cost controlat

**Prioritate:** 93/100 = impact 38 + lacună 27 + lucrabil 20 + documentare 8.
**Owner:** evaluatorul pur în Speech; oracle și benchmark în source-set-ul de test.

Limita de 4.000.000 celule refuză două texte identice de 2001 cuvinte. Proba
diagnostică pentru 2000 × 2000 cuvinte a alocat aproximativ 112,4 MB per
evaluare pe thread, deși starea rezidentă folosește două rânduri. Aceasta este
alocare cumulativă, nu peak RAM și nici benchmark p95. Bugetele nu trebuie
eliminate fără o strategie echivalentă verificată.

- [ ] Adăugați fast path pentru tokenuri identice și evaluați rânduri primitive
  reutilizabile, fără obiecte Edits per celulă și fără schimbarea tie-break-ului.
- [ ] Verificați distanța și S/D/I cu oracle independent și editări controlate;
  documentați egalitățile de cost. Nu schimbați normalizarea pentru a face smoke-ul verde.
- [ ] Pentru texte lungi, folosiți o strategie exactă și bounded sau buget
  explicit pe resurse; nu calculați WER pe bucăți arbitrare și nu mediați procentele.
- [ ] Probați 2001+ cuvinte identice și modificate, inserții/deleții la capete,
  tăcere și bugete epuizate; raportați timp, alocări și memorie separat.

**Închidere:** rezultatele integrale sunt echivalente, textele triviale nu
sunt refuzate de un produs cartezian inutil și alocările/scalarea sunt măsurate.
Micro-WER pe corpus și holdout-ul rămân criterii separate în SPEECH-CORPUS-01.
