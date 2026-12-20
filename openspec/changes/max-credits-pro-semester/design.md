# Design

## Context

Heute (Motivation: siehe proposal.md):

- `MaxModuleProSemesterRegel` (`@Order(3)`) ist eine von drei `Platzierungsregel`-Beans, die
  `StudienplanerService.platziere` und `verschiebe` aufrufen; jede Ablage wird sofort gespeichert.
- `ModulhandbuchService.pruefeBelegung` lehnt beim Ändern der Kopfdaten das Senken von
  `anzahlSemester` und `maxModuleProSemester` unter die Belegung ab.
- `ModulhandbuchService.veroeffentliche` lehnt bereits mit 409 ab, wenn das Handbuch veröffentlicht
  ist oder keine Zuordnung hat; die Veröffentlichen-Aktion im Frontend (`handbuchAktionen.tsx`)
  zeigt Fehlermeldungen an.
- Datenbank: `max_module_pro_semester INTEGER NOT NULL DEFAULT 6` mit `ck_modulhandbuch_max_module`
  aus `V6`; PostgreSQL im Betrieb, H2 (PostgreSQL-Modus) in Tests; Migrationen bis `V7`.
- `Modul.credits` ist ein gespeicherter Wert; `Art` hat genau `PFLICHT` und `WAHLPFLICHT`.
- `StudienverlaufsplanDto.Semester` liefert `creditsSumme` (alle Module); Planer und Word-Export
  zeigen diese Summe.

## Goals / Non-Goals

**Goals:**
- Eine einzige Berechnung der anrechenbaren Credits, die Veröffentlichen und Studienverlaufsplan
  gemeinsam nutzen.
- Entwürfe frei planbar: kein Credit-Konflikt beim Ziehen oder beim Ändern der Kopfdaten.

**Non-Goals:**
- Kein expliziter Speichern- oder Prüfen-Button im Planer; der Planer speichert weiter sofort.
- Keine Unterscheidung nach `studienrichtung`: alle WAHLPFLICHT-Module eines Semesters bilden eine
  Gruppe, aus der genau eines angerechnet wird.
- Word-Export und `creditsSumme` bleiben unverändert.

## Decisions

1. **Berechnung als reine Funktion `Semesterlast.anrechenbar(Collection<Last>)`** im Paket
   `zuordnung`, wobei `Last(int credits, Art art)`: Summe der PFLICHT-Credits + Maximum der
   WAHLPFLICHT-Credits (0, falls keines). Dazu `Semesterlast.jeSemester(List<Modulzuordnung>)` →
   `SortedMap<Integer, Integer>` (Semester → anrechenbare Credits). Reine Funktion → einzeln mit
   den Beispielen aus der Spec testbar. Alternative „Berechnung per JPQL-Aggregat“ verworfen:
   Pflicht-Summe plus WP-Maximum je Semester wird als Abfrage unübersichtlich und ließe sich nicht
   ohne Datenbank testen.

2. **Prüfung beim Veröffentlichen statt beim Platzieren.** `veroeffentliche` lädt die Zuordnungen
   (`findByHandbuchIdOrderByStudiensemesterAscPositionAscIdAsc`), berechnet `jeSemester` und
   sammelt alle Semester mit `anrechenbar > maxCreditsProSemester`. Gibt es welche, wirft es eine
   `KonfliktException` mit einer Meldung je Semester, verbunden mit Leerzeichen:
   „Semester 3 hat 35 von höchstens 30 anrechenbaren CP.“ Die Prüfung läuft nach den bestehenden
   Prüfungen (bereits veröffentlicht, keine Zuordnung). Alternativen „Batch-Speichern im Planer“
   und „zusätzlicher Prüfen-Button“ wurden mit dem Nutzer verworfen.
   Nebeneffekt: Auch nachträglich erhöhte `credits` eines Moduls werden beim Veröffentlichen erfasst.

3. **`MaxModuleProSemesterRegel` ersatzlos löschen.** `Platzierung` und die übrigen Regeln
   (`ModulNurEinmalRegel`, `SemesterImBereichRegel`) bleiben unverändert;
   `countByHandbuchIdAndStudiensemesterAndIdNot` entfällt.

4. **Kopfdaten: `pruefeBelegung(handbuchId, anzahlSemester)`** prüft nur noch die Semesteranzahl;
   `maxCreditsProSemester` darf beliebig (≥ 1) gesetzt werden. `belegungJeSemesterAbsteigend`
   entfällt.

5. **Migration `V8__modulhandbuch_max_credits.sql`**: Spalte `max_credits_pro_semester INTEGER NOT
   NULL DEFAULT 30` mit `CHECK (max_credits_pro_semester >= 1)` anlegen, danach
   `ck_modulhandbuch_max_module` und `max_module_pro_semester` löschen. Kein Umrechnen alter Werte
   (Modulanzahl lässt sich nicht sinnvoll in CP übersetzen). `V6` bleibt unverändert (Flyway-Prüfsumme).

6. **API:** `ModulhandbuchEingabe`/`ModulhandbuchDto` mit `maxCreditsProSemester`
   (`@Min(1)`, optional, Standard 30); `StudienverlaufsplanDto.Semester` um `creditsAnrechenbar`
   erweitert, berechnet über `Semesterlast`; `docs/openapi.yaml` entsprechend, inklusive der neuen
   409-Ursache bei `POST /modulhandbuecher/{id}/veroeffentlichung`. Ein noch gesendetes
   `maxModuleProSemester` wird von Jackson ignoriert (Spring-Boot-Standard
   `FAIL_ON_UNKNOWN_PROPERTIES=false`).

7. **Frontend:** `SemesterZeile` bekommt `creditsAnrechenbar` und `max`; der Chip zeigt
   „{anrechenbar}/{max} CP“ mit `color="warning"` bei `anrechenbar > max`; der `n/max Module`-Chip
   entfällt. `RasterEinstellungen` und Admin-Formular: Feld „Max. CP je Semester“;
   `aendereRaster(anzahlSemester, maxCreditsProSemester)`. Die Veröffentlichen-Aktion zeigt die
   409-Meldung über den bestehenden Fehlerweg.

8. **Kopieren** übernimmt `maxCreditsProSemester` wie bisher das Modulmaximum.

## Risks / Trade-offs

- [Überfüllung fällt erst beim Veröffentlichen als Fehler auf] → Warnfarbe je Semester im Planer
  macht sie vorher sichtbar.
- [Bestehende Handbücher liegen nach der Migration über 30 anrechenbaren CP] → planbar wie bisher,
  nur nicht veröffentlichbar, bis Maximum erhöht oder Semester entlastet ist.
- [WP-Module verschiedener Studienrichtungen im selben Semester werden als eine Gruppe gezählt] →
  bewusst vereinfacht (Non-Goal); bei Bedarf später je Studienrichtung gruppieren.
- [Archiv-Reihenfolge] → erst `add-modulhandbuch-verwaltung` archivieren, dann diesen Change.

## Migration Plan

1. Deploy mit `V8`; alle Handbücher erhalten `maxCreditsProSemester` 30.
2. Rollback: Gegenmigration (`max_module_pro_semester` mit Default 6 und Constraint wieder anlegen,
   neue Spalte löschen), `V8` aus `flyway_schema_history` entfernen, alten Code-Stand deployen.
