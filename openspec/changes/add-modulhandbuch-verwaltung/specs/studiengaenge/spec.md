# Spec Delta

## Purpose

Pflege der Studiengänge (Name, Abschluss, Gesamt-Credits), denen Modulhandbücher zugeordnet sind.

## ADDED Requirements

### Requirement: FA-01 Studiengänge verwalten
Das System SHALL Studiengänge mit `name`, `abschluss` und `gesamtCredits` anlegen, anzeigen, ändern
und löschen können. Ein Studiengang, dem mindestens ein Modulhandbuch zugeordnet ist, MUST NOT
gelöscht werden.

#### Scenario: Studiengang anlegen
- **WHEN** ein Studiengang mit `name` "Angewandte Informatik", `abschluss` "Bachelor of Science" und `gesamtCredits` 180 angelegt wird
- **THEN** ist der Studiengang gespeichert und hat eine `id`
- **AND** er erscheint in der Liste der Studiengänge

#### Scenario: Studiengang ändern
- **WHEN** der `name` eines vorhandenen Studiengangs geändert wird
- **THEN** liefert das Laden des Studiengangs den neuen `name`

#### Scenario: Pflichtangaben fehlen
- **WHEN** ein Studiengang ohne `name`, ohne `abschluss` oder ohne `gesamtCredits` angelegt wird
- **THEN** wird die Eingabe abgelehnt und nichts gespeichert

#### Scenario: Studiengang ohne Modulhandbücher löschen
- **WHEN** ein Studiengang gelöscht wird, dem kein Modulhandbuch zugeordnet ist
- **THEN** ist der Studiengang entfernt

#### Scenario: Studiengang mit Modulhandbüchern löschen
- **WHEN** ein Studiengang gelöscht wird, dem mindestens ein Modulhandbuch zugeordnet ist
- **THEN** wird das Löschen als Konflikt abgelehnt
- **AND** der Studiengang und seine Modulhandbücher bleiben unverändert
