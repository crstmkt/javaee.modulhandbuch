# Spec Delta

## Purpose

Interaktive Planung eines Modulhandbuchs: Module per Drag-and-drop in Semester ziehen, verschieben
und entfernen, wobei jede Änderung sofort gespeichert wird.

## ADDED Requirements

### Requirement: FA-10 Studienplaner (Drag-and-drop)
Das System SHALL je Modulhandbuch eine dreispaltige Ansicht bieten: links Menüleiste, Mitte ein
Raster mit einer Zeile je Semester, rechts die durchsuchbare Liste der noch nicht zugeordneten
Module. Module SHALL per Drag-and-drop zugeordnet, verschoben und entfernt werden. Je Semester MUST
höchstens `maxModuleProSemester` Module (Standard 6) liegen. Jede Änderung MUST sofort über die
REST-API gespeichert werden.

#### Scenario: Dreispaltige Ansicht
- **WHEN** ein Benutzer den Studienplaner eines Handbuchs mit `anzahlSemester` 6 öffnet
- **THEN** sieht er links die Menüleiste, in der Mitte sechs Semesterzeilen mit den zugeordneten Modulen als Karten und rechts die Liste der verfügbaren Module

#### Scenario: Liste zeigt nur freie Module
- **WHEN** einem Handbuch das Modul "Mathematik für Informatiker 1" zugeordnet ist
- **THEN** erscheint dieses Modul nicht in der Liste rechts
- **AND** die Liste lässt sich nach einem Suchbegriff filtern

#### Scenario: Modul in ein Semester ziehen
- **WHEN** ein Benutzer ein Modul aus der Liste in Semester 2 zieht
- **THEN** wird sofort eine Zuordnung mit `studiensemester` 2 über die REST-API gespeichert
- **AND** die Karte erscheint in Semester 2 und das Modul verschwindet aus der Liste

#### Scenario: Zwischen Semestern verschieben
- **WHEN** ein Benutzer eine Karte von Semester 2 nach Semester 3 zieht
- **THEN** wird `studiensemester` der Zuordnung sofort auf 3 geändert

#### Scenario: Reihenfolge innerhalb eines Semesters
- **WHEN** ein Benutzer eine Karte innerhalb eines Semesters an eine andere Stelle zieht
- **THEN** wird die `position` der Zuordnung gespeichert und die Karten erscheinen in dieser Reihenfolge

#### Scenario: Zurück in die Liste ziehen
- **WHEN** ein Benutzer eine Karte aus dem Raster zurück in die Liste zieht
- **THEN** wird die Zuordnung sofort entfernt und das Modul erscheint wieder in der Liste

#### Scenario: Maximum je Semester überschritten
- **WHEN** ein Benutzer ein Modul in ein Semester zieht, das bereits `maxModuleProSemester` Module enthält
- **THEN** wird das Ablegen abgelehnt und der Grund angezeigt
- **AND** die Karte kehrt an ihren vorherigen Platz zurück und es wird nichts gespeichert

#### Scenario: Maximum gilt auch für die API
- **WHEN** über die REST-API eine Zuordnung in ein Semester angelegt oder verschoben wird, das bereits `maxModuleProSemester` Module enthält
- **THEN** antwortet die API mit Konflikt und einer Meldung, zum Beispiel „In Semester 3 sind höchstens 6 Module erlaubt.“

#### Scenario: Standardwert für das Maximum
- **WHEN** ein Handbuch ohne Angabe von `maxModuleProSemester` angelegt wird
- **THEN** ist `maxModuleProSemester` 6

#### Scenario: Maximum unter die Belegung senken
- **WHEN** `maxModuleProSemester` auf 4 gesenkt wird, obwohl ein Semester 5 Module enthält
- **THEN** wird die Änderung als Konflikt mit einer Meldung abgelehnt und das Maximum bleibt unverändert

#### Scenario: Planer für veröffentlichtes Handbuch
- **WHEN** ein Benutzer in einem veröffentlichten Handbuch eine Karte zieht oder an einer Karte etwas ändert
- **THEN** lehnt die REST-API die Änderung als Konflikt ab
- **AND** die Karte kehrt an ihren vorherigen Platz zurück und die Meldung wird angezeigt

#### Scenario: Art und Studienrichtung an der Karte ändern
- **WHEN** ein Benutzer an einer Karte die `art` auf WAHLPFLICHT und die `studienrichtung` auf "Systemintegration" setzt
- **THEN** werden beide Werte sofort an der Zuordnung gespeichert

#### Scenario: Semesteranzahl und Maximum einstellen
- **WHEN** ein Benutzer im Studienplaner `anzahlSemester` oder `maxModuleProSemester` des Handbuchs ändert
- **THEN** wird der Wert gespeichert und das Raster entsprechend angezeigt
