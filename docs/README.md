# ATF J3 — documentație

## Pe scurt

Documentele separă starea implementată, recomandarea de motor și criteriile
care încă necesită dovadă. Audio și textul sunt în engleză; procesarea este locală.

| Intrare | Întrebarea rezolvată |
|---|---|
| [Cerințe](architecture/ATF_Speech_Requirements.md) | ce trebuie să facă transcrierea și cum separăm operaționalul de test? |
| [Comanda](execution/ATF_Speech_Usage.md) | cum transcriem WAV/MP3/MP4 într-un singur pas? |
| [Decizia de motor](assessment/ATF_Speech_Engine_Decision.md) | Java fără Python sau Java + Python? |
| [Prototip sherpa](assessment/ATF_Speech_Sherpa_Prototype.md) | sesiune implementată, decodare media incrementală, atlas și blocajul de calitate |
| [Timp real](assessment/ATF_Speech_Streaming_Decision.md) | ce motor/sesiune evaluăm și cum măsurăm corect textul incremental? |
| [Aplicația Web](architecture/ATF_Speech_Interfaces.md) | cum pornesc microfonul în browser și ce rămâne de verificat pentru APK? |
| [Clipuri cu subtitrare](audio/ATF_Speech_Caption_Corpus.md) | cum fixăm referința independentă și verificăm workerul Web pe fragmente scurte? |
| [Arhitectură](architecture/ATF_Speech_Architecture.md) | cine deține captura, inferența, evaluarea și raportul? |
| [Performanță](assessment/ATF_Speech_Performance.md) | ce costuri există și ce trebuie măsurat pentru fișiere lungi? |
| [Guvernanță Markdown/audit](../atf-tests/README.md) | ce verifică AST-ul, tabelele stricte și execuția TEST BODY? |
| [Review RAG](ATF_Speech_Rag_Review.md) | ce ghid și ce probă corespund unei întrebări sau schimbări? |
| [Testare](execution/ATF_Speech_Testing.md) | ce probează bootstrap-ul și cum certificăm audio real? |
| [Audit referințe și study disjunct](assessment/ATF_Speech_Reference_Study.md) | ce confirmă STM/PCM, ce rămâne review uman și cum păstrăm V2 orb? |
| [Evaluare 1–100](assessment/ATF_Speech_Assessment.md) | ce calitate este demonstrată și ce dovezi o pot crește? |
| [Jurnal](execution/ATF_Speech_Implementation_Journal.md) | ce s-a implementat, măsurat și ce rămâne nedemonstrat? |
| [Controale verificate](governance/ATF_Test_Changes_Baseline.md) | ce bază și perimetru au modificările de teste demonstrate? |
| [Feedback](feedback/README.md) | ce rămâne, în ce ordine și cu ce închidere? |
| [Build sigur](execution/ATF_Build_And_Execution_Safety.md) | unde rulează build-ul și cum se promovează? |
| [Sync](execution/ATF_Workspace_Synchronization.md) | ce se reutilizează din J0/J2? |

Contractele livrate aparțin README-ului ownerului. Restanțele rămân în feedback,
iar rapoartele, benchmark-urile și măsurătorile unui run rămân în TMP.

## Device context atlas

[Microphone and Windows loopback](audio/ATF_Speech_Device_Capture.md) ·
[native/source ownership](../atf-speech/src/main/java/atf/speech/capture/live/README.md) ·
[remaining physical criteria](feedback/ATF_Speech_Live_Audio_Feedback.md).

## Library identity and release evidence

The [current library provenance](../library-provenance.json) records the delivered pair and its dated acceptance. The latest Reporting verification stays beside the producer package under [evidence retention](execution/ATF_Workspace_Synchronization.md#release-evidence-retention); project documentation retains stable contracts.

## Indici pe responsabilități

- [Arhitectură](architecture/README.md)
- [Evaluarea recunoașterii și a calității](assessment/README.md)
- [Audio și corpusuri](audio/README.md)
- [Execuție](execution/README.md)
- [Guvernanță](governance/README.md)
- [Biblioteci comune](libraries/README.md)
