# Proposal

## Why

Die Obergrenze „höchstens `maxModuleProSemester` Module je Semester“ (FA-10) blockiert die Planung:
Ablegen im Studienplaner und Anlegen/Verschieben über die API werden mit 409 abgelehnt, sobald ein
Semester voll ist, und das Maximum lässt sich nicht unter die Belegung senken. Die fachliche Vorgabe
entfällt; ein Semester soll beliebig viele Module aufnehmen können.

## What Changes

- Die Platzierungsregel „Maximum je Semester“ entfällt: Zuordnungen werden unabhängig von der
  Anzahl der Module im Zielsemester angelegt und verschoben.
- Die Prüfung „`maxModuleProSemester` nicht unter die Belegung senkbar“ (409) entfällt.
- **BREAKING** Das Feld `maxModuleProSemester` wird vollständig entfernt: aus Datenbank (neue
  Migration), Entity, DTO, Eingabe, OpenAPI-Schema, Admin-Formular, Studienplaner-Einstellungen,
  Semesterzeile (`n/max Module`) und Demodaten. Die API liefert das Feld nicht mehr; wird es noch
  gesendet, wird es ignoriert.
- Unverändert bleiben: Semesterbereich 1 bis `anzahlSemester`, ein Modul höchstens einmal je
  Handbuch, 409 beim Verkleinern von `anzahlSemester` unter das höchste belegte Semester.

## Capabilities

### New Capabilities
- keine

### Modified Capabilities
- `studienplaner`: FA-10 verliert die Obergrenze je Semester samt Szenarien (Überschreiten,
  API-Konflikt, Standardwert 6, Senken unter die Belegung); im Planer ist nur noch `anzahlSemester`
  einstellbar.
- `modulhandbuecher`: FA-02 nennt `maxModuleProSemester` nicht mehr unter den gesperrten Kopfdaten
  eines veröffentlichten Handbuchs.
- `nicht-funktional`: NFA-03 fordert keine Tests mehr für „Maximum je Semester“ und das Senken von
  `maxModuleProSemester`.

Hinweis: Diese Capabilities stehen derzeit nur als Delta im noch nicht archivierten Change
`add-modulhandbuch-verwaltung`; `openspec/specs/` ist leer. Dieser Change muss **nach**
`add-modulhandbuch-verwaltung` archiviert werden, damit die MODIFIED-Deltas auf vorhandene
Requirements treffen.

## Impact

- Backend: `MaxModuleProSemesterRegel` (entfällt), `ModulhandbuchService.pruefeBelegung`,
  `Modulhandbuch`, `ModulhandbuchDto`, `ModulhandbuchEingabe`, `ModulhandbuchMapper`,
  `ModulzuordnungRepository` (ungenutzte Abfragen), Demodaten (`Datensatz`, `Demodaten`, JSON),
  neue Flyway-Migration `V8` (Spalte und Check-Constraint löschen).
- Frontend: `Studienplaner.tsx` (Einstellungen, Semesterzeile), `useStudienplaner.ts`,
  `ressourcen/modulhandbuecher.tsx`, `testdaten.ts`.
- Tests: `PlatzierungsregelnTest`, `ModulhandbuchApiTest`, `ModulzuordnungApiTest`,
  `StudienplanerServiceTest`, `KopierenVeroeffentlichenApiTest`, Frontend-Tests des Planers.
- Doku: `docs/openapi.yaml`, `docs/domain.md`, `docs/ausarbeitung.md`.
- API-Clients, die `maxModuleProSemester` lesen, müssen angepasst werden.
