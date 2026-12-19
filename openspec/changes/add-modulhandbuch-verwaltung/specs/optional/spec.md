# Spec Delta

## Purpose

Anforderungen, die nur bei Restzeit umgesetzt werden: Modulversionen, PDF-Export und ein zweites
Frontend im LCARS-Design. Sie sind in dieser Change nicht eingeplant; der Kern muss sie ohne Umbau
ermöglichen.

## ADDED Requirements

### Requirement: FA-05 Modulversionen und Unveränderlichkeit
Ein Modul SHALL mehrere Modulversionen mit den inhaltlichen Feldern aus FA-03 haben. Veröffentlichte
Handbücher und die darin verwendeten Modulversionen MUST unveränderlich sein; eine Änderung erzeugt
eine neue Modulversion. Eine Modulzuordnung verweist dann auf eine Modulversion statt auf das Modul.
Bis zur Umsetzung verweist sie auf das Modul. Handbuch- und Planerlogik MUST dafür nicht umgebaut
werden müssen.

#### Scenario: Änderung erzeugt neue Modulversion
- **WHEN** ein Modul geändert wird, dessen Modulversion in einem veröffentlichten Handbuch verwendet wird
- **THEN** entsteht eine neue Modulversion mit den geänderten Feldern
- **AND** das veröffentlichte Handbuch verweist weiter auf die unveränderte bisherige Modulversion

#### Scenario: Verhalten vor der Umsetzung
- **WHEN** FA-05 nicht umgesetzt ist und ein Modul geändert wird
- **THEN** wirkt die Änderung in allen Handbüchern, die das Modul verwenden

#### Scenario: Erweiterung ohne Umbau
- **WHEN** FA-05 umgesetzt wird
- **THEN** bleiben die Platzierungsregeln und die Abläufe für Kopieren, Veröffentlichen und Studienplaner fachlich unverändert, nur das Ziel der Zuordnung wechselt vom Modul zur Modulversion
- **AND** der Export bleibt beim bisherigen Ablauf, nur die Inhalte stammen aus der Modulversion

### Requirement: FA-11 PDF-Export
Der Export aus FA-06 SHALL zusätzlich als PDF zur Verfügung stehen, mit gleichem Inhalt und gleicher
Reihenfolge wie der Word-Export: Titelseite, Studienverlaufsplan, Modulblätter nach Semester. Das
Format MUST beim Export über `format=docx|pdf` gewählt werden, Standard `docx`. Ein weiteres Format
MUST ohne Änderung des Export-Ablaufs ergänzt werden können.

#### Scenario: Zusätzliches Format ohne Änderung des Ablaufs
- **WHEN** der PDF-Export ergänzt wird
- **THEN** entsteht nur eine weitere Ausgabe je Format, der Ablauf Titelseite, Verlaufsplan, Modulblätter bleibt derselbe wie beim Word-Export

#### Scenario: PDF exportieren
- **WHEN** `GET /api/modulhandbuecher/{id}/export?format=pdf` aufgerufen wird
- **THEN** liefert das System eine PDF-Datei als Download

#### Scenario: Standardformat
- **WHEN** der Export ohne `format` aufgerufen wird
- **THEN** liefert das System eine .docx-Datei

#### Scenario: Gleicher Inhalt wie Word
- **WHEN** dasselbe Handbuch als .docx und als PDF exportiert wird
- **THEN** enthalten beide Dateien Titelseite, Studienverlaufsplan und Modulblätter in derselben Reihenfolge

### Requirement: NFA-05 Zweites Frontend im LCARS-Design
Ein zweites, unabhängiges Frontend im LCARS-Design SHALL mit einer eigenen React-Komponentenbibliothek
ohne react-admin entstehen und dieselbe REST-API nutzen. Das Backend MUST NOT Annahmen über ein
bestimmtes Frontend enthalten. Der Umfang richtet sich nach FA-07 und FA-10 und darf kleiner sein,
zum Beispiel nur Studienplaner und Export.

#### Scenario: Gleiche API für beide Frontends
- **WHEN** das LCARS-Frontend ein Modul einem Semester zuordnet
- **THEN** nutzt es denselben Endpunkt wie das react-admin-Frontend, ohne dass das Backend dafür geändert wurde

#### Scenario: Backend ohne Frontend-Annahmen
- **WHEN** ein anderer Client als react-admin die API aufruft
- **THEN** erhält er dieselben Antworten, und react-admin-spezifische Konventionen wie `X-Total-Count` und `ids` stören ihn nicht
