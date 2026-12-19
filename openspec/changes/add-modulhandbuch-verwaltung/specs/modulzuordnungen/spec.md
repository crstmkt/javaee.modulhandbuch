# Spec Delta

## Purpose

Zuordnung von Modulen zu einem Modulhandbuch mit Studiensemester, Art (Pflicht, Wahlpflicht) und
optionaler Studienrichtung. Grundlage für Studienplaner, Verlaufsplan und Export.

## ADDED Requirements

### Requirement: FA-04 Module zuordnen
Das System SHALL ein Modul einem Modulhandbuch mit `studiensemester` und `art` (PFLICHT oder
WAHLPFLICHT) zuordnen, optional mit `studienrichtung`. Das `studiensemester` MUST mindestens 1 und
höchstens `anzahlSemester` des Handbuchs sein. Ein Modul MUST je Handbuch höchstens einmal
zugeordnet sein. Eine Zuordnung verweist auf das Modul, nicht auf eine Kopie davon.

#### Scenario: Modul zuordnen
- **WHEN** ein Modul einem Handbuch mit `studiensemester` 1 und `art` PFLICHT zugeordnet wird
- **THEN** ist die Zuordnung gespeichert und hat eine `id`
- **AND** die Zuordnungen des Handbuchs enthalten dieses Modul in Semester 1

#### Scenario: Wahlpflichtmodul mit Studienrichtung
- **WHEN** ein Modul mit `art` WAHLPFLICHT und `studienrichtung` "Künstliche Intelligenz" zugeordnet wird
- **THEN** werden `art` und `studienrichtung` an der Zuordnung gespeichert

#### Scenario: Semester kleiner als 1
- **WHEN** ein Modul mit `studiensemester` 0 zugeordnet wird
- **THEN** wird die Zuordnung abgelehnt und nichts gespeichert

#### Scenario: Semester außerhalb des Handbuchs
- **WHEN** ein Modul einem Handbuch mit `anzahlSemester` 6 in Semester 7 zugeordnet wird
- **THEN** wird die Zuordnung als Konflikt mit einer Meldung abgelehnt

#### Scenario: Modul doppelt im Handbuch
- **WHEN** ein Modul einem Handbuch zugeordnet wird, dem es bereits zugeordnet ist
- **THEN** wird die Zuordnung als Konflikt mit einer Meldung abgelehnt

#### Scenario: Dasselbe Modul in verschiedenen Handbüchern
- **WHEN** ein Modul zwei verschiedenen Handbüchern zugeordnet wird
- **THEN** werden beide Zuordnungen gespeichert

#### Scenario: Zuordnung ändern
- **WHEN** `studiensemester`, `position`, `art` oder `studienrichtung` einer Zuordnung geändert werden
- **THEN** sind die neuen Werte gespeichert
- **AND** Handbuch und Modul der Zuordnung bleiben unverändert

#### Scenario: Zuordnung in veröffentlichtem Handbuch
- **WHEN** einem veröffentlichten Handbuch ein Modul zugeordnet oder eine seiner Zuordnungen geändert oder entfernt wird
- **THEN** wird die Aktion als Konflikt mit einer Meldung abgelehnt

#### Scenario: Zuordnung entfernen
- **WHEN** eine Zuordnung entfernt wird
- **THEN** ist das Modul dem Handbuch nicht mehr zugeordnet
- **AND** das Modul selbst bleibt erhalten

#### Scenario: Studienverlaufsplan ableiten
- **WHEN** der Studienverlaufsplan eines Handbuchs abgerufen wird
- **THEN** enthält er je Studiensemester die zugeordneten Module mit `titel`, `credits`, `art`, `studienrichtung` und `notengewicht` sowie die Summe der `credits`
- **AND** der Plan entsteht allein aus den Zuordnungen und wird nicht gespeichert

#### Scenario: Notengewicht im Verlaufsplan
- **WHEN** ein Modul mit `credits` 5 in einem Handbuch eines Studiengangs mit `gesamtCredits` 180 im Verlaufsplan steht
- **THEN** ist sein `notengewicht` 5/180, berechnet aus `credits` und `gesamtCredits` des Studiengangs
