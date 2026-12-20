# Ausarbeitung: Modulhandbuch-Verwaltung

Webanwendung zur Pflege von Studiengängen, Modulen und Modulhandbüchern mit Studienplaner
(Drag-and-drop) und Word-Export. Grundlage sind `docs/requirements.md`, `docs/domain.md`,
`docs/design.md`, `docs/openapi.yaml` und die OpenSpec-Änderung
`openspec/changes/add-modulhandbuch-verwaltung`.

## 1. Starten

Voraussetzung: Java 25 oder neuer. Für den Build zusätzlich Node.js mit npm.

```bash
# bauen (Tests, React-Build, ein JAR)
cd backend
./mvnw package

# starten: H2 im Speicher, Demodaten werden angelegt
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

| Adresse | Inhalt |
|---|---|
| http://localhost:8080/ | Oberfläche (react-admin) |
| http://localhost:8080/api/... | REST-API |
| http://localhost:8080/api-docs | Interaktive API-Dokumentation (Scalar, lädt das Skript aus dem Internet) |
| http://localhost:8080/v3/api-docs | OpenAPI-Beschreibung zur Laufzeit |

Betrieb mit PostgreSQL:

```bash
docker compose up -d                       # im Wurzelverzeichnis
java -jar backend/target/backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=postgres
```

Zugangsdaten über `DB_URL`, `DB_USER`, `DB_PASSWORD`. Im Profil `postgres` werden keine Demodaten
angelegt.

Entwicklung: `./mvnw spring-boot:run` im Ordner `backend`, `npm run dev` im Ordner `frontend`
(Vite-Proxy für `/api`, Oberfläche unter http://localhost:5173). `./mvnw package -DskipFrontend`
baut das JAR ohne React-Build.

## 2. Ablauf zum Nachvollziehen

Die Demodaten sind ein echter Datensatz: das Modulhandbuch des Bachelor-Verbund-Studiengangs
„Angewandte Informatik (Bachelor of Science)“, FPO März 2026, Version „WS 2026/27“
(`docs/VAI_BSc_MHB_FPO26_WS_2026-27_finale_Version.pdf`). Übernommen sind 44 Modulblätter mit allen
Feldern, 13 Dozenten und 93 Literaturangaben. 42 Module sind wie im Studienverlaufsplan auf
9 Semester verteilt, mit den Wahlpflichtblöcken BWL/Recht und den Studienrichtungen
Anwendungsentwicklung, Künstliche Intelligenz und Systemintegration. Die zwei Containermodule
„Praktische Anwendungen von Algorithmen“ und „Rhetorik – Körpersprache erkennen und angemessen
einsetzen“ sind nicht platziert und stehen im Planer in der Liste. Der Datensatz liegt in
`backend/src/main/resources/demo/angewandte-informatik-fpo2026.json`.

1. **Stammdaten ansehen:** Menü „Studiengänge“, „Module“, „Dozenten“, „Literatur“. Listen sind
   sortier- und durchsuchbar. Ein Modul öffnen: Reiter Kopfdaten (mit berechnetem Selbststudium),
   Lehrveranstaltungen, Inhalte, Personen und Literatur.
2. **Handbuch öffnen:** Menü „Modulhandbücher“, Filter nach Studiengang und Status, Eintrag
   „WS 2026/27“ anklicken.
3. **Studienplaner:** In der Liste oder Bearbeitungsansicht „Studienplaner“ wählen
   (`/modulhandbuecher/1/planer`).
   - Das Containermodul „Praktische Anwendungen von Algorithmen“ aus der rechten Liste in Semester 7
     ziehen (Wahlpflichtmodul 1). Die Zuordnung wird sofort gespeichert.
   - Eine Karte in ein anderes Semester oder innerhalb des Semesters an eine andere Stelle ziehen.
   - Eine Karte zurück in die Liste ziehen: Die Zuordnung wird entfernt, das Modul bleibt erhalten.
   - An einer Karte Art und Studienrichtung ändern.
   - Jede Semesterzeile zeigt die anrechenbaren Credits gegen das Maximum, etwa „15/30 CP“ in
     Semester 4: Dort liegen 30 CP, von den vier Wahlpflichtmodulen zählt aber nur eines.
   - Oben „Max. CP je Semester“ auf 15 setzen: Der Wert wird gespeichert, Semester 1, 2, 3, 6 und 9
     (je 20 anrechenbare CP) werden als überfüllt hervorgehoben. „Veröffentlichen“ wird jetzt
     abgelehnt, die Meldung nennt jedes überfüllte Semester. Danach das Maximum wieder auf 30 setzen.
4. **Kopieren:** In der Bearbeitungsansicht „Kopieren“, neue Version „WS 2027/28“. Die Kopie ist ein
   Entwurf mit eigenen Zuordnungen auf dieselben Module.
5. **Veröffentlichen:** „Veröffentlichen“ am Handbuch „WS 2026/27“. Danach lehnt die API Änderungen
   an Kopfdaten und Zuordnungen sowie das Löschen mit Konflikt ab; im Planer erscheint die Meldung.
6. **Export:** „Word-Export“ lädt `modulhandbuch-1.docx` herunter: Titelseite, Studienverlaufsplan
   mit Credit-Summen je Semester, Modulblätter nach Semester.
7. **API:** Unter `/api-docs` lassen sich alle Aufrufe ausprobieren, zum Beispiel
   `GET /api/modulhandbuecher/1/studienverlaufsplan`.

## 3. Anforderungen und Umsetzung

| Anforderung | Umsetzung | Nachweis (Tests) |
|---|---|---|
| FA-01 Studiengänge | `studiengang/*`, Ressource „Studiengänge“; Löschen mit Handbüchern 409 | `StudiengangApiTest` |
| FA-02 Modulhandbücher | `handbuch/*`; Version je Studiengang eindeutig, Kopie (Prototype), Veröffentlichen, Sperre | `ModulhandbuchApiTest`, `KopierenVeroeffentlichenApiTest` |
| FA-03 Module | `modul/*`, Formular mit Reitern; `selbststudium` berechnet | `ModulApiTest` |
| FA-04 Zuordnen | `zuordnung/*`, Platzierungsregeln (Strategy), Studienverlaufsplan | `PlatzierungsregelnTest`, `StudienplanerServiceTest`, `ModulzuordnungApiTest`, `StudienverlaufsplanApiTest` |
| FA-06 Word-Export | `export/*` (Template Method, Builder, Apache POI) | `WordExportTest`, `ExportEndpunktTest` |
| FA-07 Oberfläche | `frontend/src/ressourcen`, `frontend/src/planer` | Vitest, Build und Lint |
| FA-08 REST-API | Konventionen aus `docs/openapi.yaml`, Fehlerobjekt `{status, meldung, felder}` | `OpenApiAbgleichTest`, `FehlerHandlerTest` |
| FA-09 Dozenten, Literatur | `dozent/*`, `literatur/*`; Löschen bei Verwendung 409 | `DozentApiTest`, `LiteraturApiTest` |
| FA-10 Studienplaner | `planer/Studienplaner.tsx`, `useStudienplaner.ts` (dnd-kit), `StudienplanerService` (Facade) | `logik.test.ts`, `useStudienplaner.test.ts`, `Studienplaner.test.tsx` |
| NFA-01 Technik | Spring Boot 4, React 19, react-admin 5, Vite; Frontend nur über REST | – |
| NFA-02 Keine Redundanz | Selbststudium, Notengewicht, Verlaufsplan werden berechnet | `StudienverlaufsplanApiTest` |
| NFA-03 Tests | 128 Backend-Tests (JUnit, MockMvc), 31 Frontend-Tests (Vitest) | `./mvnw test`, `npm test` |
| NFA-04 API-Doku | Scalar unter `/api-docs`, springdoc unter `/v3/api-docs` | `ApiDokuTest` |
| FA-05, FA-11, NFA-05 | optional, nicht umgesetzt; `format=pdf` antwortet mit 501 | `ExportEndpunktTest` |

## 4. Fachkonzeptmodell

Verbindlich ist `docs/domain.md`. Das Modell ohne technische Klassen:

```mermaid
classDiagram
    direction LR

    class Studiengang {
        +Long id
        +String name
        +String abschluss
        +int gesamtCredits
    }

    class Modulhandbuch {
        +Long id
        +String version
        +String pruefungsordnung
        +LocalDate gueltigAb
        +Status status
        +int anzahlSemester
        +int maxCreditsProSemester
    }

    class Modulzuordnung {
        +Long id
        +int studiensemester
        +Art art
        +String studienrichtung
        +int position
    }

    class Modul {
        +Long id
        +String kennnummer
        +String titel
        +int credits
        +int workload
        +int kontaktzeit
        +int dauerSemester
        +Haeufigkeit haeufigkeit
        +String lernergebnisse
        +String inhalte
        +String lehrUndLernformen
        +String formaleVoraussetzungen
        +String inhaltlicheVoraussetzungen
        +String pruefungsform
        +String pruefungsvorleistung
        +String vergabeVoraussetzungen
        +String verwendung
        +String sonstiges
        +selbststudium() int
    }

    class Lehrveranstaltung {
        +Long id
        +String art
        +double sws
        +Integer gruppengroesse
    }

    class Dozent {
        +Long id
        +String titel
        +String vorname
        +String nachname
    }

    class Literatur {
        +Long id
        +String autoren
        +String titel
        +Integer jahr
        +String auflage
        +String verlag
    }

    class Status {
        <<enumeration>>
        ENTWURF
        VEROEFFENTLICHT
    }

    class Art {
        <<enumeration>>
        PFLICHT
        WAHLPFLICHT
    }

    class Haeufigkeit {
        <<enumeration>>
        WINTERSEMESTER
        SOMMERSEMESTER
        JEDES_SEMESTER
    }

    Studiengang "1" --> "*" Modulhandbuch : hat Versionen
    Modulhandbuch "1" *-- "*" Modulzuordnung : enthält
    Modulzuordnung "*" --> "1" Modul : verweist auf
    Modul "1" *-- "*" Lehrveranstaltung : besteht aus
    Modul "*" --> "0..1" Dozent : modulbeauftragter
    Modul "*" --> "*" Dozent : lehrende
    Modul "*" --> "*" Literatur : empfiehlt
```

Abgeleitet und nicht gespeichert: `Modul.selbststudium()` = Workload − Kontaktzeit; im
Studienverlaufsplan `notengewicht` = Credits / Gesamtcredits des Studiengangs sowie die
Credit-Summe je Semester.

## 5. Architektur

**Backend** (`backend/`, Paket `de.javaee.modulhandbuch.backend`), geschichtet in Controller,
Service und Repository:

| Paket | Inhalt |
|---|---|
| `studiengang`, `dozent`, `literatur`, `modul`, `handbuch`, `zuordnung` | Entity, Repository (Spring Data JPA), Eingabe- und Ausgabe-DTO (Records), Mapper, Service, Controller |
| `export` | `HandbuchExporter` (Template Method), `WordHandbuchExporter`, `HandbuchDokumentBuilder` (Builder, Apache POI), `ExportService` |
| `api` | Listenabfrage (`page`, `size`, `sort`, `ids`), Header `X-Total-Count`, Filter (Specifications) |
| `fehler` | Fachausnahmen und `FehlerHandler`: 400 mit Feldern, 404, 409, 501 |
| `config` | Scalar-Seite, Auslieferung des React-Builds mit Fallback auf `index.html` |
| `demo` | Demodaten im H2-Betrieb |

Muster nach `docs/domain.md`: Layered Architecture, Repository, DTO und Mapper, Facade
(`StudienplanerService`), Strategy (`Platzierungsregel` mit `SemesterImBereichRegel`,
`ModulNurEinmalRegel`), Builder, Template Method, Prototype
(`Modulhandbuch.kopie`, `Modulzuordnung.kopieFuer`).

Datenbank: Flyway-Migrationen `V1` bis `V8` in portablem SQL; H2 im PostgreSQL-Modus für
Entwicklung und Tests, PostgreSQL im Profil `postgres`. Hibernate prüft das Schema nur
(`ddl-auto: validate`).

**Frontend** (`frontend/`): react-admin mit eigenem Data-Provider (`src/dataProvider.ts`), der die
API-Konventionen übersetzt (Seiten ab 0, `X-Total-Count`, Fehlerobjekt). Ressourcen in
`src/ressourcen`, Studienplaner als eigene Route in `src/planer`: reine Logik (Drop → Aktion),
ein Hook mit optimistischer Anzeige und Rücksprung bei Fehlern, die Komponente mit dnd-kit.

**Auslieferung:** `./mvnw package` baut das Frontend (`npm ci`, `npm run build`) und kopiert
`frontend/dist` nach `classpath:/static`. Router-Pfade ohne Dateiendung außerhalb von `/api`,
`/v3` und `/api-docs` liefern `index.html`; das Frontend nutzt dafür den BrowserRouter.

## 6. Screenshots

Aufgenommen mit den Demodaten (Chrome, 1440 × 900 bzw. 1600 × 1000). Die Seiten des
Word-Exports sind mit LibreOffice in PDF umgewandelt und als Bild gerendert.

**Modulliste** mit Suche, Sortierung und Paginierung (44 Module):

![Modulliste](screenshots/01-modulliste.png)

**Modulformular** am Beispiel „Java Enterprise Edition“: Kopfdaten mit berechnetem
Selbststudium, Lehrveranstaltungen als Liste, Inhalte:

![Modulformular, Kopfdaten](screenshots/02-modul-kopfdaten.png)
![Modulformular, Lehrveranstaltungen](screenshots/03-modul-lehrveranstaltungen.png)
![Modulformular, Inhalte](screenshots/04-modul-inhalte.png)

**Handbuchliste** mit Filtern nach Studiengang und Status, Aktionen Studienplaner und Word-Export:

![Handbuchliste](screenshots/05-handbuchliste.png)

**Studienplaner**: Semester als Raster mit Credit-Summe und Belegung, rechts die noch nicht
platzierten Module. Volle Semester sind orange markiert. Wird ein Modul in ein volles Semester
gezogen, lehnt das Backend ab (409), die Karte springt zurück und die Meldung erscheint am
unteren Fensterrand, also auch dann, wenn weiter unten im Raster abgelegt wurde:

![Studienplaner](screenshots/06-studienplaner.png)
![Studienplaner, Semester voll](screenshots/07-planer-semester-voll.png)

**Word-Export** (A4, Arial): Titelseite; Studienverlaufsplan mit Kopfzeile, die sich auf jeder
Seite wiederholt, Semester als verbundene Zelle je Gruppe, Studienrichtung unter der Art und
hervorgehobener Summe je Semester; Modulblatt als zweispaltige Tabelle:

![Export, Titelseite](screenshots/08-export-titelseite.png)
![Export, Studienverlaufsplan](screenshots/09-export-studienverlaufsplan.png)
![Export, Modulblatt](screenshots/10-export-modulblatt.png)

## 7. Entscheidungen

Entscheidungen zu Widersprüchen und Lücken der Quelldokumente (siehe
`openspec/changes/add-modulhandbuch-verwaltung/design.md`):

| Nr. | Entscheidung |
|---|---|
| 1 | `kontaktzeit` (Stunden) am Modul; Lehrveranstaltung hat `art`, `sws`, `gruppengroesse` |
| 2 | Höchstens ein Modulbeauftragter, mehrere Lehrende |
| 3 | Art überall PFLICHT und WAHLPFLICHT |
| 4 | `notengewicht` nur im Studienverlaufsplan; `selbststudium` im Modul-DTO |
| 5 | `Literatur.jahr` optional |
| 6 | Template Method gehört zum Kern, nur `PdfHandbuchExporter` ist optional |
| 7 | `maxCreditsProSemester` beim Anlegen optional, Standard 30; anrechenbar sind Pflichtmodule plus das größte Wahlpflichtmodul (ersetzt die frühere Höchstzahl an Modulen je Semester) |
| 8 | Titelseite: Studiengang, Version, Prüfungsordnung, gültig ab |
| 9 | Konfiguration in `application.yaml` |
| 10 | Endpunkte im `ModulzuordnungController`, Logik im `StudienplanerService` |
| 11 | FA-07 und FA-08 gelten für FA-01 bis FA-04, FA-06, FA-09, FA-10 |
| L1 | Veröffentlichtes Handbuch nicht änderbar und nicht löschbar (409); Kopieren und Export erlaubt |
| L2 | `format=pdf` liefert 501, solange FA-11 fehlt |
| L3 | Semesteranzahl unter die Belegung senken: 409; Credit-Maximum frei senkbar, überfüllte Semester verhindern erst das Veröffentlichen (409) |

Entscheidungen während der Umsetzung:

- Mapper von Hand statt MapStruct (in `docs/domain.md` nur als Beispiel genannt).
- Unbekannte Dozenten- oder Literatur-IDs in einem Modul ergeben 400; eine leere Kennnummer wird
  als `null` gespeichert, damit die Eindeutigkeit nur für gesetzte Kennnummern gilt.
- `position` ohne Angabe ist 0 (wie in `docs/openapi.yaml`): Eine neue Karte steht vorn im
  Semester. Der Planer sendet die Position immer mit.
- Ein Handbuch wird mit seinen Zuordnungen gelöscht; ein Modul mit Zuordnung kann nicht gelöscht
  werden (409).
- Fallback auf `index.html` nur für Pfade ohne Dateiendung, damit fehlende Dateien 404 bleiben.
- Demodaten nur im H2-Betrieb, angelegt über die Services aus einer JSON-Datei, die aus dem echten
  Modulhandbuch erzeugt wurde. Was das Fachmodell nicht abbildet (Container, Studiensemester-Angaben
  wie „3./7. Semester“, Häufigkeit „nach Bedarf“, Modulbeauftragte ohne Namen), steht im Feld
  „Sonstiges“ des Moduls. Rechnerarchitektur nennt im Modulblatt das 4. Semester, der
  Studienverlaufsplan das 2.; platziert ist nach dem Studienverlaufsplan.
- Meldungen von react-admin selbst (Schaltflächen, Paginierung) sind englisch; ein deutsches
  Sprachpaket ist nicht eingebunden.
