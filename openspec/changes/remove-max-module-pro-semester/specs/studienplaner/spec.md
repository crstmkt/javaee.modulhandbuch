# Spec Delta

## MODIFIED Requirements

### Requirement: FA-10 Studienplaner (Drag-and-drop)
Das System SHALL je Modulhandbuch eine dreispaltige Ansicht bieten: links Menüleiste, Mitte ein
Raster mit einer Zeile je Semester, rechts die durchsuchbare Liste der noch nicht zugeordneten
Module. Module SHALL per Drag-and-drop zugeordnet, verschoben und entfernt werden. Die Anzahl der
Module je Semester MUST NOT begrenzt sein. Jede Änderung MUST sofort über die REST-API gespeichert
werden.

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

#### Scenario: Beliebig viele Module je Semester im Planer
- **WHEN** ein Benutzer ein Modul in ein Semester zieht, das bereits 6 Module enthält
- **THEN** wird die Zuordnung gespeichert und das Semester zeigt 7 Karten

#### Scenario: Beliebig viele Module je Semester über die API
- **WHEN** über die REST-API eine Zuordnung in ein Semester angelegt oder verschoben wird, das bereits 6 Module enthält
- **THEN** wird die Zuordnung gespeichert und die API antwortet ohne Konflikt

#### Scenario: Planer für veröffentlichtes Handbuch
- **WHEN** ein Benutzer in einem veröffentlichten Handbuch eine Karte zieht oder an einer Karte etwas ändert
- **THEN** lehnt die REST-API die Änderung als Konflikt ab
- **AND** die Karte kehrt an ihren vorherigen Platz zurück und die Meldung wird angezeigt

#### Scenario: Art und Studienrichtung an der Karte ändern
- **WHEN** ein Benutzer an einer Karte die `art` auf WAHLPFLICHT und die `studienrichtung` auf "Systemintegration" setzt
- **THEN** werden beide Werte sofort an der Zuordnung gespeichert

#### Scenario: Semesteranzahl einstellen
- **WHEN** ein Benutzer im Studienplaner `anzahlSemester` des Handbuchs ändert
- **THEN** wird der Wert gespeichert und das Raster entsprechend angezeigt
- **AND** ein Maximum an Modulen je Semester ist weder einstellbar noch wird es angezeigt
