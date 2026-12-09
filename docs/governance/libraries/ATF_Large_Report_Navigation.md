<a id="large-report-navigation--retained-evidence-incremental-work"></a>
# Navigare în rapoarte mari - dovezi reținute, muncă incrementală

## Contract

Rapoartele mari HTML păstrează fiecare comparație furnizată și PNG inline original. Navigarea se modifică
atunci când sunt pregătite metadatele de aspect și sincronizare, nu care dovezi sunt publicate sau cum
este evaluat un verdict de testare.

| Responsibility | Invariant |
|---|---|
| celule de afirmare | previzualizarea implicită nativă rămâne 240; verdictele independente capturate și corpurile complete furnizate rămân neschimbate |
| mese ascunse | fără abonament nerăbdător, măsurare intrinsecă sau redimensionare înainte de vizibilitate; vederile ascunse cunoscute omit și citirile geometriei |
| modificări de aspect | adună rădăcinile afectate o dată pe cadru de animație; descendenții unui strămoș în așteptare nu declanșează o altă scanare subarbore |
| casete de dialog pentru capturi de ecran | UI anexat fără legătură nu rescanează fiecare tabel din document; octeții PNG originali, subtitrările locale și contextul returnat rămân intacte |
| timing | rezolvați marcatorul de execuție original al unei cărți o dată pe trecere de agregare; resetați memoria cache la următoarea trecere, inclusiv marcatorii absenți |
| vederi proiectate | capturați indexul source-owner/scenario o dată pentru fiecare trecere de proiecție și partajați-l în categorii, eșecuri și prezentare generală |
| continut dinamic | scrierile identice class/open sunt ignorate; mutațiile reale se unesc înainte de invalidarea conținutului; mutațiile reale child/text incrementează o revizuire a conținutului; Tabelele new/reopened/resized primesc alocare nativă de coloane; tabelele eliminate retrag observațiile de redimensionare |
| domeniul de aplicare a randamentului | alocatorul tabelului este partajat de Extent și de rezervă; agregarea duratei aparține Extent |

Raportul rămâne self-contained. Această modificare nu mută dovezile într-un alt fișier, nu virtualizează
proprietarii, nu elimină capturi de ecran sau nu înlocuiește observațiile cu rândurile de afirmații.

<a id="permanent-verification"></a>
## Verificare permanenta

| Owner | Proof |
|---|---|
| LargeNavigationFixture | patru proprietari originali, 600 de grupuri de comparare, 12.004 rânduri de comparație capturate și patru puncte de control PNG sintetice complete |
| LargeReportNavigationBrowserComponentTest | comutări repetate de proprietar, căi vizate assertion/PNG și întoarcere; extindere în vrac pe corpul neutru sau cel mult doi proprietari externi selectați în mod explicit; per-owner SHA-256 inventarul cells/bodies original și PNG canonic payloads/references before/after; o mutație a sarcinii utile one-character este respinsă |
| EvidenceTableVisibilityComponentTest | scrierile de prezentare identice nu remasoara; modificările reale cell-style fac; vederile ascunse cunoscute ignoră geometria; dovezile închise rămân structural neatinse; opening/reopening și mutația directă text-node primesc coloane măsurate complete |
| RecordedPublicationTimingComponentTest | execuția și transportul rămân independente de publicare; Markerii removed/replaced se reîmprospătează la o agregare ulterioară |
| familii de browsere adiacente | tabele standard UI/API, aspect alternativ, starea dezvăluirii, etichete sursă și captură de ecran J16 viewport/return contracte |

- Proprietatea opțională atf.navigation.input este implicită la căile vizate.
- Un atf.navigation.expandOwners explicit acceptă cel mult doi indici de proprietar zero-based distincti; duplicatele, indicii negative/out-of-range și cererile nelimitate sunt respinse.
- Fiecare proprietar selectat este extins o dată, cu același inventar de dovezi canonice înainte și după.
- Acest lucru verifică publication/rendering, nu o afacere nouă sau execuția dispozitivului.

<a id="measurement-and-boundaries"></a>
## Măsurarea și limitele

- Pregătirea browserului, interacțiunea cu proprietarul și ceasurile de publicare au domenii diferite.
- Un contract de captură de ecran care trece nu certifică o nouă execuție Android sau oracolul său de afaceri.
- Dovezile necesare foarte mari încă consumă analizatorul, aspectul și memoria de imagine; un buget de conținut nu este o garanție totală HTML sau browser-heap.
- Observațiile de performanță nu transformă niciodată un FAIL capturat în PASS.

Producătorul deține regresii permanente source/JAR. Proveniența consumatorului înregistrează acceptarea curentă binară și independentă; redarea Android arhivată nu certifică o nouă rulare a dispozitivului.

<a id="cold-startup-and-readiness"></a>
## Pornire la rece și pregătire

| Lifecycle | Comportament obligatoriu |
|---|---|
| DOMContentLoaded/load | inițializați o dată și activați doar ținta hash solicitată; un hash gol se deschide Prezentare generală |
| sarcină nativă Spark | reconciliază cele patru href-uri de navigare după ce vânzătorul le rescrie; nu reactivați și nu reporniți ceasul de pregătire |
| readiness | publicați numai după normalizarea cu succes; o defecțiune controlată rămâne nepregătită până la recuperarea reală |
| page load | înregistrați în mod independent cronometrarea de navigare finalizată; o sarcină neterminată rămâne mai degrabă necunoscută decât zero |
| continut dinamic | păstrarea observatorilor, invalidarea revizuirii și normalizarea programată pentru mutațiile ulterioare |
| deadlines | readiness/action 10.000 ms; navigatie 45.000 ms; matricele API existente păstrează 5.000 ms |

J0 menține ColdStartReadinessComponentTest, documentat în [Contractul de
producător](ATF_Large_Report_Navigation.md) definește aceleași limite source/JAR; dovezile de execuție
datate rămân cu eliberarea ambalată. Testul permanent verifică cinci destinații inițiale, legăturile
profunde pentru scenariul de pornire, repararea legăturilor native, încărcarea repetată și
failure/recovery. Un atf.cold.input extern rulează trei procese noi Chromium împotriva aceluiași artefact
complet.

<a id="native-timeline-labels"></a>
## Etichete native ale cronologiei

| Boundary | Invariant |
|---|---|
| Șablon Spark | codificați cheia completă a proprietarului cronologiei ca șir JSON; păstrați ghilimele, rupturile de rând, barele oblice inverse și Unicode |
| captured data | păstrează eticheta exactă a apelantului și durata originală; fără tăiere sau verdict dedus |
| vendor upgrade | eșuează în mod explicit atunci când expresia cheie nativă fixată se modifică, în loc să publice în tăcere un script nevalid |
| dovada permanenta | TimelineTitleEncodingComponentTest execută scriptul încorporat real și respinge erorile de browser; regresiile marcajului de timp rămân separate |

Producătorul deține teste de implementare și permanente source/JAR. Consumatorii păstrează oracole independente de aplicare; martorii externi datați nu devin proaspăt acceptare.
