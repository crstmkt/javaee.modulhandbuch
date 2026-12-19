# Spec Delta

## Purpose

Übergreifende Qualitätsanforderungen: vorgegebener Technologiestack mit API-only-Frontend, keine
redundante Datenhaltung und automatisierte Tests der Geschäftsregeln.

## ADDED Requirements

### Requirement: NFA-01 Technologiestack und Trennung über die REST-API
Das Backend MUST mit Spring Boot, das Frontend MUST mit React und react-admin in TypeScript und Vite
umgesetzt werden. Das Frontend MUST ausschließlich über die REST-API auf das Backend zugreifen.

#### Scenario: Frontend nutzt nur die REST-API
- **WHEN** das Frontend Daten lädt oder speichert
- **THEN** geschieht das ausschließlich über Aufrufe unter `/api`, wie sie in `docs/openapi.yaml` beschrieben sind

#### Scenario: Stack
- **WHEN** das Projekt gebaut wird
- **THEN** entsteht das Backend aus einem Spring-Boot-Projekt in `backend/` und das Frontend aus einem Vite-Projekt mit React, react-admin und TypeScript in `frontend/`

### Requirement: NFA-02 Keine redundante Datenhaltung
Das System MUST jede Information nur einmal speichern. Abgeleitete Werte (Selbststudium,
Notengewicht, Studienverlaufsplan) MUST bei Bedarf berechnet und SHALL NOT gespeichert werden.

#### Scenario: Selbststudium folgt Workload und Kontaktzeit
- **WHEN** `kontaktzeit` eines Moduls von 18 auf 30 geändert wird, bei `workload` 125
- **THEN** liefert das nächste Laden `selbststudium` 95, ohne dass ein weiterer Wert geändert wurde

#### Scenario: Notengewicht folgt den Gesamt-Credits
- **WHEN** `gesamtCredits` eines Studiengangs von 180 auf 210 geändert wird
- **THEN** zeigt der Studienverlaufsplan seiner Handbücher das `notengewicht` jedes Moduls als `credits` / 210

#### Scenario: Verlaufsplan folgt den Zuordnungen
- **WHEN** eine Zuordnung verschoben oder entfernt wird
- **THEN** spiegelt der nächste Abruf des Studienverlaufsplans die Änderung wider, ohne dass ein Plan gespeichert wurde

#### Scenario: Dozenten und Literatur nur einmal
- **WHEN** derselbe Dozent in zwei Modulen verwendet wird
- **THEN** existiert er nur einmal im Datenbestand

### Requirement: NFA-03 Automatisierte Tests der Geschäftsregeln
Jede Geschäftsregel aus FA-01 bis FA-04, FA-06, FA-09 und FA-10 MUST durch automatisierte Tests
abgedeckt sein, die im Build ausgeführt werden.

#### Scenario: Regeln sind getestet
- **WHEN** die Tests des Backends ausgeführt werden
- **THEN** prüfen sie mindestens Löschschutz, Eindeutigkeit von Titel, Kennnummer und Version, Semesterbereich, höchstens eine Zuordnung je Modul und Handbuch, Maximum je Semester, Senken von `anzahlSemester` und `maxModuleProSemester`, Sperre veröffentlichter Handbücher, Kopie ohne Änderung des Originals, berechnete Werte und den Inhalt des Word-Exports

#### Scenario: Verletzte Regel lässt den Build scheitern
- **WHEN** eine Geschäftsregel im Code entfernt wird
- **THEN** schlägt mindestens ein automatisierter Test fehl
