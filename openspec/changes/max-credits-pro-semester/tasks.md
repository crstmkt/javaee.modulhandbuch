# Tasks

## 1. Berechnung der anrechenbaren Credits

- [x] 1.1 Unit-Test `SemesterlastTest` schreiben: 3×PFLICHT 5 + 3×WAHLPFLICHT 5 = 20; PFLICHT 10 + WAHLPFLICHT 5 und 8 = 18; nur WAHLPFLICHT 5 und 8 = 8; leer = 0; `jeSemester` gruppiert Zuordnungen mehrerer Semester korrekt; Test zuerst rot sehen (`./mvnw test -Dtest=SemesterlastTest`)
- [x] 1.2 `Semesterlast` (`anrechenbar`, `jeSemester`) mit `Last(credits, art)` im Paket `zuordnung` umsetzen; fertig, wenn `SemesterlastTest` grün ist

## 2. Feld `maxCreditsProSemester` statt `maxModuleProSemester` (Modell, API, Datenbank)

- [x] 2.1 Tests in `ModulhandbuchApiTest` umstellen: `maxCreditsProSemesterOhneAngabeIst30`; Validierung `maxCreditsProSemester` 0 → 400 mit `felder.maxCreditsProSemester`; Antwort enthält kein `maxModuleProSemester`; `maxModuleProSemesterUnterDieBelegungSenken` ersetzen durch „Credit-Maximum unter die Belegung senken ist erlaubt“ (Semester mit 30 anrechenbaren CP, Senken auf 25 → 200, Wert 25 gespeichert); `aendern(...)`-Helfer auf CP; Test zuerst rot sehen
- [x] 2.2 Migration `V8__modulhandbuch_max_credits.sql` anlegen (neue Spalte mit Default 30 und Check, alte Spalte und `ck_modulhandbuch_max_module` löschen); fertig, wenn `./mvnw test -Dtest=ModulhandbuchApiTest` die Migration auf H2 ohne Fehler anwendet
- [x] 2.3 Feld umbenennen und Standard auf 30 setzen in `Modulhandbuch` (Konstante, Kopiermethode), `ModulhandbuchDto`, `ModulhandbuchEingabe` (`@Min(1)`, Meldung, Javadoc), `ModulhandbuchMapper`, Sortierfeldliste in `ModulhandbuchService`; `pruefeBelegung` auf `anzahlSemester` reduzieren und `belegungJeSemesterAbsteigend` löschen; Demodaten (`Datensatz`, `Demodaten`, JSON) umstellen; fertig, wenn `ModulhandbuchApiTest` grün ist und der 409-Test für `anzahlSemester` unverändert besteht
- [x] 2.4 `docs/openapi.yaml`: `ModulhandbuchEingabe.maxCreditsProSemester` (minimum 1, default 30) statt `maxModuleProSemester`; 409-Beschreibung von `PUT /modulhandbuecher/{id}` auf `anzahlSemester` kürzen; fertig, wenn `grep -n maxModuleProSemester docs/openapi.yaml` nichts findet

## 3. Platzierungsregel entfernen (FA-10)

- [x] 3.1 `ModulzuordnungApiTest.maximumGiltAuchFuerDieApi` umbauen zu „Überfüllen auch über die API“: Handbuch mit `maxCreditsProSemester` 10, drei PFLICHT-Module à 5 CP in Semester 3 anlegen, eines aus Semester 2 nach 3 verschieben und eine WAHLPFLICHT-Zuordnung auf PFLICHT setzen – alle ohne 409; `handbuch(...)`-Helfer mit `maxCreditsProSemester`; Test zuerst rot sehen
- [x] 3.2 `MaxModuleProSemesterRegel`, `@Nested MaxModuleProSemester` in `PlatzierungsregelnTest` und `countByHandbuchIdAndStudiensemesterAndIdNot` löschen; `StudienplanerServiceTest` ohne `setMaxModuleProSemester`; fertig, wenn `./mvnw test -Dtest='ModulzuordnungApiTest,PlatzierungsregelnTest,StudienplanerServiceTest'` grün ist

## 4. Veröffentlichen prüft das Credit-Maximum; Studienverlaufsplan

- [x] 4.1 Tests in `KopierenVeroeffentlichenApiTest`: Handbuch mit `maxCreditsProSemester` 30 und Semester 3 mit 35 anrechenbaren CP → 409, Meldung „Semester 3 hat 35 von höchstens 30 anrechenbaren CP.“, Status bleibt ENTWURF; zwei überfüllte Semester → beide in der Meldung; 25 CP Pflicht + 3×WP 5 CP → 200 VEROEFFENTLICHT; Kopie übernimmt `maxCreditsProSemester`; Test zuerst rot sehen
- [x] 4.2 `ModulhandbuchService.veroeffentliche` nach design.md Entscheidung 2 erweitern; 409-Beschreibung von `POST /modulhandbuecher/{id}/veroeffentlichung` in `docs/openapi.yaml` ergänzen; fertig, wenn 4.1 grün ist
- [x] 4.3 Test für den Studienverlaufsplan (`StudienplanerServiceTest` oder API-Test): Semester mit 3×PFLICHT 5 und 3×WAHLPFLICHT 5 liefert `creditsSumme` 30 und `creditsAnrechenbar` 20; danach `StudienverlaufsplanDto.Semester` um `creditsAnrechenbar` erweitern, im Service über `Semesterlast` befüllen, Schema in `docs/openapi.yaml` (inkl. `required`) nachziehen; fertig, wenn der Test grün ist und `./mvnw verify` grün läuft

## 5. Frontend

- [x] 5.1 Tests anpassen: `useStudienplaner.test.ts` erwartet `update` mit `maxCreditsProSemester`; der 409-Test zum Senken des Maximums entfällt (nur noch `anzahlSemester`); `Studienplaner.test.tsx` erwartet je Semester „{anrechenbar}/{max} CP“, Warnfarbe bei Überfüllung und das Feld „Max. CP je Semester“; `testdaten.ts` mit `maxCreditsProSemester` und `creditsAnrechenbar`; Tests zuerst rot sehen (`npm test`)
- [x] 5.2 `useStudienplaner.ts` (Typen, `aendereRaster`), `Studienplaner.tsx` (`SemesterZeile`, `RasterEinstellungen`, `key`) und Admin-Formular `ressourcen/modulhandbuecher.tsx` („Max. CP je Semester“, `minValue(1)`) umstellen; fertig, wenn `npm test`, `npm run lint` und `npx tsc --noEmit` grün sind und `grep -rn maxModuleProSemester frontend/src` nichts findet
- [x] 5.3 Prüfen, dass die Veröffentlichen-Aktion (`handbuchAktionen.tsx`) die 409-Meldung des Backends unverändert anzeigt; falls nicht abgedeckt, Test ergänzen; fertig, wenn ein Test mit abgelehntem `veroeffentlicheHandbuch` die Meldung sichtbar macht und `npm test` grün ist

## 6. Dokumentation

- [x] 6.1 `docs/domain.md` und `docs/ausarbeitung.md`: Attribut im Klassendiagramm, Regeltabellen (Credit-Maximum wird beim Veröffentlichen geprüft, Anrechnung nur des größten Wahlpflichtmoduls, Überfüllen im Entwurf erlaubt, Maximum frei senkbar), Entscheidung Nr. 7 (Standard 30 CP) und L3 anpassen; fertig, wenn `grep -rn maxModuleProSemester docs` nichts findet

## 7. Integration

- [ ] 7.1 Im laufenden System (PostgreSQL per `docker-compose`, Backend, Frontend) prüfen: `V8` läuft auf bestehender Datenbank; Demohandbuch zeigt „x/30 CP“; ein Semester lässt sich über 30 CP füllen und wird als Warnung hervorgehoben; ein drittes WP-Modul erhöht die Anzeige nicht; Veröffentlichen mit überfülltem Semester zeigt die Meldung, nach Entlasten gelingt es
- [x] 7.2 `openspec validate max-credits-pro-semester --strict` ausführen; erwartet sind nur die Hinweise zur Archiv-Reihenfolge

## Workflow follow-up

- `add-modulhandbuch-verwaltung` zuerst archivieren, danach diesen Change, damit die MODIFIED-Deltas auf `studienplaner`, `modulzuordnungen`, `modulhandbuecher` und `nicht-funktional` in `openspec/specs/` treffen.
