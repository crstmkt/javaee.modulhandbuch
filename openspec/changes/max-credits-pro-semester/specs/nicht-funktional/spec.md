# Spec Delta

## MODIFIED Requirements

### Requirement: NFA-03 Automatisierte Tests der Geschäftsregeln
Jede Geschäftsregel aus FA-01 bis FA-04, FA-06, FA-09 und FA-10 MUST durch automatisierte Tests
abgedeckt sein, die im Build ausgeführt werden.

#### Scenario: Regeln sind getestet
- **WHEN** die Tests des Backends ausgeführt werden
- **THEN** prüfen sie mindestens Löschschutz, Eindeutigkeit von Titel, Kennnummer und Version, Semesterbereich, höchstens eine Zuordnung je Modul und Handbuch, Credit-Maximum je Semester beim Veröffentlichen mit Anrechnung nur des größten Wahlpflichtmoduls, Senken von `anzahlSemester`, Sperre veröffentlichter Handbücher, Kopie ohne Änderung des Originals, berechnete Werte und den Inhalt des Word-Exports

#### Scenario: Verletzte Regel lässt den Build scheitern
- **WHEN** eine Geschäftsregel im Code entfernt wird
- **THEN** schlägt mindestens ein automatisierter Test fehl
