# Mentenanță, proveniență și ediții

Fă schimbările la proprietarul contractului, verifică-le într-un staging izolat și promovează doar căile declarate. Păstrează cele două ediții ale manualului aliniate la aceleași contracte.

<a id="provenance"></a>

## Urmărirea unei dependențe până la producător

| Înregistrare | Folosește-o pentru a verifica |
| --- | --- |
| [POM-ul reactorului](../../pom.xml) | Modulele sursă, versiunile pachetelor selectate și bootstrap-ul binar. |
| [Proveniența bootstrap](../../bootstrap-provenance.json) | Originea și identitatea surselor comune folosite la inițializarea workspace-ului. |
| [Proveniența bibliotecilor](../../library-provenance.json) | Identitatea JAR/POM livrată, dovezile producătorului și acceptanța specifică fiecărui consumator, dacă este consemnată. |
| [Catalogul binar](../../lib/README.md) | Perechile binare locale și traseele către proprietarii lor din J0. |

J0 deține schimbările bibliotecilor comune și regresiile generale de Reporting. J3 deține integrarea Speech și acceptanța independentă a unui binar identificat. Păstrează rezultatele istorice cu coordonata și domeniul original al dovezii. [Bibliotecile platformei](../governance/libraries/ATF_Platform_Libraries.md) · [Contractul de consum Core](../governance/libraries/ATF_Core_Consumer.md)

<a id="staging"></a>

## Staging, verificare și promovare

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Live["Checkout live"] -->|fixează| Manifest["Manifest"]
    Manifest -->|referință| Guard["Guard Core"]
    Stage["Staging TMP"] -->|căi verificate| Guard
    Guard -->|coincide| Promoted["Promovare"]
    Guard -.->|diferențe| Reconcile["Reconciliere"]
```

<details>
<summary><strong>Legendă — manifest, izolare și stare live</strong></summary>

- Manifestul declară căile selectate și identitatea lor live înaintea editării. Guard-ul verifică din nou starea live înainte de promovare.
- TMP găzduiește build-ul, cache-urile și dovezile generate. Folosește un staging propriu și un cache Maven izolat pentru rulări paralele.
- Promovarea este atomică per fișier. După un conflict sau eșec parțial, inspectează starea live înainte să reîncerci.

</details>

<details>
<summary><strong>Referințe — implementare și contracte</strong></summary>

- [Contractul de build și execuție](../execution/ATF_Build_And_Execution_Safety.md)
- [Sincronizarea workspace-ului](../execution/ATF_Workspace_Synchronization.md)
- [Contractul de sincronizare Core](../../lib/README.Core.md)

</details>

- Păstrează modelele, executabilele native, audio-ul operațional, capturile și artefactele generate în afara surselor live. Fixture-urile mici fixate folosesc arborele declarat de resurse de test.
- Selectează probele pentru comportamentul afectat și consemnează dovezile. Trimite un defect comun al rendererului către J0 cu o dovadă reproductibilă.
- Păstrează modificările concurente și reverifică amprentele fișierelor promovate și legăturile. Păstrează întrebările de acceptanță deschise în feedback-ul proprietarului relevant.

<a id="editions"></a>

## Mentenanța edițiilor engleză și română

Edițiile în engleză și română sunt pe `main` și `main_RO`. Au în corespondență 1:1 toate README-urile proiectului și capitolele din `docs/handbook`. Catalogul README-urilor este în index.

| Când schimbi | Verifică în ambele ediții |
| --- | --- |
| Contracte și exemple | Tradu aceeași condiție, excepție și limită. Păstrează echivalente comenzile executabile, opțiunile, identificatorii, unitățile și numerele. |
| Navigare și tabele | Păstrează aliniate ID-urile stabile ale ancorelor, destinațiile linkurilor, secțiunile și forma tabelelor. Tradu etichetele și descrierile. |
| Diagramă și legendă | Păstrează ID-urile nodurilor, direcțiile și tipurile muchiilor. Tradu etichetele vizibile și păstrează o legendă locală și referințele la sursă. |
| Afirmație bazată pe dovezi | Citește sursa în ambele ediții și păstrează granița exactă a verificării. |

Referințele specializate și jurnalul de implementare sunt înregistrări sursă. Citește-le în limba originală când urmărești o decizie istorică sau o dovadă punctuală. [Jurnal](../execution/ATF_Speech_Implementation_Journal.md) · [Feedback activ](../feedback/README.md)

[Manual](../README.md) · [Prezentarea proiectului](../../README.md)
