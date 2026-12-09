<a id="atf-j3-workspace-rules"></a>
# Reguli pentru spațiul de lucru ATF J3

- Acest proiect transcrie sunet local din engleză în engleză. Transcrierea fișierelor este implicită. Captura de la microfonul Windows și din ieșirea audio a sistemului sunt prototipuri activate explicit, cu acceptanță separată pe dispozitiv fizic.
- J3 are patru module sursă și consumă Test Kit ca JAR. Nu copiați Shop, AutoEx, Eventuate, Setup, UI, Debug UI, Playwright, sursa Reporting sau infrastructura de test Reporting în acest proiect.
- Citiți docs/execution/ATF_Build_And_Execution_Safety.md, docs/execution/ATF_Workspace_Synchronization.md și docs/architecture/ATF_Speech_Architecture.md înainte de a schimba codul.
- J0 răspunde de codul comun al platformei, implementarea Reporting și testele sale de regresie. J3 consumă perechile JAR/POM livrate pentru Core și Reporting din lib. Păstrați proveniența istorică.
- atf-speech deține adaptoarele de producție audio și ASR, evaluarea pură a calității, comanda de transcriere a fișierelor și interfața opțională de raportare, independentă de sistemul de redare. atf-test-speech compune fluxurile de acceptanță și oferă adaptorul opțional Reporting în main. Testele, datele de test, oracolele și adaptoarele JUnit rămân în test.
- Test Kit este independent de sistemul de redare. Regresiile generice Reporting aparțin J0. Trimiteți responsabilului de acolo orice problemă de redare găsită aici.
- Compilați și testați într-o copie temporară TMP alocată lucrării. Păstrați modificările concurente din checkout-ul live și folosiți verificarea Core înainte de promovare, cu un manifest explicit al surselor.
- Păstrați modele, binare native, medii virtuale, capturi, rapoarte generate și rezultate intermediare în afara sursei live. Nu începeți înregistrarea sau descărcarea modelelor în testele implicite.
- Păstrați transcrierile complete pentru evaluare, previzualizarea de 240 de caractere în raport, referințele independente și aserțiunile auditabile din secțiuni care se pot restrânge.
- O probă pe date de test certifică doar contractul verificat. Adaptorul local de fișiere whisper.cpp este disponibil. Verificarea de bază VAD trece pe șase fișiere, inclusiv tăcere și zgomot. Mai rămân evaluarea pe un corpus reprezentativ, acceptanța comună pentru captură fizică și ASR și un proces de lucru Python. Calitatea acustică se validează separat de livrarea audio de la dispozitiv.
- Păstrați fișierele WAV mici și fixate pentru teste doar în atf-test-speech/src/test/resources/audio. Fișierele audio operaționale, modelele, binarele native și rezultatele rulărilor rămân externe. Sincronizați jurnalul de implementare și feedbackul activ cu rezultatele demonstrate.
- Adăugați Python numai după ce comparația controlată și documentată justifică efortul de instalare și operare. Nu antrenați un model de vorbire și nu implementați un al doilea decodor în ATF.

- Păstrați în fișierele README și în documentație contractele curente. Păstrați doar nota curentă de verificare Reporting lângă pachetul producătorului, în copia TMP alocată, și consemnați locația în proveniența curentă a consumatorului. Țineți notele de verificare individuale ale versiunilor în afara directoarelor docs și lib. Păstrați proveniența istorică a compilărilor și testelor.
