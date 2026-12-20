# Aufgabenliste

Reihenfolge nach Abhängigkeit. Jeder Schritt ist ein senkrechter Schnitt (Datenbank, Backend, API,
Oberfläche) und endet mit laufenden Tests. Vorgehen je Schritt: erst Tests aus den Anforderungen,
dann Code. Ändert sich beim Bauen etwas, wird zuerst die Spec angepasst.

Bezüge: FA = funktionale, NFA = nicht-funktionale Anforderung (`requirements.md`),
Modell siehe `domain.md`, Entscheidungen siehe `design.md`, API siehe `openapi.yaml`.

## Kern (für die Abgabe nötig)

### 1. Projektgerüst
- [ ] Repository mit `backend/`, `frontend/`, `openspec/`, `docs/`
- [ ] Spring Boot mit JPA, Flyway, Bean Validation, H2 (Standardprofil)
- [ ] springdoc und Scalar unter `/api-docs`, Swagger UI abgeschaltet (NFA-04)
- [ ] Vite mit React, TypeScript und react-admin, Proxy für `/api` (NFA-01)
- [ ] Einheitliche Fehlerbehandlung: `Fehler`-Schema, Statuscodes 400, 404, 409 (FA-08)
- [ ] Eigener react-admin-Data-Provider für das API (Paginierung, Sortierung, `X-Total-Count`, `ids`)

Fertig, wenn: Backend und Frontend starten, eine leere react-admin-Oberfläche erreicht das API.

### 2. Studiengänge (FA-01)
- [ ] Migration, Entity, Repository, Service, Controller, DTO
- [ ] Löschen nur ohne Modulhandbücher (409)
- [ ] react-admin: Liste, Anlegen, Bearbeiten
- [ ] Tests: Validierung, Löschschutz, Paginierung und Sortierung

Fertig, wenn: Studiengänge sind über die Oberfläche und die Scalar-Doku bedienbar. Dieser Schritt
legt das Muster für alle weiteren fest.

### 3. Dozenten und Literatur (FA-09)
- [ ] Beide Objekte nach dem Muster aus Schritt 2
- [ ] Löschschutz, sobald ein Modul sie verwendet (Prüfung folgt in Schritt 4)
- [ ] Suche (`q`) für Auswahlfelder

### 4. Module (FA-03)
- [ ] Entity mit Lehrveranstaltungen, Modulbeauftragtem, Lehrenden und Literatur
- [ ] Eindeutiger Titel, optionale eindeutige Kennnummer
- [ ] Berechnetes Selbststudium im DTO
- [ ] Löschschutz bei Zuordnung (Prüfung folgt in Schritt 6)
- [ ] react-admin: Formular mit eingebauter Liste für Lehrveranstaltungen (`ArrayInput`) und
      Auswahlfeldern für Dozenten und Literatur
- [ ] Tests: Eindeutigkeit, Pflichtfelder, Selbststudium

### 5. Modulhandbücher (FA-02, ohne Kopieren)
- [ ] Entity, Eindeutigkeit der Version je Studiengang, Status
- [ ] Verkleinern von `anzahlSemester` bei belegten Semestern: 409
- [ ] react-admin: Liste mit Filter nach Studiengang, Anlegen, Bearbeiten

### 6. Zuordnungen und Platzierungsregeln (FA-04, Backend von FA-10)
- [ ] Entity `Modulzuordnung`, Unique auf (Handbuch, Modul)
- [ ] Schnittstelle `Platzierungsregel` und zwei Regeln: Modul nur einmal, Semester im Bereich
      (das Credit-Maximum je Semester ist keine Platzierungsregel, siehe Schritt 8)
- [ ] `StudienplanerService` als Facade, Regeln als Beans injiziert
- [ ] Endpunkte: Zuordnungen, `GET /module?nichtInHandbuch=`, Studienverlaufsplan
- [ ] Löschschutz für Module mit Zuordnung aus Schritt 4 aktivieren
- [ ] Tests: jede Regel einzeln, danach das Zusammenspiel; Verlaufsplan mit Credit-Summen und
      Notengewicht

Fertig, wenn: Der Planer funktioniert vollständig über das API, auch ohne Oberfläche.

### 7. Studienplaner-Oberfläche (FA-10)
- [ ] Eigene react-admin-Route mit Dreispalten-Layout
- [ ] Raster mit einer Zeile je Semester, Karten im Raster
- [ ] Rechte Liste der freien Module mit Suche
- [ ] Drag-and-drop mit dnd-kit: ablegen, verschieben, zurück in die Liste
- [ ] Anzeige der Fehlermeldung bei 409, Karte springt zurück
- [ ] Art (Pflicht, Wahlpflicht) und Studienrichtung an der Karte bearbeiten
- [ ] Anzahl der Semester und Credit-Maximum je Semester einstellbar; je Semester anrechenbare
      Credits gegen das Maximum anzeigen, überfüllte Semester hervorheben

### 8. Kopieren und Veröffentlichen (FA-02)
- [ ] `POST .../kopie`: neues Handbuch, neue Zuordnungen, Module nur referenziert
- [ ] `POST .../veroeffentlichung`: Status wechselt, nicht rückgängig; 409, wenn ein Semester mehr
      anrechenbare Credits (Pflicht plus größtes Wahlpflichtmodul) als das Maximum hat
- [ ] react-admin: Buttons an der Handbuchansicht
- [ ] Tests: Kopie ändert das Original nicht, Version in Kopie eindeutig

### 9. Word-Export (FA-06)
- [ ] Abstrakte Klasse `HandbuchExporter` mit festem Ablauf (Template Method)
- [ ] `WordHandbuchExporter` mit `HandbuchDokumentBuilder` (Apache POI): Titelseite,
      Studienverlaufsplan, Modulblätter nach Semester
- [ ] Download-Button in der Oberfläche
- [ ] Tests: Dokument enthält alle Module und den Verlaufsplan, geöffnet mit POI nachgelesen

### 10. Abgabe vorbereiten
- [ ] Profil `postgres` und `docker-compose.yml`, Migrationen auf beiden Datenbanken geprüft
- [ ] React-Build in Spring Boot eingebunden, ein JAR startet alles, Fallback auf `index.html`
- [ ] Test, der `/v3/api-docs` mit `openapi.yaml` abgleicht
- [ ] Demodaten: ein Studiengang mit Handbuch, Modulen und Verlaufsplan nach dem Vorbild des
      Beispiel-Handbuchs
- [ ] Ausarbeitung: Anforderungen, Fachkonzeptmodell als UML-Klassendiagramm, Architektur,
      Screenshots, Entscheidungen

Fertig, wenn: Ein Dritter startet die Anwendung mit `java -jar` und kann den Ablauf aus der
Ausarbeitung nachvollziehen.

## Optional, nur bei Restzeit (in dieser Reihenfolge)

### A. PDF-Export (FA-11)
- [ ] `PdfHandbuchExporter` als weitere Unterklasse, Parameter `format=pdf`

### B. Modulversionen (FA-05)
- [ ] `Modulversion` einführen, Zuordnung verweist darauf
- [ ] Veröffentlichte Stände sperren, Änderung erzeugt neue Version

### C. Test gegen PostgreSQL
- [ ] Testcontainers für ausgewählte Integrationstests

### D. LCARS-Frontend (NFA-05)
- [ ] `frontend-lcars/` mit eigener Komponentenbibliothek, Studienplaner und Export zuerst

## Hinweise zur Planung

- Die Schritte 1 und 2 sind die größten, weil sie das Muster festlegen. Danach geht es schneller.
- Mindestumfang für eine abgabefähige Lösung: Schritte 1 bis 6, 9 und 10. Schritt 7 ist die
  Oberfläche, die du ausdrücklich haben willst, Schritt 8 ist klein.
- Verzichtet wird zuerst auf: D, dann C, B und A.
