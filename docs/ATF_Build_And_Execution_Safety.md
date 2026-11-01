# ATF J3 — build și execuție sigură

## Pe scurt

Build-ul și testele agentului rulează într-un director TMP unic.
Live-ul conține surse, documentație și perechile Core/Reporting JAR/POM aprobate;
output-urile intermediare rămân în staging.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Live["Live"] -->|capturează| Baseline["Manifest"]
    Baseline -->|izolează| Stage["TMP"]
    Stage -->|verifică| Proof["Build + probe"]
    Proof -->|reconciliază| Guard["Guard Core"]
    Guard -->|promovează| Approved["Fișiere aprobate"]
```

<details>
<summary><strong>Legendă — scope și promovare</strong></summary>

- Manifestul fixează căile aprobate și hash-urile live înaintea scrierii.
- Drift-ul blochează promovarea; nu se folosește mirror, reset sau ștergere implicită.
- Atomicitatea este per fișier, nu per lot sau între workspace-uri.
- Se verifică starea live efectivă după orice eroare de promovare.

</details>

## Execuție

- Copiază numai sursele și livrabilele declarate; exclude `target`, `artifacts`, `.git`, IDE și cache-uri.
- Nu reutiliza stage-ul altui proces și nu rula două build-uri Maven în același stage.
- Pentru rulări paralele ale consumerilor binari, folosește cache Maven TMP separat.
- Bootstrap-ul Maven instalează perechile Core/Reporting existente; nu reconstruiește bibliotecile din sursa vecină.
- Nu instala Python, drivere, servicii sau modele prin lifecycle-ul Maven.
- Capturarea microfonului sau a ieșirii Windows cere lansare explicită; testele implicite nu ating device-uri.
- Modelul, audio-ul și transcripturile operaționale rămân în directoare configurate în afara checkout-ului.
- Excepția de source este corpusul mic, explicit cerut pentru testare, în `atf-test-speech/src/test/resources/audio`; hash-urile și proveniența sunt guvernate.

## Raport și livrare

Un raport are nume proaspăt și este închis înaintea notificării consolei.
Pentru schimbări de renderer ori adaptor se inspectează artifactul nou în TAB,
cu expand/collapse, keyboard, scroll, verdicturi și rândul final.

Se promovează numai fișierele aprobate prin `AtfPromotionGuard`. Se recitesc
linkurile, POM-urile, proveniența și hash-urile; rapoartele și logurile nu se
copiază în live.

Regulile comune și sursele de mentenanță sunt în
[protocolul de sincronizare](ATF_Workspace_Synchronization.md).
