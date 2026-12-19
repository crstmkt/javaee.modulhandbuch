# Proposal

## Why

Modulhandbücher mehrerer Studiengänge werden heute als einzelne Word-Dokumente gepflegt. Module,
Dozenten und Literatur werden dabei mehrfach erfasst, und der Studienverlaufsplan wird von Hand
nachgezogen. Eine webbasierte Anwendung soll diese Daten einmal halten, Module per Drag-and-drop
in Semester einplanen und das Handbuch samt Verlaufsplan als Word-Datei erzeugen
(Grundlage: `docs/requirements.md`, `docs/domain.md`, `docs/design.md`, `docs/openapi.yaml`,
`docs/tasks.md`).

## What Changes

- Neue Anwendung aus Spring-Boot-Backend und React/react-admin-Frontend, ausgeliefert als ein JAR.
- Verwaltung von Studiengängen, Modulhandbüchern, Modulen, Dozenten und Literatur mit Löschschutz
  für verwendete Einträge.
- Zuordnung von Modulen zu Handbüchern mit Semester, Art (Pflicht, Wahlpflicht) und optionaler
  Studienrichtung, geprüft durch Platzierungsregeln.
- Studienplaner mit Drag-and-drop (dreispaltige Ansicht), jede Änderung sofort über die REST-API
  gespeichert.
- Kopieren und Veröffentlichen von Modulhandbüchern als eigene Endpunkte.
- Word-Export (.docx) je Handbuch mit Modulblättern und Studienverlaufsplan.
- REST-API nach `docs/openapi.yaml` mit Paginierung, Sortierung, Filtern, `X-Total-Count`,
  `ids`-Abruf und einheitlichem Fehlerschema; interaktive Dokumentation mit Scalar.
- Optionale Erweiterungen (FA-05 Modulversionen, FA-11 PDF-Export, NFA-05 LCARS-Frontend) werden
  als Anforderungen festgehalten, aber in dieser Change nicht umgesetzt.

## Capabilities

### New Capabilities

- `studiengaenge`: Studiengänge anlegen, anzeigen, ändern, löschen (FA-01).
- `modulhandbuecher`: Modulhandbücher je Studiengang mit Version, Status, Kopieren und
  Veröffentlichen (FA-02).
- `module`: Module mit den Feldern der Vorlage, Lehrveranstaltungen, Dozenten und Literatur (FA-03).
- `modulzuordnungen`: Zuordnung eines Moduls zu einem Handbuch mit Semester und Art (FA-04).
- `handbuch-export`: Word-Export eines Handbuchs mit Modulblättern und Studienverlaufsplan (FA-06).
- `web-oberflaeche`: Bedienbarkeit der Funktionen über die Web-UI (FA-07).
- `rest-api`: REST-API mit Konventionen, Fehlerbehandlung und interaktiver Dokumentation
  (FA-08, NFA-04).
- `dozenten-literatur`: Dozenten und Literatur verwalten und wiederverwenden (FA-09).
- `studienplaner`: Drag-and-drop-Planer je Modulhandbuch (FA-10).
- `nicht-funktional`: Technologiestack, keine redundante Datenhaltung, automatisierte Tests der
  Geschäftsregeln (NFA-01, NFA-02, NFA-03).
- `optional`: Nur bei Restzeit umzusetzende Anforderungen (FA-05, FA-11, NFA-05). Nicht Teil der
  Aufgabenliste dieser Change.

### Modified Capabilities

Keine. Es gibt noch keine Specs unter `openspec/specs/`.

## Impact

- `backend/`: Spring Boot (bereits angelegt mit JPA, Flyway, Validation, H2, PostgreSQL-Treiber).
  Neu: Entities, Repositories, Services, Controller, DTOs und Mapper, Flyway-Migrationen,
  springdoc, Apache POI, Scalar-Seite, Profil `postgres`.
- `frontend/`: Vite, React, react-admin, dnd-kit (bereits angelegt). Neu: Data-Provider,
  Ressourcen-Seiten, Studienplaner-Route, Export-Button.
- Repository-Wurzel: `docker-compose.yml` für PostgreSQL; Build bindet das Frontend in das JAR ein.
- API-Vertrag: `docs/openapi.yaml` ist maßgeblich; ein Test gleicht ihn mit `/v3/api-docs` ab.
