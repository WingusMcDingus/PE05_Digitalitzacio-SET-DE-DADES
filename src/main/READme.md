# Generador de Sets de Dades amb Gemini (Java)

## Descripció del projecte

Aquest projecte consisteix en una aplicació de consola desenvolupada en **Java** que permet generar, visualitzar i eliminar conjunts de dades utilitzant la **API de Gemini** de Google.

L’objectiu principal és explorar l’ús de la intel·ligència artificial com a eina de suport per a programadors, especialment per a la **generació automàtica de dades de prova**, evitant la introducció manual.

L’aplicació permet interactuar amb la IA mitjançant un **prompt construït internament**, garantint que la resposta obtinguda sigui una **llista Java vàlida** i usable dins del programa.

---

## Funcionalitats principals

* Generar nous sets de dades amb nom personalitzat
* Escollir:

  * Tipus de dada (enters, decimals o text)
  * Nombre d’elements
  * Descripció de les dades a generar
* Visualitzar:

  * Un set concret
  * Tots els sets disponibles
* Eliminar:

  * Un set concret
  * Tots els sets guardats
* Gestió d’errors:

  * Clau d’API no definida
  * Errors de connexió amb Gemini
  * Respostes de la IA amb format incorrecte
  * Opcions de menú no vàlides

---

## Requisits tècnics

* Java 17 o superior
* Maven
* Connexió a Internet
* Clau d’API de Gemini (Google AI Studio)

---

## Configuració del projecte

### 1. Crear el projecte Java

A VS Code:

```
Ctrl + Shift + P
→ Java: Create Java Project
→ Maven
→ maven-archetype-quickstart
→ 1.4
→ com.example
→ demo
```

---

### 2. Afegir dependències (pom.xml)

Dins l’apartat `<dependencies>`:

```xml
<dependency>
  <groupId>com.google.genai</groupId>
  <artifactId>google-genai</artifactId>
  <version>1.30.0</version>
</dependency>
```

Desar el fitxer i refrescar les dependències de Maven.

---

### 3. Configurar la clau d’API

La clau d’API s’ha de definir com a **variable d’entorn**.

#### PowerShell (Windows):

```powershell
$env:GEMINI_API_KEY="LA_TEVA_CLAU"
```

⚠️ **No es pot utilitzar el correu de l’escola per generar la clau.**

---

## Execució del programa

Des de VS Code o terminal:

```bash
mvn compile
mvn exec:java -Dexec.mainClass="com.example.App"
```

---

## Funcionament de l’aplicació

En iniciar-se, el programa mostra un menú amb les opcions següents:

```
1. Generar un nou set de dades
2. Visualitzar un o tots els sets de dades
3. Esborrar un o tots els sets de dades
4. Sortir
```

La generació de dades es fa mitjançant un **prompt estructurat internament**, evitant passar directament el text de l’usuari a la IA.

La resposta de Gemini és validada abans de guardar-se per assegurar que és una **llista Java d’una sola dimensió**.

---

## Decisions de disseny

* El prompt es construeix internament a partir de paràmetres controlats
* El rol del sistema limita la IA a retornar només llistes
* No es guarden dades si el format de resposta no és correcte
* El programa no es bloqueja davant entrades errònies

---

## Autor

**Nom:** Marc Jané
**Assignatura:** (afegeix aquí el nom de l’assignatura)
**Curs:** (afegeix aquí el curs/grup)

---

## Enllaç al repositori

https://aistudio.google.com/app/api-keys

