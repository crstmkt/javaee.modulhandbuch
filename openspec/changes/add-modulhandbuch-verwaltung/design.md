# Design

## Context

Motivation siehe `proposal.md`. Grundlage dieses Designs sind `docs/design.md` (technische
Entscheidungen) und `docs/domain.md` (verbindliches Fachmodell und Architektur). Beide werden hier
unverändert übernommen; dieses Dokument fasst sie für die Umsetzung zusammen und verweist für
Details auf die Quellen. Der API-Vertrag ist `docs/openapi.yaml`.

Ist-Stand im Repository:
- `backend/`: Spring Boot 4.2.1, Java 25, mit Data JPA, Flyway (inkl. `flyway-database-postgresql`),
  Validation, WebMVC, H2, PostgreSQL-Treiber, H2-Konsole. Nur `BackendApplication` und
  `application.yaml`. Es fehlen springdoc und Apache POI.
- `frontend/`: Vite, React 19, TypeScript, react-admin 5, `@dnd-kit/core`. Nur das Vite-Gerüst.
- `backend/` enthält ein eigenes `.git`-Verzeichnis (verschachteltes Repository).

## Goals / Non-Goals

**Goals:**
- Alle Kern-Anforderungen (FA-01 bis FA-04, FA-06 bis FA-10, NFA-01 bis NFA-04) umsetzen.
- Den Entwurf so schneiden, dass FA-05 (Modulversionen) und FA-11 (PDF) später ohne Umbau
  der Handbuch-, Planer- und Exportlogik ergänzt werden können.
- Ein JAR, das ohne Zusatzinstallation mit H2 startet.

**Non-Goals:**
- Umsetzung von FA-05, FA-11, NFA-05 (Capability `optional`).
- Testcontainers gegen PostgreSQL (in `docs/tasks.md` als optional C geführt).
- Layout und Inhaltsverzeichnis des Word-Dokuments, Anmeldung und Rollen (A-01),
  Wahlpflichtblöcke und Container (A-06).

## Decisions

### Stack (aus `docs/design.md`)

| Bereich | Entscheidung |
|---|---|
| Backend | Spring Boot, Spring Data JPA, Bean Validation |
| Frontend | React, react-admin, TypeScript, Vite, dnd-kit für den Studienplaner |
| API | REST, JSON, Vertrag in `docs/openapi.yaml`, Laufzeitbeschreibung von springdoc, TypeScript-Typen daraus generiert |
| API-Oberfläche | Scalar statt Swagger UI, statische Seite unter `/api-docs`, liest `/v3/api-docs`; `springdoc.swagger-ui.enabled=false`; in Produktion per Profil abschaltbar |
| Word-Export | Apache POI |
| Migrationen | Flyway, portables SQL ohne datenbankspezifische Typen, dieselben Skripte für H2 und PostgreSQL; lange Texte als `TEXT` |
| Tests | JUnit 5, Spring Boot Test |

### Datenbank (aus `docs/design.md`)

- Entwicklung und Tests: H2 im Standardprofil, `MODE=PostgreSQL`.
- Konfiguration in `application.yaml` (wie im Repository), Produktion: PostgreSQL im Profil `postgres`
  (`application-postgres.yaml`), `docker-compose.yml` im Repository.
- Regeln zusätzlich als Constraints: Unique (Handbuch, Modul), Unique `Modul.titel`, Unique
  `Modul.kennnummer`, Unique (Studiengang, Version), Fremdschlüssel überall ohne Kaskade auf
  verwendete Einträge.
- Alternative „nur Service-Prüfung“ verworfen: Constraints sichern die Regeln auch bei
  Nebenläufigkeit ab; der Service prüft zusätzlich, um eine verständliche 409-Meldung zu liefern.

### Fachmodell (aus `docs/domain.md`, verbindlich)

Klassen und Felder genau wie im Klassendiagramm (Stand nach den Entscheidungen vom 2026-12-18): `Studiengang`, `Modulhandbuch`, `Modulzuordnung`,
`Modul`, `Lehrveranstaltung`, `Dozent`, `Literatur`, Enums `Status`, `Art`, `Haeufigkeit`. Keine
zusätzlichen Klassen oder Felder. Abgeleitete Werte (`selbststudium`, `notengewicht`,
Studienverlaufsplan) werden berechnet, nicht gespeichert (NFA-02). `kontaktzeit` (Stunden) liegt am
`Modul`, nicht an `Lehrveranstaltung` (`art`, `sws`, `gruppengroesse`). Ein Modul hat höchstens einen
Modulbeauftragten und beliebig viele Lehrende. `Literatur.jahr` ist optional (`Integer`).

### Architektur (aus `docs/domain.md`)

| Pattern | Umsetzung | Grund |
|---|---|---|
| Layered Architecture | Controller → Service → Repository | Trennung REST, Geschäftsregeln, Datenzugriff |
| Repository | Spring Data JPA `*Repository` | Datenzugriff hinter Interfaces |
| DTO + Mapper | z. B. `ModulMapper` (MapStruct), Entities verlassen die Service-Schicht nicht | `selbststudium` im Modul-DTO; `notengewicht` nur im Studienverlaufsplan, berechnet aus `credits` und `Studiengang.gesamtCredits` |
| Facade | `StudienplanerService` (`platziere`, `entferne`); die Endpunkte `/modulzuordnungen` liegen im `ModulzuordnungController`, einen `StudienplanerController` gibt es nicht | eine Schnittstelle für den Planer |
| Strategy | `Platzierungsregel` mit `ModulNurEinmalRegel`, `SemesterImBereichRegel`, `MaxModuleProSemesterRegel`, als Beans in `List<Platzierungsregel>` injiziert | jede Regel einzeln testbar, neue Regeln ohne Umbau |
| Builder | `HandbuchDokumentBuilder` (Apache POI), genutzt vom `WordHandbuchExporter` | Dokument schrittweise aufbauen |
| Template Method (Kern) | abstrakter `HandbuchExporter.exportiere` mit festem Ablauf: Titelseite, Verlaufsplan, Modulblätter nach Semester, Abschluss; `WordHandbuchExporter` in Schritt 9; nur `PdfHandbuchExporter` ist optional (FA-11) | weiteres Format ohne Änderung des Ablaufs |
| Prototype (tiefe Kopie) | `ModulhandbuchService.kopiere`: neue Zuordnungen, Module nur referenziert | FA-02 |

Eine verletzte Regel wirft eine Fachausnahme; ein zentraler Exception-Handler bildet sie auf `409`
mit Schema `Fehler` ab, Validierungsfehler auf `400` mit `felder`, unbekannte IDs auf `404`, eine
noch nicht umgesetzte Funktion (`format=pdf` ohne FA-11) auf `501`.

### Sperre veröffentlichter Handbücher

- Ein veröffentlichtes Handbuch ist nicht änderbar (Kopfdaten und Zuordnungen) und nicht löschbar:
  `409`. Kopieren und Exportieren bleiben erlaubt; die Kopie ist ein Entwurf.
- Die Prüfung liegt zentral im Service: `ModulhandbuchService` für Kopfdaten und Löschen,
  `StudienplanerService` für Anlegen, Ändern und Entfernen von Zuordnungen. Sie ist keine
  `Platzierungsregel`, weil sie auch das Entfernen betrifft und das Modell keine weitere Klasse
  vorsieht.
- `/veroeffentlichung` antwortet mit `409`, wenn das Handbuch schon veröffentlicht ist oder keine
  Zuordnung hat.
- Ohne FA-05 wirken Änderungen am Modul weiterhin auch in veröffentlichten Handbüchern; die Sperre
  betrifft nur Handbuch und Zuordnungen.

### Kopfdaten ändern

- `maxModuleProSemester` ist beim Anlegen optional, Standard 6.
- `anzahlSemester` oder `maxModuleProSemester` unter die aktuelle Belegung zu senken ergibt `409`.

### API-Konventionen (aus `docs/openapi.yaml`)

- Basis `/api`; `page` ab 0, `size` (Standard 25, max. 200), `sort=feld,asc|desc`, Filter als
  Query-Parameter, `ids=1,2,3` für getMany, `q` für Freitext.
- Gesamtzahl im Header `X-Total-Count`; Listen als JSON-Array.
- DELETE antwortet 200 mit dem gelöschten Objekt (react-admin).
- Ein eigener react-admin-Data-Provider bildet diese Konventionen ab. Sie bleiben für andere
  Clients harmlos (Vorbereitung NFA-05).
- Ein Test gleicht Pfade und Methoden aus `/v3/api-docs` mit `docs/openapi.yaml` ab.

### Auslieferung (aus `docs/design.md`)

- React-Build als statische Dateien im Spring-Boot-JAR; Router-Pfade außerhalb `/api` fallen auf
  `index.html` zurück.
- Entwicklung: Vite-Dev-Server mit Proxy für `/api`, kein CORS.
- Struktur: `backend/`, `frontend/`, `openspec/`, `docs/`; ein späteres `frontend-lcars/` daneben.

### Erweiterungspfad FA-05 (aus `docs/domain.md`)

Inhaltliche Felder wandern später in `Modulversion`; `Modulzuordnung` verweist dann darauf.
Handbuch- und Planerlogik verwenden nur die Zuordnung und bleiben deshalb unverändert. Bis dahin
wirken Änderungen am Modul in allen Handbüchern (Spec `module`).

## Risks / Trade-offs

- [H2 und PostgreSQL verhalten sich trotz `MODE=PostgreSQL` unterschiedlich] → Migrationen als
  portables SQL; in Schritt 10 Migrationen auf beiden Datenbanken prüfen; Testcontainers optional.
- [Vertrag und Code laufen auseinander] → Abgleichstest `/v3/api-docs` gegen `docs/openapi.yaml`.
- [Optimistisches Drag-and-drop zeigt kurz einen ungültigen Zustand] → bei 409 Karte zurücksetzen
  und Meldung anzeigen (Spec `studienplaner`).
- [Ohne FA-05 ändern Moduländerungen auch den Inhalt veröffentlichter Handbücher, obwohl Handbuch und
  Zuordnungen gesperrt sind] → bewusst akzeptiert (FA-05 „Bis dahin gilt“), Erweiterungspfad oben.
- [Verschachteltes `backend/.git`] → vor dem ersten Commit klären, ob es entfernt werden soll.

## Migration Plan

Neuanwendung, keine Datenübernahme. Schema entsteht durch Flyway beim Start. Rollback: vorheriges
JAR starten; Migrationen sind nur vorwärts gerichtet.

## Entscheidungen zu Widersprüchen und Lücken (2026-12-18)

Die Widersprüche aus den Quelldokumenten sind entschieden; `docs/domain.md`, `docs/openapi.yaml`,
`docs/requirements.md` (FA-04, A-04) und `docs/design.md` (Dateiname der Konfiguration) sind angepasst.

| Nr. | Entscheidung |
|---|---|
| 1 | `kontaktzeit` (Stunden) am Modul; Lehrveranstaltung hat `art`, `sws`, `gruppengroesse` |
| 2 | Höchstens ein Modulbeauftragter (0..1), mehrere Lehrende |
| 3 | Überall PFLICHT und WAHLPFLICHT |
| 4 | `notengewicht` nur im Studienverlaufsplan, nicht im Modul-DTO; Methode an `Modul` entfällt; `selbststudium` bleibt im Modul-DTO |
| 5 | `Literatur.jahr` optional (`Integer`) |
| 6 | Template Method ist Kern (Schritt 9), nur `PdfHandbuchExporter` optional |
| 7 | `maxModuleProSemester` beim Anlegen optional, Standard 6 |
| 8 | Titelseite gehört zu FA-06: Studiengang, Version, Prüfungsordnung, gültig ab |
| 9 | Konfigurationsdatei `application.yaml` |
| 10 | Kein `StudienplanerController`; `ModulzuordnungController` mit Logik im `StudienplanerService` |
| 11 | FA-07 und FA-08 gelten für FA-01 bis FA-04, FA-06, FA-09, FA-10; FA-05 nur, wenn umgesetzt |
| L1 | Veröffentlichtes Handbuch: nicht änderbar, nicht löschbar (409); Kopieren und Export erlaubt; `/veroeffentlichung` 409, wenn schon veröffentlicht oder ohne Zuordnung |
| L2 | `format=pdf` antwortet mit 501, solange FA-11 fehlt |
| L3 | `maxModuleProSemester` unter die Belegung senken: 409 |
| L4 | Annahmen A-01 bis A-06 bestätigt |

Offene Fragen gibt es derzeit keine.
