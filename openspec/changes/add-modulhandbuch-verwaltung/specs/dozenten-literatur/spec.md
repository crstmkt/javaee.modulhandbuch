# Spec Delta

## Purpose

Pflege von Dozenten und Literatureinträgen, die einmal erfasst und in mehreren Modulen
wiederverwendet werden.

## ADDED Requirements

### Requirement: FA-09 Dozenten und Literatur verwalten
Das System SHALL Dozenten (`titel`, `vorname`, `nachname`) und Literatur (`autoren`, `titel`,
`jahr`, `auflage`, `verlag`) anlegen, anzeigen, ändern und löschen. Ein Dozent oder
Literatureintrag, den ein Modul verwendet, MUST NOT gelöscht werden.

#### Scenario: Dozent anlegen
- **WHEN** ein Dozent mit `titel` "Prof. Dr.", `vorname` und `nachname` angelegt wird
- **THEN** ist der Dozent gespeichert und hat eine `id`

#### Scenario: Literatur anlegen
- **WHEN** ein Literatureintrag mit `autoren` "Papula, L.", `titel`, `jahr` 2024, `auflage` und `verlag` angelegt wird
- **THEN** ist der Eintrag gespeichert und liefert alle fünf Angaben zurück

#### Scenario: Dozent ändern
- **WHEN** der `nachname` eines Dozenten geändert wird
- **THEN** liefert das Laden des Dozenten den neuen `nachname`

#### Scenario: Unbenutzten Eintrag löschen
- **WHEN** ein Dozent oder Literatureintrag gelöscht wird, den kein Modul verwendet
- **THEN** ist der Eintrag entfernt

#### Scenario: Dozent als Modulbeauftragter oder Lehrender in Verwendung
- **WHEN** ein Dozent gelöscht wird, der in einem Modul Modulbeauftragter oder Lehrender ist
- **THEN** wird das Löschen als Konflikt abgelehnt und der Dozent bleibt erhalten

#### Scenario: Literatur in Verwendung
- **WHEN** ein Literatureintrag gelöscht wird, den ein Modul empfiehlt
- **THEN** wird das Löschen als Konflikt abgelehnt und der Eintrag bleibt erhalten

#### Scenario: Suche für Auswahlfelder
- **WHEN** Dozenten oder Literatur mit einem Suchbegriff abgefragt werden
- **THEN** enthält das Ergebnis nur Einträge, die zum Suchbegriff passen
