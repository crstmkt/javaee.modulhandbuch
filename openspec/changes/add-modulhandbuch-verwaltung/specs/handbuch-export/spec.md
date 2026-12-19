# Spec Delta

## Purpose

Erzeugung eines Modulhandbuchs als Word-Datei (.docx) mit Modulblättern und Studienverlaufsplan.

## ADDED Requirements

### Requirement: FA-06 Word-Export
Das System SHALL je Modulhandbuch eine .docx-Datei erzeugen. Sie MUST eine Titelseite, einen
Studienverlaufsplan (Module je Semester mit Credits und Credit-Summe) und alle zugeordneten Module
mit ihren Feldern, sortiert nach Studiensemester, enthalten. Layout und Inhaltsverzeichnis sind
nicht festgelegt.

#### Scenario: Export als Download
- **WHEN** der Export eines vorhandenen Handbuchs ohne Angabe eines Formats abgerufen wird
- **THEN** liefert das System eine .docx-Datei als Download

#### Scenario: Titelseite
- **WHEN** ein Handbuch exportiert wird
- **THEN** beginnt das Dokument mit einer Titelseite mit dem Namen des Studiengangs, `version`, `pruefungsordnung` und `gueltigAb` des Handbuchs

#### Scenario: Reihenfolge der Teile
- **WHEN** ein Handbuch exportiert wird
- **THEN** folgen im Dokument Titelseite, Studienverlaufsplan und Modulblätter in dieser Reihenfolge

#### Scenario: Alle Module mit ihren Feldern
- **WHEN** ein Handbuch mit fünf zugeordneten Modulen exportiert wird
- **THEN** enthält das Dokument für jedes der fünf Module ein Modulblatt mit den Feldern aus FA-03, einschließlich Lehrveranstaltungen, Modulbeauftragtem, Lehrenden und Literatur

#### Scenario: Reihenfolge nach Semester
- **WHEN** ein Handbuch mit Modulen in den Semestern 3, 1 und 2 exportiert wird
- **THEN** erscheinen die Modulblätter in der Reihenfolge Semester 1, 2, 3

#### Scenario: Studienverlaufsplan im Dokument
- **WHEN** ein Handbuch exportiert wird, dessen Semester 1 Module mit 5, 5 und 10 Credits enthält
- **THEN** enthält das Dokument einen Studienverlaufsplan, der in Semester 1 diese drei Module mit ihren Credits und die Summe 20 zeigt

#### Scenario: Veröffentlichtes Handbuch exportieren
- **WHEN** ein Handbuch im `status` VEROEFFENTLICHT exportiert wird
- **THEN** liefert das System die .docx-Datei wie bei einem Entwurf

#### Scenario: PDF angefordert, solange FA-11 fehlt
- **WHEN** der Export mit `format=pdf` abgerufen wird und FA-11 nicht umgesetzt ist
- **THEN** antwortet das System mit Status 501 und einem Fehlerobjekt mit Meldung

#### Scenario: Export eines unbekannten Handbuchs
- **WHEN** der Export für eine nicht vorhandene Handbuch-`id` abgerufen wird
- **THEN** antwortet das System mit „nicht gefunden“ und liefert keine Datei
