# Spec Delta

## MODIFIED Requirements

### Requirement: FA-02 Modulhandbücher verwalten
Das System SHALL je Studiengang beliebig viele, auch parallel gültige Modulhandbücher verwalten. Die
`version` MUST je Studiengang eindeutig sein. Der `status` ist ENTWURF oder VEROEFFENTLICHT. Ein
Handbuch SHALL kopiert werden können, ohne das Original zu ändern. Veröffentlicht werden MUST NOT
Handbücher mit einem Semester über `maxCreditsProSemester` anrechenbaren Credits. Ein veröffentlichtes Handbuch MUST
NOT geändert oder gelöscht werden; Kopieren und Exportieren bleiben erlaubt.

#### Scenario: Mehrere Handbücher je Studiengang
- **WHEN** für denselben Studiengang die Handbücher "FPO 2023" und "FPO 2026" angelegt werden
- **THEN** sind beide Handbücher gespeichert und dem Studiengang zugeordnet

#### Scenario: Neues Handbuch ist Entwurf
- **WHEN** ein Modulhandbuch angelegt wird
- **THEN** hat es den `status` ENTWURF

#### Scenario: Versionsbezeichnung doppelt im selben Studiengang
- **WHEN** ein Handbuch mit einer `version` angelegt oder geändert wird, die im selben Studiengang bereits existiert
- **THEN** wird die Eingabe als Konflikt abgelehnt

#### Scenario: Gleiche Versionsbezeichnung in anderem Studiengang
- **WHEN** ein Handbuch mit einer `version` angelegt wird, die nur in einem anderen Studiengang existiert
- **THEN** wird das Handbuch angelegt

#### Scenario: Handbücher nach Studiengang filtern
- **WHEN** die Liste der Modulhandbücher mit einem Studiengang als Filter abgerufen wird
- **THEN** enthält sie nur die Handbücher dieses Studiengangs

#### Scenario: Anzahl der Semester verkleinern bei belegten Semestern
- **WHEN** `anzahlSemester` eines Handbuchs auf einen Wert verkleinert wird, obwohl ein höheres Semester Modulzuordnungen enthält
- **THEN** wird die Änderung als Konflikt abgelehnt
- **AND** `anzahlSemester` bleibt unverändert

#### Scenario: Handbuch kopieren
- **WHEN** ein Handbuch mit drei Modulzuordnungen unter einer neuen `version` kopiert wird
- **THEN** entsteht ein neues Handbuch mit `status` ENTWURF und drei neuen Modulzuordnungen mit gleichem Semester, gleicher Art und gleicher Studienrichtung
- **AND** die Zuordnungen der Kopie verweisen auf dieselben Module wie das Original, es werden keine Module kopiert

#### Scenario: Kopie ändern lässt das Original unverändert
- **WHEN** in der Kopie eine Zuordnung verschoben, entfernt oder hinzugefügt wird
- **THEN** sind die Zuordnungen des Originals unverändert

#### Scenario: Kopie mit vorhandener Versionsbezeichnung
- **WHEN** ein Handbuch unter einer `version` kopiert wird, die im Studiengang bereits existiert
- **THEN** wird das Kopieren als Konflikt abgelehnt und kein Handbuch angelegt

#### Scenario: Handbuch veröffentlichen
- **WHEN** ein Handbuch im `status` ENTWURF mit mindestens einer Zuordnung veröffentlicht wird
- **THEN** hat es den `status` VEROEFFENTLICHT
- **AND** es gibt keine Aktion, die den Status auf ENTWURF zurücksetzt

#### Scenario: Handbuch mit überfülltem Semester veröffentlichen
- **WHEN** ein Handbuch mit `maxCreditsProSemester` 30 veröffentlicht wird, dessen Semester 3 35 anrechenbare Credits hat
- **THEN** wird die Aktion als Konflikt abgelehnt und der `status` bleibt ENTWURF
- **AND** die Meldung nennt jedes überfüllte Semester mit seinen anrechenbaren Credits, zum Beispiel „Semester 3 hat 35 von höchstens 30 anrechenbaren CP.“

#### Scenario: Mehrere Wahlpflichtmodule verhindern das Veröffentlichen nicht
- **WHEN** ein Handbuch mit `maxCreditsProSemester` 30 veröffentlicht wird, dessen Semester 1 PFLICHT-Module mit 25 Credits und drei WAHLPFLICHT-Module mit je 5 Credits enthält
- **THEN** wird das Handbuch veröffentlicht, weil Semester 1 30 anrechenbare Credits hat

#### Scenario: Bereits veröffentlichtes Handbuch veröffentlichen
- **WHEN** ein Handbuch im `status` VEROEFFENTLICHT erneut veröffentlicht wird
- **THEN** wird die Aktion als Konflikt abgelehnt

#### Scenario: Handbuch ohne Zuordnung veröffentlichen
- **WHEN** ein Handbuch ohne Modulzuordnungen veröffentlicht wird
- **THEN** wird die Aktion als Konflikt abgelehnt und der `status` bleibt ENTWURF

#### Scenario: Kopfdaten eines veröffentlichten Handbuchs ändern
- **WHEN** `version`, `pruefungsordnung`, `gueltigAb`, `anzahlSemester` oder `maxCreditsProSemester` eines veröffentlichten Handbuchs geändert werden
- **THEN** wird die Änderung als Konflikt abgelehnt und das Handbuch bleibt unverändert

#### Scenario: Zuordnungen eines veröffentlichten Handbuchs ändern
- **WHEN** in einem veröffentlichten Handbuch eine Zuordnung angelegt, geändert oder entfernt werden soll
- **THEN** wird die Änderung als Konflikt abgelehnt

#### Scenario: Veröffentlichtes Handbuch kopieren
- **WHEN** ein veröffentlichtes Handbuch unter einer neuen `version` kopiert wird
- **THEN** entsteht eine Kopie mit `status` ENTWURF, die geändert werden kann

#### Scenario: Entwurf löschen
- **WHEN** ein Handbuch im `status` ENTWURF gelöscht wird
- **THEN** sind das Handbuch und alle seine Modulzuordnungen entfernt
- **AND** die zugeordneten Module bleiben erhalten

#### Scenario: Veröffentlichtes Handbuch löschen
- **WHEN** ein Handbuch im `status` VEROEFFENTLICHT gelöscht wird
- **THEN** wird das Löschen als Konflikt abgelehnt und Handbuch und Zuordnungen bleiben erhalten
