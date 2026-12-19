# Tasks

## 1. Platzierungsregel entfernen (Backend, FA-10)

- [ ] 1.1 Test in `ModulzuordnungApiTest` von `maximumGiltAuchFuerDieApi` umbauen zu „beliebig viele Module je Semester“: Handbuch anlegen, sieben Zuordnungen in Semester 3 anlegen und eine weitere aus Semester 2 nach Semester 3 verschieben, alle ohne 409; Test zuerst rot sehen (`./mvnw test -Dtest=ModulzuordnungApiTest`)
- [ ] 1.2 `MaxModuleProSemesterRegel` löschen, `@Nested class MaxModuleProSemester` aus `PlatzierungsregelnTest` entfernen, `countByHandbuchIdAndStudiensemesterAndIdNot` aus `ModulzuordnungRepository` entfernen, falls ungenutzt; fertig, wenn `./mvnw test -Dtest='ModulzuordnungApiTest,PlatzierungsregelnTest'` grün ist und die übrigen Regeltests (Modul nur einmal, Semesterbereich) unverändert bestehen

## 2. Feld `maxModuleProSemester` aus Modell, API und Datenbank entfernen

- [ ] 2.1 Tests in `ModulhandbuchApiTest` anpassen: `maxModuleProSemesterOhneAngabeIst6` und `maxModuleProSemesterUnterDieBelegungSenken` löschen; neuer Test: Antwort von `GET /api/modulhandbuecher/{id}` enthält kein Feld `maxModuleProSemester` (`jsonPath(...).doesNotExist()`), und ein `POST`/`PUT` mit `"maxModuleProSemester":0` wird mit 201/200 angenommen (Feld ignoriert); `pflichtangabenUndGrenzen` ohne die Erwartung `felder.maxModuleProSemester`; `aendern(...)`-Helfer ohne Maximum. Test zuerst rot sehen
- [ ] 2.2 Migration `backend/src/main/resources/db/migration/V8__modulhandbuch_ohne_max_module.sql` anlegen (Check-Constraint `ck_modulhandbuch_max_module` und Spalte `max_module_pro_semester` löschen); fertig, wenn der Spring-Kontext mit H2 startet und `./mvnw test -Dtest=ModulhandbuchApiTest` die Migration ohne Fehler anwendet
- [ ] 2.3 Feld entfernen aus `Modulhandbuch` (inkl. `STANDARD_MAX_MODULE_PRO_SEMESTER`, Kopie in der Kopiermethode), `ModulhandbuchDto`, `ModulhandbuchEingabe` (inkl. `@Min` und Javadoc), `ModulhandbuchMapper`, Sortierfeldliste in `ModulhandbuchService`; `pruefeBelegung` auf `anzahlSemester` reduzieren und `belegungJeSemesterAbsteigend` aus `ModulzuordnungRepository` löschen; fertig, wenn `ModulhandbuchApiTest` grün ist und das 409 beim Verkleinern von `anzahlSemester` weiter getestet wird
- [ ] 2.4 Übrige Backend-Tests vom Feld befreien: `ModulzuordnungApiTest.handbuch(...)` ohne `max`-Parameter, `StudienplanerServiceTest` ohne `setMaxModuleProSemester`, `KopierenVeroeffentlichenApiTest` ohne Feld in Anlage und Erwartung; fertig, wenn `grep -rn maxModuleProSemester backend/src` nichts findet und `./mvnw verify` grün ist
- [ ] 2.5 Demodaten anpassen: Komponente aus `Datensatz`, Argument in `Demodaten`, Eigenschaft aus `demo/angewandte-informatik-fpo2026.json`; fertig, wenn der Demodaten-Import im Test bzw. beim Start mit Profil ohne Fehler läuft (`./mvnw verify`)
- [ ] 2.6 `docs/openapi.yaml` nachziehen: Eigenschaft aus `ModulhandbuchEingabe` entfernen, 409-Beschreibung von `PUT /modulhandbuecher/{id}` auf `anzahlSemester` kürzen; fertig, wenn `grep -n maxModuleProSemester docs/openapi.yaml` nichts findet und ein eventueller OpenAPI-Abgleichtest grün ist

## 3. Frontend

- [ ] 3.1 Tests anpassen: in `useStudienplaner.test.ts` erwartet `aendereRaster(4)` ein `update` ohne `maxModuleProSemester`; der 409-Test nutzt die Meldung zum Verkleinern von `anzahlSemester`; in `Studienplaner.test.tsx` die Erwartungen auf `2/2 Module` und das Eingabefeld „Max. Module je Semester“ entfernen und prüfen, dass es kein solches Feld gibt; Tests zuerst rot sehen (`npm test`)
- [ ] 3.2 `useStudienplaner.ts`: Typ ohne `maxModuleProSemester`, `aendereRaster(anzahlSemester)`; `Studienplaner.tsx`: `RasterEinstellungen` nur mit „Semester“, `SemesterZeile` ohne `max` und ohne `n/max`-Chip, `key` nur aus `anzahlSemester`; `testdaten.ts` ohne Feld; fertig, wenn `npm test`, `npm run lint` und `npx tsc --noEmit` grün sind
- [ ] 3.3 Admin-Formular `ressourcen/modulhandbuecher.tsx` ohne `NumberInput` „Höchstens Module je Semester“; fertig, wenn `grep -rn maxModuleProSemester frontend/src` nichts findet und `npm test` grün ist

## 4. Dokumentation

- [ ] 4.1 `docs/domain.md` und `docs/ausarbeitung.md` anpassen: Attribut aus dem Klassendiagramm, Regelzeilen „höchstens `maxModuleProSemester`“ und „nicht unter die Belegung senkbar“ auf `anzahlSemester` kürzen bzw. entfernen, Entscheidung Nr. 7 streichen oder als aufgehoben kennzeichnen; fertig, wenn `grep -rn maxModuleProSemester docs` nichts mehr findet

## 5. Integration

- [ ] 5.1 Im laufenden System (Backend mit PostgreSQL per `docker-compose`, Frontend) prüfen: Migration `V8` läuft auf bestehender Datenbank durch; im Studienplaner lassen sich sieben oder mehr Module in ein Semester ziehen, es erscheint keine Meldung und kein Maximum-Feld; Verkleinern der Semesteranzahl unter ein belegtes Semester zeigt weiterhin die 409-Meldung
- [ ] 5.2 `openspec validate remove-max-module-pro-semester` ausführen und fehlerfrei sehen

## Workflow follow-up

- `add-modulhandbuch-verwaltung` zuerst archivieren, danach diesen Change, damit die MODIFIED-Deltas auf `studienplaner`, `modulhandbuecher` und `nicht-funktional` in `openspec/specs/` treffen.
