# Spec Delta

## MODIFIED Requirements

### Requirement: FA-10 Studienplaner (Drag-and-drop)
Das System SHALL je Modulhandbuch eine dreispaltige Ansicht bieten: links Menüleiste, Mitte ein
Raster mit einer Zeile je Semester, rechts die durchsuchbare Liste der noch nicht zugeordneten
Module. Module SHALL per Drag-and-drop zugeordnet, verschoben und entfernt werden. Das Ablegen SHALL auch
über `maxCreditsProSemester` (Standard 30) hinaus möglich sein; der Planer MUST je Semester die
anrechenbaren Credits (Pflicht-Credits plus größtes Wahlpflichtmodul) zeigen und Überfüllung
markieren. Jede Änderung MUST sofort über die REST-API gespeichert werden.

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

#### Scenario: Nur ein Wahlpflichtmodul je Semester wird angerechnet
- **WHEN** ein Semester drei PFLICHT-Module und drei WAHLPFLICHT-Module mit je 5 Credits enthält
- **THEN** betragen seine anrechenbaren Credits 20

#### Scenario: Größtes Wahlpflichtmodul wird angerechnet
- **WHEN** ein Semester ein PFLICHT-Modul mit 10 Credits und WAHLPFLICHT-Module mit 5 und 8 Credits enthält
- **THEN** betragen seine anrechenbaren Credits 18

#### Scenario: Standardwert für das Credit-Maximum
- **WHEN** ein Handbuch ohne Angabe von `maxCreditsProSemester` angelegt wird
- **THEN** ist `maxCreditsProSemester` 30

#### Scenario: Semester überfüllen
- **WHEN** bei `maxCreditsProSemester` 30 ein Benutzer ein PFLICHT-Modul mit 5 Credits in ein Semester mit 30 anrechenbaren Credits zieht
- **THEN** wird die Zuordnung sofort gespeichert
- **AND** die Semesterzeile zeigt „35/30 CP“ und ist als überfüllt hervorgehoben

#### Scenario: Überfüllen auch über die API
- **WHEN** über die REST-API eine Zuordnung angelegt, verschoben oder ihre `art` geändert wird und die anrechenbaren Credits des Zielsemesters dadurch über `maxCreditsProSemester` steigen
- **THEN** wird die Änderung gespeichert und die API antwortet ohne Konflikt

#### Scenario: Credit-Maximum unter die Belegung senken
- **WHEN** `maxCreditsProSemester` auf 25 gesenkt wird, obwohl ein Semester 30 anrechenbare Credits hat
- **THEN** wird der neue Wert gespeichert und das Semester wird als überfüllt angezeigt

#### Scenario: Anrechenbare Credits im Planer
- **WHEN** ein Benutzer den Studienplaner öffnet
- **THEN** zeigt jede Semesterzeile die anrechenbaren Credits und `maxCreditsProSemester`, zum Beispiel „20/30 CP“
- **AND** eine Semesterzeile mit mehr anrechenbaren Credits als `maxCreditsProSemester` ist als überfüllt hervorgehoben

#### Scenario: Planer für veröffentlichtes Handbuch
- **WHEN** ein Benutzer in einem veröffentlichten Handbuch eine Karte zieht oder an einer Karte etwas ändert
- **THEN** lehnt die REST-API die Änderung als Konflikt ab
- **AND** die Karte kehrt an ihren vorherigen Platz zurück und die Meldung wird angezeigt

#### Scenario: Art und Studienrichtung an der Karte ändern
- **WHEN** ein Benutzer an einer Karte die `art` auf WAHLPFLICHT und die `studienrichtung` auf "Systemintegration" setzt
- **THEN** werden beide Werte sofort an der Zuordnung gespeichert

#### Scenario: Semesteranzahl und Credit-Maximum einstellen
- **WHEN** ein Benutzer im Studienplaner `anzahlSemester` oder `maxCreditsProSemester` des Handbuchs ändert
- **THEN** wird der Wert gespeichert und das Raster entsprechend angezeigt
