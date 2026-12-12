<a id="atf-speech--microphone-and-windows-loopback"></a>
# Vorbire ATF — microfon și loopback Windows

<a id="at-a-glance"></a>
## Dintr-o privire

Această creștere adaugă un microfon explicit și captura system-output selectată la sesiunea persistentă
ASR în limba engleză. Păstrează implementarea seven-module și consumă perechile Core C2 și J10 Reporting.
Sursa de producție, controalele și limitarea procesului aparțin Speech; proiecția de observație aparține
principalului consumator. JUnit, physical-device fumul, dispozitivele și oracolele rămân în încercare.

[atlasul dispozitivului](../../atf-speech/src/main/java/atf/speech/capture/live/README.md) este harta de
context pentru setări, proprietate nativă, queue/pipe, STOP/cancel, chitanțe și CLI. Poarta de calitate
ASR rămâne independentă și neschimbată.

<a id="evidence-boundaries"></a>
## Limitele dovezilor

| Layer | Dovada si limita |
|---|---|
| pătrundere pură | framing/hash exact, coadă incompletă, gol temporar, tăcere explicită, pierdere, depășire, anulare, resetare a poziției și QPC nefiabil nemodificat |
| proces copil controlat | Corelație explicit-stop, chitanță forged/missing, nepotrivire count/hash, ieșire zero, PCM impar, expirare, diagnosticare permisiune și interrupt/cleanup |
| orchestration | Eșecul source/callback se anulează fără final/replay; dovada precede finisarea; eșecurile de curățare și corelare nu pot publica FINAL |
| consumer fixture | ambele proiecții surse tipizate, artefacte externe și nici un acoustic-quality PASS inventat |
| sursa fizica | opt-in device-specific captare și ASR fum; eșecurile mediului își păstrează verdictul real |
| vorbire fizică controlată | ambele tipuri de sursă compară captura reală cu referința sintetică fixată și WER originală maxim 0,15; nicio cale acustică lipsă sau eșecul de captare devine PASS |
| representative acceptance | referință acustică independentă, poarta de calitate completă, sincronizarea source-to-caption, măsurătorile resurselor long-session și concurrent-source rămân separate |

`LiveCaptureSuite` partajează un raport și conține componenta dispozitivului, componenta dispozitivului
real și categoriile device/ASR E2E actuale. Executările implicite execută doar proiecția dispozitivului;
testele native necesită `atf.speech.capture=true`. E2E necesită suplimentar `atf.speech.sherpa=true` și
profilul său fixat. Furnizați atât `atf.speech.capture.microphone.config`, cât și
`atf.speech.capture.system.config`; nu testează discovers/starts un dispozitiv implicit ca alternativă
pentru configurația explicită lipsă.

Rulați din stadiul TMP deținut, cu depozitul său privat Maven:

```powershell
mvn -B "-Dmaven.repo.local=C:/owned/cache" -pl atf-test-speech -am "-Dtest=LiveCaptureSuite" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.speech.capture=true" "-Datf.speech.sherpa=true" "-Datf.speech.sherpa.config=C:/external/sherpa.yaml" "-Datf.speech.capture.microphone.config=C:/external/microphone.yaml" "-Datf.speech.capture.system.config=C:/external/system.yaml" "-Datf.speech.report.directory=C:/owned/reports" test
```

Selectați individual clasele cu aceleași proprietăți în IntelliJ. Adăugați
`atf.speech.capture.playback=true` numai pentru probele de redare a vorbirii locale autorizate explicit
pentru ambele surse. Carcasa microfonului necesită o cale acustică reală speaker-to-microphone; Ieșirea
implicită a sunetului Java nu este o mapare endpoint-ID atestată. O sondă routing/continuity eșuată nu
poate fi atribuită exclusiv dispozitivului de recunoaștere. Adăugați `atf.speech.report.renderer=FALLBACK`
pentru celălalt redator. Dispozitivele diferite au intrări fizice diferite; rezultatele lor nu trebuie să
se potrivească. Același observation/verdict nu trebuie schimbat niciodată prin randare.

<a id="platform-decision"></a>
## Decizia platformei

WASAPI utilizează puncte finale de captură pentru microfoane și puncte finale de randare partajate pentru
loopback. Windows 10 1703+ acceptă loopback event-driven. Propul motor audio al Windows realizează
conversia channel/rate; ATF nu adaugă nicio reeșantionare personalizată. Un flux de redare silențios
deținut menține activat ceasul de loopback selectat în timpul pauzelor. Redă eșantioane reale zero în
formatul de mixare nativ, fără un reeșantionare suplimentar pentru păstrarea în viață sau liniștea de
captare estimată. Reprezentările zero unsigned/encoded neacceptate sunt respinse înainte de redare.

Contracte primare:

- [Înregistrare loopback Microsoft](https://learn.microsoft.com/en-us/windows/win32/coreaudio/loopback-recording).
- [Capturați steaguri de pachete, ceasuri și eliberați proprietatea](https://learn.microsoft.com/en-us/windows/win32/api/audioclient/nf-audioclient-iaudiocaptureclient-getbuffer).
- [Semnale de conversie și evenimente partajate](https://learn.microsoft.com/en-us/windows/win32/coreaudio/audclnt-streamflags-xxx-constants).
- [Proprietatea nativă a bufferului de redare](https://learn.microsoft.com/en-us/windows/win32/api/audioclient/nf-audioclient-iaudiorenderclient-releasebuffer).
- [Proprietatea sarcinii MMCSS](https://learn.microsoft.com/en-us/windows/win32/api/avrt/nf-avrt-avsetmmthreadcharacteristicsw).
- [JNA 5.19.1 sursă și modificări](https://github.com/java-native-access/jna/tree/5.19.1).
- [Gruparea nativă a pachetelor Chromium și gestionarea markerului inițial](https://chromium.googlesource.com/chromium/src/media/+/d1c24c965ff14f0f6a789bbd0b8482bd13151176/audio/win/audio_low_latency_input_win.cc).

Implementarea Chromium din amonte documentează pozițiile repetate pentru pachetele care aparțin unei părți
native și comportamentul de discontinuitate nedefinit al first-call. Aceasta corectare informată a
prototipului strict inițial de oracol. ATF păstrează o origine inițială marker/native, respinge
discontinuitățile ulterioare și nu adoptă politica de marcaj temporal repaired/fake a Chromium. Regresiile
QPC sunt reținute și invalidează în mod explicit revendicările de sincronizare nativă, nu normalizate.
Limita PCM dobândită începe la primul pachet observat; nu există nicio promisiune de sunet înaintea
acestuia sau prefix silențios dedus.

<a id="reproduction-and-acceptance-status"></a>
## Starea de reproducere și acceptare

Păstrați separat livrarea tehnică, continuitatea fizică și calitatea acustică. Sonda nativă inițială
two-second a acceptat ieșirea canonică de la ambele puncte finale de pe această gazdă Windows. Microfonul
a raportat ulterior discontinuități și anomalii ale ceasului; Loopback inactiv nu a returnat niciun pachet
înainte de incrementul de ceas silențios. Aceste observații au motivat respingerea explicită și ceasul de
randare deținut. Nu sunt dovezi de transcriere real-time de succes.

Rezultatele proaspete ale testului complet și ale randamentului sunt înregistrate în jurnalul de
implementare după verificare. Profilul actual Kroko/native-text închide fostele defecțiuni sintetice fără
a schimba porțile. Nu extrapolați fumul de captare finită la utilizare continuă și nu restabiliți o
corecție fixture-specific.

Pachetele native respinse folosesc același one-based `packetSequence` ca și urmărirea pachetului.
`acceptedPackets` numără numai prefixul acceptat. `droppedSamples` al chitanței lucrătorului măsoară numai
depășirea cozii; zero nu exclude pierderea nativă. O sursă eșuată reține orice coadă neangajată și nu
poate autoriza o transcriere completă sau un rezultat WER.

Profilul two-thread ASR a finalizat o sondă finită a ciclului de viață microphone/ASR; nu a închis
continuitatea loopback-ului sau acceptarea acustică a microfonului. Un experiment de interpret
capture-only nu a îmbunătățit continuitatea și a fost anulat. Reglarea nativă a memoriei tampon este
spațiu de capacitate, nu permisiunea de a ignora o eroare.

<a id="process-verification-context"></a>
## Context de verificare a procesului

Dispozitivul de expirare observed-child locuiește acum la `BoundedProcess`, proprietarul curățării
copacilor. O cusătură de ceas monotonă package-private declanșează același timeout numai după ce un copil
real este publicat atomic; un test separat default-clock încă exercită termenul limită real. Nu a crescut
timpul de expirare a producției. Evacuarea conductelor și așteptările de terminare folosesc fire de
execuție dedicate platformei demon, ca și în cazul celorlalți lucrători Windows; Citirile de blocare a
conductelor Java 21 pot fixa purtătorii virtuali.

Testele protocolului de captare funcțională folosesc bugetul de pregătire implicit existent de 10000 ms.
Termenele negative dedicate încă îl scurtează în mod explicit. Pornirea la rece nu este considerată o
dovadă că a fost îndeplinită o condiție prealabilă two-second child-cleanup. Niciun copil dispărut, PCM
gol sau zero ieșire este PASS.

Adversarul cablului de captare este acum JDK-only, cu o singură cale test-classes. JSON controlat al
acestuia nu folosește mapperul de producție sau constructorii de chitanțe tipizate; cititorul de producție
trebuie să detecteze faptele de sârmă în mod deliberat inconsecvente. Acest lucru elimină pornirea la rece
a serializatorului din dispozitivul de fixare pentru copii și reduce cuplarea Oracle. Limitele de resurse
JVM secundare nu măresc bugetele de pornire, solicitare, oprire, native-continuity sau acoustic-quality.
Adversarul firului Sherpa urmează aceeași graniță JDK-only; controalele sale limitate ASCII sunt date de
fixare, nu un parser de producție JSON. Inițializarea lucrătorului real și acceptarea fizică rămân probe
separate. Așteptarea de terminare nativă delimitată a Sherpa utilizează acum și un fir de execuție dedicat
platformei demon, în concordanță cu proprietarii săi stdout/stderr și cu celelalte granițe de proces
Windows.

[Feedback activ](../feedback/ATF_Speech_Live_Audio_Feedback.md) · [testul fluxului de
lucru](../execution/ATF_Speech_Testing.md) · [jurnal de
implementare](../execution/ATF_Speech_Implementation_Journal.md).

[Implementarea loopback nativă
OBS](https://github.com/obsproject/obs-studio/blob/master/plugins/win-wasapi/win-wasapi.cpp) oferă o
comparație primary-source pentru bufferele de randare zero native-mix. Aceasta a informat implementarea
keepalive; nu este o dovadă că această gazdă a trecut continuitatea sau permisiunea de a ignora o eroare
raportată.

<a id="independent-native-comparison"></a>
## Comparație nativă independentă

O sondă .NET/NAudio 2.2.1 gestionată de task-local, descărcată din registrul oficial NuGet cu chitanțe
package/assembly SHA-256, a exercitat același punct final selectat. Captura sa STA/MMCSS nu avea JNA, ASR,
coadă Java sau oracol de transcriere. A observat **cinci discontinuități ulterioare în 2012 ms la IEEE
float nativ 44,1 kHz/stereo și șase în 2003 ms la PCM16/16 canonic kHz/mono**. Ambele au folosit un
proprietar de randare silențios explicit și un buffer de captură de 1000 ms; nu a fost salvat niciun
sunet.

Aceasta reproduce pierderea independent de legarea Java și ASR. Nu identifică hardware-ul, driverul,
motorul audio sau disputa shared-host ca singura cauză și nu este un etalon de calitate acustică. Nu a
fost adăugat un nou produs .NET. [Comparator fixat](https://www.nuget.org/packages/NAudio.Wasapi/2.2.1) și
[capture API
source](https://github.com/naudio/NAudio/blob/v2.2.1/NAudio.Wasapi/CoreAudioApi/AudioCaptureClient.cs).

Politica actuală de captare respinge aceste semnalizatoare. O legare matură care returnează buffer-uri în
ciuda avertismentelor nu justifică revendicarea audio complet auditabil. Următorul pas de acceptare rămâne
invitatul VirtualBox solicitat, cu dovezi guest/host corelate și vorbire independentă sub aceleași porți
de pierdere, calitate și latență. Un punct final fizic alternativ nu închide acel criteriu.

<a id="c2j9-checkpoint-before-j10-reconciliation"></a>
## Punct de control C2/J9 înainte de reconcilierea J10

Reactorul implicit seven-module trece 773 de cazuri: 756 PASS, 17 explicit opt-in SKIP, zero FAIL/ERROR.
Focalizarea capture/process cu 53 de cazuri și regresia Sherpa wire/cleanup cu 11 cazuri trec.
Verificările native ale consumatorilor Extent termină patru PASS / zece ERORE; Verificările sursei de
rezervă termină două fixare PASS / șase EROARE fizică. Fiecare carcasă sursă fizică respinge o
discontinuitate ulterioară, inclusiv microfon, ASR persistent și redare controlată. Douăsprezece
directoare sursă respinse nu publică nici livrarea completă, nici FINALĂ compusă.

Acestea sunt probe de acceptare fizică nereușite, nu repere de transcriere reușite. Verificarea fișierelor
a întâlnit și patru erori cold-start; cele două cutii ale sale completate păstrează porțile de calitate
originale. Sondele de microfon finite de succes istoric și fumul Kroko concomitent rămân etichetate
separat.

Ambele redare J9 proaspete au fost inspectate într-un browser: aserțiuni colapsate, cozi five-row,
tastatură, captură completă JSON, referințe de solicitare persistentă și diagnosticare efectivă a
erorilor. Previzualizarea efectivă rămâne 240. Metadatele Common System sunt asimetrice (șase câmpuri
Extent față de un câmp alternativ), înregistrate istoric la J0; [contract de
afișare](../governance/libraries/ATF_Platform_Libraries.md#reporting-evidence-contract) fixează valorile implicite
comune. Sursa Reporting, binarele, catalogul rădăcină și proveniența nu sunt rescrise prin această
creștere a dispozitivului. [journal](../execution/ATF_Speech_Implementation_Journal.md) păstrează
domeniile de rulare precise, punctele de control anterioare eșuate și rezultatul curent.

<a id="current-j10-delivery"></a>
## Livrare curentă J10

Live livrat ulterior Reporting J10; Core C2, catalogul seven-module și implementarea audio/ASR rămân
neschimbate. Selecția consumator plus guvernare trece 111 cazuri: 94 PASS, 17 explicit SKIP, zero
FAIL/ERROR. Componentele proaspete de captare din fiecare randament au două PASS de fixare și două ERORI
fizice. Extent respinge discontinuitatea ulterioară; alternativă depășește pornirea sursă înainte de a
exista o chitanță de lucrător. Acestea sunt noi încercări de sursă mărginite, nu reluarea unui prefix
incert. Dovezile native complete ASR/playback de mai sus aparțin lui J9; nu este reetichetat ca o nouă
inferență J10.

Șaisprezece directoare respinse din aceste matrice nu au o livrare completă sau un FINAL compus.
Verificările browserului J10 păstrează vizibilitatea corpului sistemului și afirmația finală în timp ce
scenariul microfonului este comutat cu mouse-ul, Enter și Space. Fallback păstrează comportamentul nativ
disclosure/keyboard. Ambele previzualizări efective rămân 240; decalajul de sistem six-versus-one persistă
la J0.

## VirtualBox capture investigation

Ținta este în mod explicit oaspetele actual Windows: innotek/VirtualBox, patru procesoare logice, 8 GiB
memorie pentru invitați și controlerul emulat High Definition Audio (VEN_8384/DEV_7680). Execuția API-ului
Windows în acel invitat este o sondă reală a punctului final, nu certificarea unui microfon fizic gazdă.
Backend-ul audio al gazdei și programarea gazdei rămân nemăsurate; Numai virtualizarea nu este stabilită
ca unică cauză.

Producătorul a publicat anterior READY sincron după Start nativ. Prin urmare, un stdout blocat ar putea
împiedica toate citirile de pachete native. Publicarea aparține acum unui `CapturePipe` separat; poarta sa
se deschide numai după ce Startul nativ reușește. Testele de regresie blochează READY, observă producția
nativă și necesită OVERFLOW terminal și verifică că Startul eșuat nu emite READY sau PCM. Nu este
introdusă evacuarea cozii, repornirea sursei sau reîncercarea.

Subprocesul nativ folosește acum un fir JDK-only delimitat pentru cerere, READY și primirea terminalului.
JSON rămâne proiecția de audit parent-owned. Interfețele native leagă numai apelurile utilizate, iar
măsurarea CPU terminalului evită configurarea rece management-bean. Diagnosticarea la pornire păstrează
ultima fază observată; Chitanța părintelui, STOP explicit, curățarea nativă, count/hash și toate porțile
de calitate existente de pierdere, pornire, oprire și ASR încă se aplică.

Sondele exploratorii de diagnostic two-second au numărat discontinuitățile ulterioare, mai degrabă decât
să autorizeze captura. Lucrătorul inițial a arătat microphone/system așteptări de aproximativ 301/284 ms
și 19/5 steagurile ulterioare. Un sondaj de 2 ms, programarea Pro Audio, un heap inițial fix și o
închiriere timer-resolution nu au stabilit continuitate. Acele variante nu sunt livrate. Experimentul
temporizatorului a suprapus o construcție și nu poate izola o comparație cauzală. De asemenea, un
experiment dispatcher-cache nu a reușit să stabilească un avantaj de pornire și nu este livrat. Soluția
livrată nu a modificat nicio setare de cronometru, sistem de operare, VM, driver, volum sau
confidențialitate.

Termenul neschimbat de pornire a sursei de 10000 ms include lansarea și pregătirea copiilor; pregătirea
părinte profile/audit este în afara acelei valori existente. Nu este revendicat niciun SLA end-to-end
CLI-start. Discontinuitatea ulterioară rămâne fatală chiar și atunci când publicat PCM este un prefix
valid. Un timeout fără o chitanță terminală nu este reclasificat ca pierdere măsurată de eșantion. Vedeți
matricea de rulare proaspătă în [jurnal de
implementare](../execution/ATF_Speech_Implementation_Journal.md).

<a id="guest-continuity-evidence-beyond-java-scheduling"></a>
## Dovezi privind continuitatea invitaților dincolo de programarea Java

Guest Additions și versiunea host-reported VirtualBox sunt ambele 7.2.22; identitatea controlerului și
endpoint/mix selectat rămân cele înregistrate mai sus. Prima matrice explicit-family respinge toate cele
douăsprezece încercări sursă în ambele randare. Opt chitanțe arată un interval maxim observat de intrare
Java sub tamponul efectiv de 100 ms, inclusiv intervale de buclă de aproximativ 19 ms și intervale de
microfon de aproximativ 30 ms. Patru arată lacune mai mari. Acest lucru nu identifică o singură cauză:
întârzierea start-to-first-packet, serviciul driver/audio-engine și programarea gazdei nu sunt măsurate de
acea statistică. Arată că creșterea cozii Java sau sondarea mai rapidă nu este o explicație demonstrată
pentru fiecare semnalizare.

Un diagnostic delimitat separat a menținut activ ceasul de ieșire al Java Sound cu mostre de randare zero
reale și un preroll inițial one-second, menținut activ pe parcursul celor două rulări de sursă stricte
independente. Atât microfonul, cât și loopback-ul încă resping o discontinuitate nativă ulterioară. Nu s-a
inventat nicio captare a tăcerii; nicio livrare valabilă sau calitatea vorbirii nu a fost certificată.
Soluția duplex nu este adăugată la producție.

Următorul experiment necesită o urmă host/guest-correlated pe același VM: înregistrați backend-ul audio
gazdă și porțiunile Audio/HDA/TM/HM-or-NEM ale VBox.log, apoi corelați încercarea sursă delimitată,
sincronizarea flags/positions/QPC nativă și audio/DPC/ISR invitată. Păstrați eșecurile de pornire
separate. Punctul final gazdă formats/latencies și întârzierea first-packet rămân nemăsurate; Numai
identitatea versiunii nu este cauzalitate. Nicio sarcină de lucru fără legătură nu este oprită, nicio
setare VM/driver/privacy/volume nu este modificată și nu este prescrisă nicio soluție oarbă
timer/power-management. [Referința de depanare
Oracle](https://docs.oracle.com/en/virtualization/virtualbox/7.2/user/Troubleshooting.html) și [Referința
de sincronizare/stivă audio
Microsoft](https://learn.microsoft.com/en-us/windows-hardware/drivers/audio/low-latency-audio) oferă
context de investigație, nu dovada că acest oaspete îndeplinește continuitatea.

<a id="confirmed-host-and-guest-scope"></a>
## Sfera gazdă și invitată confirmată

Operatorul confirmă gazda Windows 11 Home 10.0.26300, rezolvarea implicită la HostAudioWas/WASAPI,
difuzoare de ieșire (Realtek(R) Audio), matrice de microfoane Intel Smart Sound de intrare implicită și
Intel HDA/STAC9221 virtual. Adăugările pentru gazdă și oaspeți versiunea 7.2.22 sunt de asemenea observate
de la invitatul property/driver. Ratele punctelor finale ale gazdei, starea buffer-ului backend și
sincronizarea DPC/ISR nu sunt încă măsurate independent. VM rămâne în funcțiune; nicio setare nu a fost
schimbată.

Loopback pentru invitați observă mixul de randare pentru invitați selectat. Nu achiziționează tot sunetul
de la aplicațiile care rulează pe gazda Windows și nu dovedește că fiecare probă a ajuns la ieșirea fizică
Realtek. Microfonul invitat observă punctul final emulat alimentat de intrarea gazdă selectată; un hash
source/ASR care se potrivește dovedește acea limită observată a invitaților, nu calea acustică fizică
completă din amonte. Unul microfon finit E2E rămâne livrare tehnică fără o revendicare independentă de
calitate.

[referință de backend WASAPI în
amonte](https://github.com/VirtualBox/virtualbox/blob/main/src/VBox/Devices/Audio/DrvHostAudioWasApi.cpp)
citește gazda flags/positions/QPC, în timp ce interfața sa de captură oferă octeți PCM. ATF nu are nicio
dovadă host-side flag/clock în chitanța curentă pentru oaspeți. Această comparație a arhitecturii
main-branch nu este o verificare a sursei 175245 desfășurate sau o dovadă a cauzei steagurilor de oaspeți
observate. Următoarea urmărire corelată trebuie să distingă comportamentul gazdei WASAPI/Intel/Realtek de
emularea HDA și programarea invitaților, cu aceleași porți de audit.

<a id="packet-timing-investigation-and-inaccessible-host-evidence"></a>
## Ancheta de sincronizare a pachetelor și dovezi ale gazdei inaccesibile

Lucrătorul păstrează acum prima întârziere de pachet observată și o coadă de pachet brut delimitată,
inclusiv pachetul respins. Native Start intrarea și returul sunt separate; nici chitanța părintelui nu
este gata. Atlasul de sincronizare definește inelul fix, valorile necunoscute, contextul rândului
most-recent-await și politica de finalizare neschimbată. Nu au loc scrieri de diagnosticare în bucla de
pachete.

Artefactul de eșec al invitatului înregistrează identitatea exactă a sesiunii ASR de la OPEN. De asemenea,
înregistrează eșantioanele confirmate, URI-ul de primire a terminalului și SHA-256 atunci când sunt
disponibile. Exportul metadatelor include acest artefact. Chitanța ASR rămâne în directorul său original
de sesiune.

Primele două matrice de randare execută fiecare paisprezece cazuri: șase de calitate WAV originale și două
dispozitive de proiecție PASS; toate cele șase încercări de sursă efectivă resping DISCONTINUITATEA
ulterioară. Șapte dintre cele douăsprezece intervale maxime de pachete observate sunt sub 100 ms; cinci îl
depășesc. Observarea primului pachet este de 1,35-4,28 ms după revenirea Start, în timp ce Start
entry-to-first-packet este de 16,90-155,86 ms. Maximele Read/ingress sunt sub 2,69/16,52 ms în această
matrice finită. Aceste fapte nu exclud o eroare anterioară a backend-ului și nu stabilesc o cauză unică a
gazdei.

Două diagnostice native separate păstrează aceeași politică de captare și adaugă numai jurnalizare JVM
GC/safepoint limitată. Microfonul completează o livrare tehnică finită; loopback respinge un semnal
ulterior după un interval observat de 230,02 ms fără GC sau punct de siguranță înregistrat. Aceasta
exclude o pauză stop-the-world înregistrată ca singură explicație în acea încercare de loopback, nu
programarea OS/VM sau costul fiecărui JVM. Așteptarea totală inițială include așteptarea evenimentului și
serviciul de ceas; implementarea finală măsoară aceste apeluri separat.

Ambii oaspeți deținut de sesiunea ETW începe returnarea Accesul este refuzat (2147942405). Nu a fost
creată nicio sesiune de urmărire, nicio sesiune globală nu a fost oprită și nicio setare de privilegii sau
VM nu a fost schimbată. Nu există dovezi ETW sau atribuire DPC/ISR de la aceste porniri eșuate. Timpul
nativ rămâne o observație locală, nu o reparație.

Operatorul confirmă că VBox.log nu este accesibil de la acest oaspete. Locația gazdă este
`C:\Users\Cristi\Documents\Codex\Windows 11 VM Clean\Windows 11 VM Clean\Logs\VBox.log`. Singura mapare
curentă este X: la C:\tools\AndroidVMClient, care exclude jurnalele. Această cale este un localizator
operator-provided, nu un artefact read/verified. Următoarea urmărire cauzală necesită jurnalele
Audio/HDA/backend/timing a gazdei read-only și o urmărire de programare a invitaților autorizați corelată
cu o nouă rulare delimitată. Nicio soluție de soluționare a gazdei nu este adoptată numai din identitatea
versiunii sau analogia.

Urmărirea divizată localizează un apel event-wait de 279,27 ms scurs într-o încercare eșuată de loopback;
serviciul de ceas rămâne sub 0,97 ms în această încercare. Se solicită 50 ms de așteptare a evenimentului,
dar aceste observații scurse includ binding/runtime și posibila deprogramare guest/host. Nu sunt
măsurători izolate ale procesorului nucleului sau DPC. Diagnosticarea GC de mai sus este o rulare
separată. [Contractul de așteptare al
Microsoft](https://learn.microsoft.com/en-us/windows/win32/api/synchapi/nf-synchapi-waitforsingleobject)
definește starea de așteptare; nu este adoptată nicio soluție timer/power din acest eșantion.

Un experiment ABBA task-local modifică numai ordinea de pornire a buclei inverse. A1 original respins,
clock-first B1/B2 respins și original A2 completează livrarea tehnică finită. Nu se evaluează calitatea
acustică. Clock-first nu este livrat; trecerea finită inițială nu stabilește captarea continuă stabilă.

Matricea autonomă împărțită expune un TIMEOUT de transport primar cu o chitanță nativă reținută eșuată,
dar fără proiecție JSON. Acest decalaj de audit este acum remediat: după terminarea limitată, părintele
proiectează o chitanță existentă și atașează eșecul nativ ca context secundar. TIMEOUT rămâne principal.
Chitanțe STOPPED/foreign/truncated nu pot transforma incertitudinea în finalizare. Cele patru negative
controlate trec; suitele combinate de mai jos exercită proiecția parentală și diagnostica finală pe surse
proaspete.

<a id="prepared-host-collection-workflow"></a>
## Flux de lucru pregătit pentru colectarea gazdelor

[atlas portabil pentru gazdă/oaspeți](../../tools/speech/diagnostics/README.md) deține acum scripturi
ready-to-run: colecția bounded-memory WPR audio/scheduling/DPC/ISR, instantanee read-only
VBox.log/rotation, unique-instance markers/status/cleanup, interrupted-controller recuperare și export
explicit de recuperare a oaspeților. Cota actuală X: rămâne neschimbată. Pachetul poate fi copiat pe gazdă
independent; Hash-urile source/output păstrează experimentul selectat.

WPR acceptă profilul generat prin enumerarea read-only în invitat. PowerShell 5.1 analizează scripturile,
în timp ce politica locală de execuție a scripturilor blochează -Fișier; politica este neschimbată.
Contractele funcționale folosesc un PowerShell 7, deja permis, selectat în mod explicit. Aceasta este o
dovadă de pregătire cu dispozitive controlate, nu o înregistrare gazdă ridicată sau o concluzie cauzală.

Un ID de corelare partajat nu sincronizează ceasurile. Înainte de a atribui un flag nativ gazdei,
verificați ETL coverage/loss, instanța jurnalului VM și măsurați incertitudinea clock-offset în raport cu
trasarea inițială a invitatului. Inelele de memorie pot suprascrie contextul chiar și atunci când o
comandă iese din zero. Înregistrați supraîncărcarea trasării la compararea ferestrelor independente
control/instrumented sub porți neschimbate. Colectarea efectivă a gazdei, acoperirea urmărilor, calibrarea
ceasului și acceptarea fizică rămân deschise. Diferența de identitate source/ASR este neschimbată.

Creșterea bibliotecii J11 reaceptă valorile implicite ale sistemului și indicele de rezervă neutru cu rapoarte proaspete de fixare PCM. Măsurătorile istorice device/ASR de mai sus își păstrează binarele și rezultatele inițiale.

## Loopback pentru un proces Windows

Pentru `SYSTEM_LOOPBACK`, selectorul `process:<PID>` acceptă un PID întreg pozitiv în forma sa canonică. Validarea profilului îl refuză pentru microfon. Workerul WASAPI păstrează numărul cadrelor, pozițiile și starea pachetelor în urma capturii. Testele de componentă folosesc PCM controlat și verifică rezultatul START/STOP și tratarea întreruperilor. [Selecții de testare](../execution/ATF_Speech_Testing.md)
