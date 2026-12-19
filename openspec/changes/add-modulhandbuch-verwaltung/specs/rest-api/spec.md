# Spec Delta

## Purpose

REST-API für alle fachlichen Funktionen nach dem Vertrag in `docs/openapi.yaml`, mit einheitlichen
Konventionen für Listen und Fehler und einer interaktiven Dokumentation im Browser.

## ADDED Requirements

### Requirement: FA-08 REST-API
Das System SHALL FA-01 bis FA-04, FA-06, FA-09 und FA-10 über eine REST-API unter `/api` anbieten,
FA-05 nur, wenn es umgesetzt wird. Jedes Objekt MUST ein Feld `id` haben. Listen MUST Paginierung,
Sortierung, Filter und die Gesamtzahl unterstützen. Kopieren, Veröffentlichen und Exportieren SHALL
eigene Endpunkte sein. Fehler MUST passende Statuscodes und eine Meldung liefern. Die API MUST mit
OpenAPI dokumentiert sein.

#### Scenario: Liste mit Paginierung und Gesamtzahl
- **WHEN** `GET /api/module?page=1&size=10&sort=titel,asc` bei 25 vorhandenen Modulen aufgerufen wird
- **THEN** enthält die Antwort die Module 11 bis 20 nach `titel` aufsteigend sortiert
- **AND** der Header `X-Total-Count` hat den Wert 25

#### Scenario: Liste filtern
- **WHEN** `GET /api/modulhandbuecher?studiengangId=1` aufgerufen wird
- **THEN** enthält die Antwort nur Handbücher des Studiengangs 1
- **AND** `X-Total-Count` zählt nur diese Treffer

#### Scenario: Freitextsuche
- **WHEN** `GET /api/dozenten?q=Müller` aufgerufen wird
- **THEN** enthält die Antwort nur passende Dozenten

#### Scenario: Mehrere Objekte per IDs laden
- **WHEN** `GET /api/dozenten?ids=1,2,3` aufgerufen wird
- **THEN** enthält die Antwort genau die Dozenten mit den IDs 1, 2 und 3 in einem Aufruf

#### Scenario: Eigene Endpunkte für Aktionen
- **WHEN** ein Handbuch kopiert, veröffentlicht oder exportiert wird
- **THEN** geschieht das über `POST /api/modulhandbuecher/{id}/kopie`, `POST /api/modulhandbuecher/{id}/veroeffentlichung` und `GET /api/modulhandbuecher/{id}/export`

#### Scenario: Ungültige Eingabe
- **WHEN** eine Eingabe gegen eine Feldregel verstößt, zum Beispiel ein Modul ohne `titel`
- **THEN** antwortet die API mit Status 400 und einem Fehlerobjekt mit `status`, `meldung` und den Meldungen je Feld in `felder`

#### Scenario: Nicht gefunden
- **WHEN** ein Objekt mit einer nicht vorhandenen `id` geladen, geändert oder gelöscht wird
- **THEN** antwortet die API mit Status 404 und einem Fehlerobjekt mit `status` und `meldung`

#### Scenario: Konflikt mit einer Geschäftsregel
- **WHEN** eine Anfrage gegen Eindeutigkeit, Löschschutz oder eine Platzierungsregel verstößt
- **THEN** antwortet die API mit Status 409 und einem Fehlerobjekt, dessen `meldung` den Grund nennt

#### Scenario: Nicht umgesetzte Funktion
- **WHEN** eine im Vertrag beschriebene, aber noch nicht umgesetzte Funktion aufgerufen wird, zum Beispiel `format=pdf` ohne FA-11
- **THEN** antwortet die API mit Status 501 und einem Fehlerobjekt mit `status` und `meldung`

#### Scenario: Gelöschtes Objekt zurückgeben
- **WHEN** ein Objekt erfolgreich gelöscht wird
- **THEN** antwortet die API mit Status 200 und dem gelöschten Objekt

#### Scenario: Vertrag und Code stimmen überein
- **WHEN** die zur Laufzeit erzeugte Beschreibung unter `/v3/api-docs` mit `docs/openapi.yaml` verglichen wird
- **THEN** stimmen Pfade und Methoden überein

### Requirement: NFA-04 Interaktive API-Dokumentation
Das System SHALL die REST-API im Browser mit einer interaktiven Dokumentation erreichbar machen, in
der sich Aufrufe ausprobieren lassen.

#### Scenario: Dokumentation aufrufen
- **WHEN** ein Benutzer `/api-docs` im Browser öffnet
- **THEN** sieht er eine interaktive Dokumentation aller Endpunkte auf Grundlage von `/v3/api-docs`

#### Scenario: Aufruf ausprobieren
- **WHEN** ein Benutzer in der Dokumentation `GET /api/studiengaenge` ausführt
- **THEN** wird der Aufruf gegen die laufende Anwendung gesendet und die Antwort angezeigt
