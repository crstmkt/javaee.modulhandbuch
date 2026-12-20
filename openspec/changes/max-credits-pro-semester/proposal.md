# Proposal

## Why

Die heutige Grenze „höchstens `maxModuleProSemester` Module je Semester“ (FA-10) misst die falsche
Größe: Entscheidend ist der Workload, den ein Student in einem Semester tragen muss, und der wird
über Credit Points abgebildet. Außerdem zählt sie Wahlpflichtfächer voll mit, obwohl ein Student aus
den Wahlpflichtfächern eines Semesters immer nur eines belegt. Und sie blockiert schon beim Ziehen:
Wer ein Semester umplanen will, etwa ein weiteres Wahlpflichtmodul aufnehmen, muss vorübergehend
überfüllen dürfen.

## What Changes

- **BREAKING** `maxModuleProSemester` wird durch `maxCreditsProSemester` am Modulhandbuch ersetzt
  (beim Anlegen optional, Standard 30). Datenbank, API, Admin-Formular, Planer und Demodaten werden
  umgestellt; bestehende Handbücher erhalten 30.
- Neue Kennzahl **anrechenbare Credits** eines Semesters: Summe der Credits aller Pflichtmodule plus
  die Credits des größten Wahlpflichtmoduls des Semesters (ein Student belegt höchstens ein
  Wahlpflichtfach je Semester). Beispiel: 3 Pflicht à 5 CP + 3 Wahlpflicht à 5 CP = 20 CP.
- Die Platzierungsregel „Maximum je Semester“ entfällt ersatzlos: Anlegen, Verschieben und Ändern
  von Zuordnungen sind nie durch Credits blockiert; Semester dürfen überfüllt werden.
- **Veröffentlichen** wird mit 409 abgelehnt, solange ein Semester mehr anrechenbare Credits als
  `maxCreditsProSemester` hat; die Meldung nennt die betroffenen Semester mit ihren Credits.
- `maxCreditsProSemester` darf jederzeit gesenkt werden, auch unter die aktuelle Belegung; das
  bisherige 409 beim Senken des Maximums entfällt.
- Der Studienverlaufsplan liefert je Semester zusätzlich `creditsAnrechenbar`; `creditsSumme`
  (alle Module) und der Word-Export bleiben unverändert. Der Planer zeigt je Semester
  „anrechenbar/max CP“ und hebt überfüllte Semester als Warnung hervor.

## Capabilities

### New Capabilities
- keine

### Modified Capabilities
- `studienplaner`: FA-10 erlaubt überfüllte Semester, zeigt anrechenbare Credits gegen
  `maxCreditsProSemester` und markiert Überfüllung; Szenarien zu Wahlpflicht-Anrechnung,
  Standardwert, Senken und Anzeige.
- `modulhandbuecher`: FA-02 lehnt das Veröffentlichen eines Handbuchs mit überfülltem Semester ab
  und nennt `maxCreditsProSemester` statt `maxModuleProSemester` unter den gesperrten Kopfdaten.
- `modulzuordnungen`: FA-04 – der Studienverlaufsplan enthält je Semester zusätzlich die
  anrechenbaren Credits.
- `nicht-funktional`: NFA-03 fordert Tests für das Credit-Maximum beim Veröffentlichen inklusive
  Wahlpflicht-Anrechnung statt für das Modulmaximum.

Hinweis: Diese Capabilities stehen derzeit nur als Delta im noch nicht archivierten Change
`add-modulhandbuch-verwaltung`; `openspec/specs/` ist leer. Dieser Change muss **nach**
`add-modulhandbuch-verwaltung` archiviert werden.

## Impact

- Backend: `MaxModuleProSemesterRegel` (entfällt), neue Berechnung `Semesterlast`,
  `ModulhandbuchService` (`veroeffentliche`, `pruefeBelegung`), `Modulhandbuch`,
  `ModulhandbuchDto`, `ModulhandbuchEingabe`, `ModulhandbuchMapper`, `ModulzuordnungRepository`,
  `StudienplanerService`, `StudienverlaufsplanDto`, Demodaten, neue Flyway-Migration `V8`.
- Frontend: `Studienplaner.tsx`, `useStudienplaner.ts`, `ressourcen/modulhandbuecher.tsx`,
  `testdaten.ts`; Veröffentlichen-Aktion (`handbuchAktionen.tsx`) zeigt die 409-Meldung.
- Tests: `PlatzierungsregelnTest`, `ModulhandbuchApiTest`, `KopierenVeroeffentlichenApiTest`,
  `ModulzuordnungApiTest`, `StudienplanerServiceTest`, Frontend-Tests des Planers.
- Doku: `docs/openapi.yaml`, `docs/domain.md`, `docs/ausarbeitung.md`.
- API-Clients, die `maxModuleProSemester` lesen oder schreiben, müssen auf `maxCreditsProSemester`
  umgestellt werden.
