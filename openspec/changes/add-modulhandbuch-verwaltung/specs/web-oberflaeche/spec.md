# Spec Delta

## Purpose

Bedienung der fachlichen Funktionen über eine Web-Oberfläche im Browser.

## ADDED Requirements

### Requirement: FA-07 Oberfläche
Das System SHALL die Funktionen aus FA-01 bis FA-04, FA-06, FA-09 und FA-10 über eine Web-UI
bedienbar machen. FA-05 gehört nur dazu, wenn es umgesetzt wird.

#### Scenario: Stammdaten pflegen
- **WHEN** ein Benutzer in der Web-UI Studiengänge, Modulhandbücher, Module, Dozenten oder Literatur aufruft
- **THEN** kann er sie auflisten, anlegen, bearbeiten und löschen, soweit die jeweilige Anforderung das erlaubt

#### Scenario: Handbuch filtern
- **WHEN** ein Benutzer die Liste der Modulhandbücher nach einem Studiengang filtert
- **THEN** zeigt die Liste nur die Handbücher dieses Studiengangs

#### Scenario: Modulformular
- **WHEN** ein Benutzer ein Modul bearbeitet
- **THEN** kann er Lehrveranstaltungen im selben Formular hinzufügen, ändern und entfernen
- **AND** Modulbeauftragten, Lehrende und Literatur aus vorhandenen Einträgen mit Suche auswählen

#### Scenario: Kopieren, Veröffentlichen und Export
- **WHEN** ein Benutzer ein Modulhandbuch ansieht
- **THEN** kann er es kopieren, veröffentlichen und als .docx herunterladen

#### Scenario: Fehlermeldung anzeigen
- **WHEN** eine Aktion in der Web-UI von der REST-API abgelehnt wird
- **THEN** zeigt die Web-UI die Fehlermeldung der API an
