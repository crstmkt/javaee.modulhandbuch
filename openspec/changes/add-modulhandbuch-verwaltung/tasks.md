# Tasks

Reihenfolge und Schritte folgen `docs/tasks.md` (Kern, Schritte 1 bis 10). Je Schritt erst Tests
aus den Specs, dann Code. Ändert sich beim Bauen etwas, wird zuerst die Spec angepasst. Optionale
Anforderungen (Capability `optional`: FA-05, FA-11, NFA-05) sind nicht eingeplant. Die Entscheidungen
zu Widersprüchen und Lücken stehen in `design.md`.

## 1. Projektgerüst

- [x] 1.1 Repository-Struktur `backend/`, `frontend/`, `openspec/`, `docs/` prüfen und klären, ob `backend/.git` entfernt wird; fertig, wenn `git status` in der Wurzel alle vier Ordner zeigt
- [x] 1.2 Spring Boot mit JPA, Flyway, Bean Validation und H2 im Standardprofil (`MODE=PostgreSQL`) einrichten; fertig, wenn `./mvnw test` in `backend/` grün ist und Flyway beim Start eine leere Baseline-Migration ausführt
- [x] 1.3 springdoc hinzufügen, Swagger UI abschalten, Scalar als statische Seite unter `/api-docs` auf `/v3/api-docs` zeigen lassen, Seite per Profil abschaltbar (NFA-04); fertig, wenn ein Test `/v3/api-docs` mit 200 und `/swagger-ui.html` mit 404 bestätigt und `/api-docs` im Browser lädt
- [x] 1.4 Vite mit React, TypeScript und react-admin einrichten, Proxy für `/api` (NFA-01); fertig, wenn `npm run build` und `npm run lint` in `frontend/` durchlaufen
- [x] 1.5 Einheitliche Fehlerbehandlung mit Schema `Fehler` (`status`, `meldung`, `felder`) für 400, 404, 409 und 501 (FA-08); fertig, wenn ein WebMVC-Test je Statuscode das Schema prüft
- [x] 1.6 Eigenen react-admin-Data-Provider für das API schreiben (`page`, `size`, `sort`, Filter, `q`, `ids`, `X-Total-Count`, DELETE liefert Objekt); fertig, wenn Unit-Tests die erzeugten URLs und die Auswertung von `X-Total-Count` prüfen
- [x] 1.7 Ende-zu-Ende-Prüfung Schritt 1: Backend und Frontend starten, die leere react-admin-Oberfläche erreicht das API über den Proxy

## 2. Studiengänge (FA-01)

- [x] 2.1 Tests aus Spec `studiengaenge` und `rest-api` schreiben: Validierung, Löschschutz, Paginierung, Sortierung, `X-Total-Count`, `ids`
- [x] 2.2 Flyway-Migration für `Studiengang` (portables SQL); fertig, wenn die Migration auf H2 läuft
- [x] 2.3 Entity, Repository, Service, DTO, Mapper und Controller nach `docs/openapi.yaml` (`/studiengaenge`, `/studiengaenge/{id}`); fertig, wenn die Tests aus 2.1 bis auf den Löschschutz grün sind
- [x] 2.4 Löschen nur ohne Modulhandbücher (409); Test wird mit Schritt 5 vollständig, bis dahin per Repository-Abfrage vorbereitet
- [x] 2.5 react-admin: Liste, Anlegen, Bearbeiten für Studiengänge; fertig, wenn Studiengänge in der UI und in der Scalar-Doku bedienbar sind

## 3. Dozenten und Literatur (FA-09)

- [x] 3.1 Tests aus Spec `dozenten-literatur` schreiben: CRUD, Suche `q`, Löschschutz (Löschschutz-Test zunächst deaktiviert bis Schritt 4)
- [x] 3.2 Migration, Entity, Repository, Service, DTO, Controller für `Dozent` nach dem Muster aus Schritt 2; fertig, wenn die Dozent-Tests grün sind
- [x] 3.3 Dasselbe für `Literatur` mit `autoren`, `titel`, `jahr`, `auflage`, `verlag` (`jahr` optional, `Integer`); fertig, wenn die Literatur-Tests grün sind
- [x] 3.4 Suche (`q`) für Auswahlfelder in beiden Ressourcen; fertig, wenn ein Test die Filterung nach Suchbegriff bestätigt
- [x] 3.5 react-admin: Liste, Anlegen, Bearbeiten für Dozenten und Literatur; fertig, wenn beide in der UI bedienbar sind

## 4. Module (FA-03)

- [x] 4.1 Tests aus Spec `module` schreiben: Pflichtfelder, eindeutiger Titel, optionale eindeutige Kennnummer, Selbststudium, Lehrveranstaltungen werden mit dem Modul ersetzt, Verweise auf Dozenten und Literatur
- [x] 4.2 Migration für `Modul`, `Lehrveranstaltung` und die Verknüpfungen zu Dozent (Modulbeauftragter, Lehrende) und Literatur, mit Unique auf `titel` und `kennnummer`, lange Texte als `TEXT` (`kontaktzeit` in Stunden am Modul, nicht an `Lehrveranstaltung`; höchstens ein Modulbeauftragter, mehrere Lehrende)
- [x] 4.3 Entity mit Lehrveranstaltungen, Modulbeauftragtem, Lehrenden und Literatur; Repository, Service, `ModulMapper`, Controller; fertig, wenn die Tests aus 4.1 grün sind
- [x] 4.4 Berechnetes `selbststudium` im Modul-DTO, kein `notengewicht` im Modul-DTO; fertig, wenn der Test 125 − 18 = 107 grün ist und die Antwort kein `notengewicht` enthält
- [x] 4.5 Löschschutz bei Zuordnung vorbereiten (Prüfung folgt in Schritt 6); Löschschutz für Dozenten und Literatur aus Schritt 3 aktivieren; fertig, wenn die Löschschutz-Tests aus 3.1 grün sind
- [x] 4.6 react-admin: Modulformular mit `ArrayInput` für Lehrveranstaltungen und Auswahlfeldern mit Suche für Dozenten und Literatur; fertig, wenn ein Modul mit Lehrveranstaltungen über die UI angelegt und geändert werden kann

## 5. Modulhandbücher (FA-02, ohne Kopieren)

- [x] 5.1 Tests aus Spec `modulhandbuecher` schreiben: Eindeutigkeit der Version je Studiengang, Status ENTWURF bei Neuanlage, `maxModuleProSemester` ohne Angabe 6, Filter nach Studiengang und Status, 409 beim Senken von `anzahlSemester` oder `maxModuleProSemester` unter die Belegung
- [x] 5.2 Migration und Entity mit `version`, `pruefungsordnung`, `gueltigAb`, `status`, `anzahlSemester`, `maxModuleProSemester`, Unique (Studiengang, Version), `maxModuleProSemester` beim Anlegen optional mit Standard 6
- [x] 5.3 Repository, Service, DTO, Controller (`/modulhandbuecher`, `/modulhandbuecher/{id}`, Löschen mit allen Zuordnungen); fertig, wenn die Tests aus 5.1 ohne die Belegungs-Tests grün sind
- [x] 5.4 Löschschutz für Studiengänge mit Handbüchern aus Schritt 2 aktivieren; fertig, wenn der Löschschutz-Test aus 2.1 grün ist
- [x] 5.5 react-admin: Liste mit Filter nach Studiengang, Anlegen, Bearbeiten; fertig, wenn Handbücher in der UI gepflegt werden können

## 6. Zuordnungen und Platzierungsregeln (FA-04, Backend von FA-10)

- [x] 6.1 Tests je Regel einzeln schreiben: Modul nur einmal, Semester im Bereich 1 bis `anzahlSemester`, höchstens `maxModuleProSemester` Module je Semester; danach Tests für das Zusammenspiel im Service
- [x] 6.2 Migration und Entity `Modulzuordnung` mit `studiensemester`, `art`, `studienrichtung`, `position`, Unique (Handbuch, Modul)
- [x] 6.3 Schnittstelle `Platzierungsregel` und die drei Regeln als Spring-Beans; fertig, wenn die Einzeltests aus 6.1 grün sind
- [x] 6.4 `StudienplanerService` als Facade (`platziere`, `entferne`) mit injizierter `List<Platzierungsregel>`, verletzte Regel wird 409 mit Meldung; Zuordnungen in veröffentlichten Handbüchern werden mit 409 abgelehnt (Test mit direkt gesetztem Status, der Endpunkt folgt in Schritt 8); fertig, wenn die Zusammenspiel-Tests grün sind
- [x] 6.5 Endpunkte `/modulzuordnungen` (Liste mit `handbuchId`, Anlegen, Laden, Ändern, Entfernen) im `ModulzuordnungController` und `GET /module?nichtInHandbuch=`; fertig, wenn WebMVC-Tests alle Pfade und Statuscodes prüfen
- [x] 6.6 Endpunkt `GET /modulhandbuecher/{id}/studienverlaufsplan`, nach Semester gruppiert, mit `creditsSumme` und `notengewicht`; fertig, wenn Tests Credit-Summen und `notengewicht` = `credits` / `gesamtCredits` bestätigen
- [x] 6.7 409 beim Senken von `anzahlSemester` oder `maxModuleProSemester` unter die Belegung (aus 5.1) aktivieren; Löschschutz für Module mit Zuordnung aus Schritt 4 aktivieren; fertig, wenn die zugehörigen Tests grün sind
- [x] 6.8 Ende-zu-Ende-Prüfung Schritt 6: ein Handbuch lässt sich allein über das API (Scalar) vollständig planen

## 7. Studienplaner-Oberfläche (FA-10)

- [x] 7.1 Eigene react-admin-Route mit Dreispalten-Layout (Menüleiste, Raster, Liste); fertig, wenn die Route aus der Handbuchansicht erreichbar ist
- [x] 7.2 Raster mit einer Zeile je Semester (`anzahlSemester`) und Karten nach `position` sortiert; fertig, wenn ein Handbuch aus Schritt 6 korrekt angezeigt wird
- [x] 7.3 Rechte Liste der freien Module über `nichtInHandbuch` mit Suche; fertig, wenn zugeordnete Module fehlen und die Suche filtert
- [x] 7.4 Drag-and-drop mit dnd-kit: ablegen, zwischen Semestern verschieben, innerhalb eines Semesters umsortieren, zurück in die Liste; jede Aktion sofort per API gespeichert; fertig, wenn ein Komponententest die API-Aufrufe je Aktion prüft
- [x] 7.5 Bei 409 Meldung anzeigen und Karte zurückspringen lassen; fertig, wenn ein Test mit gemocktem 409 den alten Zustand und die Meldung zeigt
- [x] 7.6 Art (PFLICHT, WAHLPFLICHT) und Studienrichtung an der Karte bearbeiten; fertig, wenn die Änderung per `PUT /modulzuordnungen/{id}` gespeichert wird
- [x] 7.7 `anzahlSemester` und `maxModuleProSemester` im Planer einstellbar; fertig, wenn das Raster nach Änderung neu gezeichnet wird und 409 beim Senken unter die Belegung angezeigt wird

## 8. Kopieren und Veröffentlichen (FA-02)

- [x] 8.1 Tests schreiben: Kopie hat neue Zuordnungen und referenziert dieselben Module, Änderungen an der Kopie lassen das Original unverändert, Version der Kopie eindeutig (409), Kopie hat Status ENTWURF, auch ein veröffentlichtes Handbuch lässt sich kopieren; Veröffentlichen mit 409, wenn schon veröffentlicht oder ohne Zuordnung; veröffentlichtes Handbuch: Kopfdaten ändern, löschen und Zuordnungen ändern ergeben 409
- [x] 8.2 `POST /modulhandbuecher/{id}/kopie` mit `ModulhandbuchService.kopiere` (Prototype, tiefe Kopie der Zuordnungen); fertig, wenn die Tests aus 8.1 grün sind
- [x] 8.3 `POST /modulhandbuecher/{id}/veroeffentlichung`: Status wechselt auf VEROEFFENTLICHT, nicht rückgängig; 409, wenn schon veröffentlicht oder ohne Zuordnung; fertig, wenn die Veröffentlichungs-Tests aus 8.1 grün sind
- [x] 8.4 Sperre veröffentlichter Handbücher in `ModulhandbuchService` (Ändern, Löschen) und `StudienplanerService` (Zuordnungen) über die Endpunkte prüfen; fertig, wenn die Sperr-Tests aus 8.1 grün sind und der Planer bei einem veröffentlichten Handbuch die 409-Meldung zeigt
- [x] 8.5 react-admin: Buttons „Kopieren“ (mit Eingabe der neuen Version) und „Veröffentlichen“ an der Handbuchansicht; fertig, wenn beide Aktionen in der UI funktionieren und Fehler angezeigt werden

## 9. Word-Export (FA-06)

- [x] 9.1 Tests schreiben: Dokument enthält Titelseite (Studiengang, Version, Prüfungsordnung, gültig ab), alle zugeordneten Module mit ihren Feldern, Modulblätter nach Semester sortiert, Studienverlaufsplan mit Credits und Summe je Semester; Prüfung durch Nachlesen mit Apache POI
- [x] 9.2 Abstrakte Klasse `HandbuchExporter` mit festem Ablauf (Template Method: Titelseite, Verlaufsplan, Modulblätter nach Semester, Abschluss), Teil des Kerns; `PdfHandbuchExporter` bleibt optional
- [x] 9.3 `WordHandbuchExporter` mit `HandbuchDokumentBuilder` (Apache POI); fertig, wenn die Tests aus 9.1 grün sind
- [x] 9.4 `ExportService` und `GET /modulhandbuecher/{id}/export` liefert .docx als Download, 404 bei unbekanntem Handbuch, 501 bei `format=pdf`, auch für veröffentlichte Handbücher erlaubt; fertig, wenn WebMVC-Tests Content-Type, Download-Header, 404 und 501 prüfen
- [x] 9.5 Download-Button in der Oberfläche; fertig, wenn die Datei über die UI heruntergeladen und in Word geöffnet werden kann

## 10. Abgabe vorbereiten

- [x] 10.1 Profil `postgres` (`application-postgres.yaml`) und `docker-compose.yml`; fertig, wenn alle Migrationen auf H2 und auf PostgreSQL aus `docker-compose` fehlerfrei laufen
- [x] 10.2 React-Build in Spring Boot einbinden, Fallback auf `index.html` für Router-Pfade außerhalb `/api`; fertig, wenn `java -jar` UI, API und `/api-docs` ausliefert und ein Deep-Link funktioniert
- [x] 10.3 Test, der Pfade und Methoden aus `/v3/api-docs` mit `docs/openapi.yaml` abgleicht; fertig, wenn der Test grün ist
- [x] 10.4 Demodaten: ein Studiengang mit Handbuch, Modulen und Verlaufsplan nach dem Vorbild des Beispiel-Handbuchs; fertig, wenn Planer und Export damit sinnvoll gefüllt sind
- [x] 10.5 Ausarbeitung: Anforderungen, Fachkonzeptmodell als UML-Klassendiagramm, Architektur, Screenshots, Entscheidungen; fertig, wenn ein Dritter die Anwendung mit `java -jar` startet und den Ablauf aus der Ausarbeitung nachvollziehen kann

## Workflow follow-up

- Optionale Anforderungen (FA-11, FA-05, Testcontainers, NFA-05) bei Restzeit als eigene Changes planen.
- Change nach Review archivieren.
