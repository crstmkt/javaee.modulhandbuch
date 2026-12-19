# Spec Delta

## Purpose

Pflege der Module mit den Feldern der Modulhandbuch-Vorlage, ihren Lehrveranstaltungen sowie
Verweisen auf wiederverwendete Dozenten und Literatur.

## ADDED Requirements

### Requirement: FA-03 Module verwalten
Das System SHALL Module mit den Feldern der Vorlage anlegen, anzeigen und ändern. Der `titel` MUST
angegeben und über alle Module eindeutig sein. Die `kennnummer` ist optional und MUST bei Angabe
eindeutig sein. Ein Modul, das einem Handbuch zugeordnet ist, MUST NOT gelöscht werden. Dozenten und
Literatur SHALL nur referenziert, nicht je Modul neu erfasst werden.

#### Scenario: Modul mit allen Feldern anlegen
- **WHEN** ein Modul mit `kennnummer`, `titel`, `credits`, `workload`, `kontaktzeit`, `dauerSemester`, `haeufigkeit`, `lernergebnisse`, `inhalte`, `lehrUndLernformen`, `formaleVoraussetzungen`, `inhaltlicheVoraussetzungen`, `pruefungsform`, `pruefungsvorleistung`, `vergabeVoraussetzungen`, `verwendung`, `sonstiges` angelegt wird
- **THEN** liefert das Laden des Moduls alle diese Werte unverändert zurück

#### Scenario: Lehrveranstaltungen mit dem Modul speichern
- **WHEN** ein Modul mit zwei Lehrveranstaltungen (je `art`, `sws`, `gruppengroesse`) gespeichert wird
- **THEN** gehören beide Lehrveranstaltungen zum Modul
- **AND** die Kontaktzeit wird nicht je Lehrveranstaltung, sondern einmal als `kontaktzeit` in Stunden am Modul gespeichert
- **AND** beim Ändern des Moduls werden die Lehrveranstaltungen zusammen mit dem Modul ersetzt

#### Scenario: Titel fehlt
- **WHEN** ein Modul ohne `titel` angelegt wird
- **THEN** wird die Eingabe abgelehnt und nichts gespeichert

#### Scenario: Titel doppelt
- **WHEN** ein Modul mit einem `titel` angelegt oder geändert wird, den bereits ein anderes Modul hat
- **THEN** wird die Eingabe als Konflikt abgelehnt

#### Scenario: Ohne Kennnummer
- **WHEN** zwei Module ohne `kennnummer` angelegt werden
- **THEN** werden beide Module gespeichert

#### Scenario: Kennnummer doppelt
- **WHEN** ein Modul mit einer `kennnummer` angelegt oder geändert wird, die bereits ein anderes Modul hat
- **THEN** wird die Eingabe als Konflikt abgelehnt

#### Scenario: Selbststudium wird berechnet
- **WHEN** ein Modul mit `workload` 125 und `kontaktzeit` 18 geladen wird
- **THEN** enthält die Antwort `selbststudium` 107
- **AND** `selbststudium` wird nicht gespeichert und kann nicht eingegeben werden
- **AND** die Antwort enthält kein `notengewicht`, das nur im Studienverlaufsplan berechnet wird

#### Scenario: Dozenten und Literatur referenzieren
- **WHEN** ein Modul mit einem Modulbeauftragten, zwei Lehrenden und einem Literatureintrag gespeichert wird
- **THEN** verweist das Modul auf die vorhandenen Dozenten- und Literatureinträge, ohne sie zu kopieren
- **AND** eine Änderung eines Dozenten ist in allen Modulen sichtbar, die ihn verwenden

#### Scenario: Höchstens ein Modulbeauftragter
- **WHEN** ein Modul gespeichert wird
- **THEN** hat es keinen oder genau einen Modulbeauftragten und beliebig viele Lehrende

#### Scenario: Nicht zugeordnetes Modul löschen
- **WHEN** ein Modul gelöscht wird, das keinem Handbuch zugeordnet ist
- **THEN** ist das Modul samt seinen Lehrveranstaltungen entfernt

#### Scenario: Zugeordnetes Modul löschen
- **WHEN** ein Modul gelöscht wird, das mindestens einem Handbuch zugeordnet ist
- **THEN** wird das Löschen als Konflikt abgelehnt und das Modul bleibt erhalten

#### Scenario: Änderung wirkt in allen Handbüchern
- **WHEN** ein Modul geändert wird, das zwei Handbüchern zugeordnet ist
- **THEN** zeigen beide Handbücher den geänderten Stand des Moduls
