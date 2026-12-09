# Validarea API în J3

J0 deține implementarea comună. J3 consumă surse și teste selectate. Proveniența bootstrap consemnează snapshot-ul inițial, iar sincronizările ulterioare păstrează istoricul.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":21,"rankSpacing":18,"padding":7}}}%%
flowchart LR
    Data["Corp răspuns"] -->|parsează o dată| Context["Context de evaluare"]
    Context -->|aplică| Rule["Regulă de validare"]
    Rule --> Result["Strict/avertisment"]
```

<details>
<summary><strong>Legendă — responsabilități și limite</strong></summary>

- Contextul deține o singură evaluare a răspunsului și deleagă parsarea strictă către Core.
- Evaluarea calității Speech este un contract separat, deținut de atf-speech.

</details>

<details>
<summary><strong>Referințe — surse și probe</strong></summary>

- [Prezență și containere](src/test/java/atf/validation/JsonPresenceContractTest.java)
- [Probe de schemă](src/test/java/atf/validation/JsonSchemaContractTest.java)

</details>

<a id="contract-json-și-subset-de-schemă"></a>

## JSON și subsetul de schemă acceptat

| Graniță | Contract executabil |
| --- | --- |
| Prezență | Documentul invalid, calea invalidă, lipsa și prezența sunt distincte. Null explicit este prezent. |
| Căi | $.item[0].id, item.id și escape-uri JSON Pointer valide. Refuză wildcard, filtru și coborârea recursivă. |
| Egalitate scalară | jsonPathEquals și everyArrayItemEquals cer valori scalare. |
| Verificare preliminară a schemei | Verifică toate ramurile independent de instanță. Acceptă scheme obiect sau boolean. |
| Tipuri și obiecte | `type` · `enum` · `required` · `properties` · `additionalProperties` |
| Array-uri și șiruri | `items` · `minItems` · `maxItems` · `minLength` · `maxLength` · `pattern` |
| Numere și metadate | Limite BigDecimal inclusive, comparații numerice exacte și valori numerice integrale pentru integer. Doar URI draft 2020-12 și adnotările suportate. |
| Refuz | Refuză formele invalide și cuvintele-cheie nesuportate precum const, $ref și format. Șirurile folosesc codepoint-uri Unicode și regex Java. |

Strict produce FAIL. Warning păstrează rândurile negative și starea WARNING. Valorile integrale decid rezultatul înaintea proiecției de 240 de caractere. JsonDocuments din Core refuză cheile duplicate, JSON-ul malformat și conținutul ulterior.

## Content-Type semantic

- contentTypeJson() deleagă către MediaTypes.isJson din Core. Tipurile concrete application/json și +json sunt acceptate, inclusiv text/json și text/vnd.atf+json. Tipul și subtipul sunt insensibile la majuscule.
- Refuză lipsa valorii, jsonp, wildcard-ul, listele și text/plain al cărui parametru doar menționează application/json. contentTypeContains literal rămâne disponibil independent.
- userItem, userCollection, postItem, postCollection și relationshipCollection folosesc regula semantică. Clasificarea Content-Type și verificarea conținutului JSON sunt distincte.

[Contractul tipului media](src/test/java/atf/validation/media/JsonMediaTypeContractTest.java) · [Sincronizarea surselor](../docs/execution/ATF_Workspace_Synchronization.md)
