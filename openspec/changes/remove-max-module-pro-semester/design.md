# Design

## Context

Die Obergrenze ist heute an drei Stellen durchgesetzt (Motivation: siehe proposal.md):

- `MaxModuleProSemesterRegel` als dritte `Platzierungsregel` (`@Order(3)`), die bei Anlegen und
  Verschieben einer Zuordnung mit 409 abbricht.
- `ModulhandbuchService.pruefeBelegung`, das beim Ändern der Kopfdaten sowohl `anzahlSemester` als
  auch `maxModuleProSemester` gegen die Belegung prüft.
- Datenbank: Spalte `max_module_pro_semester INTEGER NOT NULL DEFAULT 6` mit
  `ck_modulhandbuch_max_module` aus `V6__modulhandbuch.sql`; Betrieb mit PostgreSQL, Tests mit H2 im
  PostgreSQL-Modus. Flyway-Migrationen reichen bis `V7`.

Das Frontend zeigt das Maximum im Studienplaner (`n/max Module`-Chip, Eingabefeld „Max. Module je
Semester“) und im Admin-Formular; geprüft wird dort nichts, abgelehnte Ablagen kommen als 409 vom
Backend.

## Goals / Non-Goals

**Goals:**
- Feld und beide Prüfungen restlos entfernen, ohne die übrigen Platzierungsregeln oder die
  `anzahlSemester`-Prüfung zu verändern.

**Non-Goals:**
- Kein Ersatz durch eine weiche Warnung oder einen Richtwert.
- Keine Änderung an Credits-Summen, Word-Export oder Kopierlogik über das Entfernen des Feldes
  hinaus.

## Decisions

1. **Spalte per neuer Migration `V8__modulhandbuch_ohne_max_module.sql` löschen**, nicht `V6`
   ändern. `V6` ist bereits angewendet (Demo-/Entwicklungsdatenbanken), eine Änderung bräche die
   Flyway-Prüfsumme. Inhalt: `ALTER TABLE modulhandbuch DROP CONSTRAINT ck_modulhandbuch_max_module;`
   und `ALTER TABLE modulhandbuch DROP COLUMN max_module_pro_semester;` – beides läuft auf
   PostgreSQL und H2 (PostgreSQL-Modus). Alternative „Spalte stehen lassen und nur nicht mehr
   mappen“ verworfen: toter Datenbestand mit Default und Check-Constraint wäre irreführend.

2. **`MaxModuleProSemesterRegel` löschen** statt sie zu deaktivieren. Die Regeln werden als
   `List<Platzierungsregel>` injiziert; das Entfernen der Bean genügt, `ModulNurEinmalRegel` und
   `SemesterImBereichRegel` bleiben mit ihrer Reihenfolge unverändert.

3. **`pruefeBelegung` auf `anzahlSemester` reduzieren** (Signatur ohne Maximum) und
   `ModulzuordnungRepository.belegungJeSemesterAbsteigend` sowie
   `countByHandbuchIdAndStudiensemesterAndIdNot` entfernen, sofern danach ungenutzt.

4. **API: Feld aus `ModulhandbuchEingabe`, `ModulhandbuchDto` und `docs/openapi.yaml` streichen.**
   Clients, die `maxModuleProSemester` weiter senden, erhalten keinen Fehler: Spring Boot
   deserialisiert mit `FAIL_ON_UNKNOWN_PROPERTIES=false` (im Projekt nicht überschrieben), das Feld
   wird ignoriert. Ein Test hält dieses Verhalten fest. Alternative „Feld als deprecated
   weiterführen“ verworfen: Nutzer hat vollständiges Entfernen gewählt, und es gibt keine externen
   Clients außer dem eigenen Frontend.

5. **Frontend:** `RasterEinstellungen` behält nur das Feld „Semester“; `aendereRaster` nimmt nur
   noch `anzahlSemester`. `SemesterZeile` verliert `max` und den `n/max`-Chip; die Anzahl der
   Karten wird nicht gesondert angezeigt (Credits-Chip bleibt). Das `key` der Einstellungen hängt nur
   noch an `anzahlSemester`.

6. **Demodaten:** `Datensatz` verliert die Komponente, `Demodaten` den Parameter, die JSON-Datei die
   Eigenschaft. Da Jackson unbekannte Felder ignoriert, wäre ein Rest in der JSON harmlos, wird aber
   trotzdem entfernt.

## Risks / Trade-offs

- [Daten gehen verloren: gespeicherte Maximalwerte verschwinden mit `DROP COLUMN`] → fachlich
  gewollt; ein Rollback stellt die Spalte mit Default 6 wieder her (siehe unten).
- [Archiv-Reihenfolge: Deltas modifizieren Requirements, die erst mit `add-modulhandbuch-verwaltung`
  in `openspec/specs/` landen] → diesen Change erst nach jenem archivieren; im Proposal vermerkt.
- [Doku driftet: `docs/domain.md` und `docs/ausarbeitung.md` nennen das Feld und die Regeln] →
  eigene Task zum Nachziehen inklusive Klassendiagramm und Regeltabellen.

## Migration Plan

1. Deploy mit `V8`; Flyway entfernt Constraint und Spalte beim Start.
2. Rollback: Code-Stand vor dem Change plus manuelle Gegenmigration
   (`ADD COLUMN max_module_pro_semester INTEGER NOT NULL DEFAULT 6` und Check-Constraint) und
   Eintrag `V8` aus `flyway_schema_history` entfernen; frühere Maximalwerte sind dann alle 6.
