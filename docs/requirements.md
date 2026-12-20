# Modulhandbuch-Verwaltung: Anforderungen (Entwurf)

## 1. Ziel
Webbasierte Anwendung zur Pflege von Modulhandbüchern mehrerer Studiengänge,
inklusive Word-Export mit Modulliste und Studienverlaufsplan.

## 2. Begriffe
| Begriff | Bedeutung |
|---|---|
| Studiengang | z. B. "Informatik B.Sc." |
| Modulhandbuch | eine Version für genau einen Studiengang |
| Modul | Identität eines Moduls (Titel, optional Kennnummer) |
| Modulversion | ein inhaltlicher Stand eines Moduls (nur bei FA-05, optional) |
| Modulzuordnung | Modul in einem Modulhandbuch mit Semester und Art (Pflicht oder Wahlpflicht) |

## 3. Funktionale Anforderungen

### FA-01 Studiengänge verwalten
- Anlegen, anzeigen, ändern, löschen.
- Ein Studiengang mit Modulhandbüchern kann nicht gelöscht werden.

### FA-02 Modulhandbücher verwalten
- Ein Studiengang hat beliebig viele Modulhandbücher, auch parallel gültige.
- Die Versionsbezeichnung ist je Studiengang eindeutig.
- Status: ENTWURF oder VERÖFFENTLICHT.
- Ein neues Handbuch kann als Kopie eines vorhandenen angelegt werden.
  Änderungen an der Kopie lassen das Original unverändert. Die Kopie hat den Status ENTWURF.
- Veröffentlichen setzt den Status auf VERÖFFENTLICHT und ist nicht rückgängig zu machen.
  Es wird abgelehnt, wenn das Handbuch schon veröffentlicht ist, keine Zuordnung hat oder ein
  Semester mehr anrechenbare Credits hat als das Credit-Maximum je Semester (FA-10); die Meldung
  nennt jedes überfüllte Semester.
- Ein veröffentlichtes Handbuch lässt sich nicht mehr ändern, weder Kopfdaten noch
  Zuordnungen, und nicht löschen. Kopieren und Exportieren bleiben erlaubt.
- Die Anzahl der Semester lässt sich nicht unter das höchste belegte Semester senken. Das
  Credit-Maximum je Semester (FA-10) darf jederzeit geändert werden, auch unter die Belegung.

### FA-03 Module verwalten
- Felder nach Vorlage: Kennnummer, Titel, Credits, Workload, Kontaktzeit, Dauer,
  Häufigkeit, Lehrveranstaltungen (Art, SWS, Gruppengröße), Lernergebnisse, Inhalte,
  Lehr- und Lernformen, Teilnahmevoraussetzungen (formal, inhaltlich),
  Prüfungsform, Prüfungsvorleistung, Voraussetzungen für Kreditpunkte,
  Verwendung, Modulbeauftragter und Lehrende, Literatur, Sonstiges.
- Workload und Kontaktzeit werden in Stunden am Modul erfasst, nicht je
  Lehrveranstaltung.
- Ein Modul hat höchstens einen Modulbeauftragten und beliebig viele Lehrende.
- Die Kennnummer ist optional. Wenn sie angegeben ist, ist sie eindeutig.
- Der Titel ist Pflicht und über alle Module hinweg eindeutig.
- Module anlegen, anzeigen und ändern. Ein Modul, das in einem Handbuch
  verwendet wird, kann nicht gelöscht werden.
- Dozenten und Literatur werden einmal erfasst und wiederverwendet.

### FA-04 Module zuordnen
- Ein Modul wird einem Handbuch mit Studiensemester (>= 1) und
  Art (Pflicht oder Wahlpflicht) zugeordnet.
- Ein Modul kommt je Handbuch höchstens einmal vor.

### FA-05 Modulversionen und Unveränderlichkeit (optional, nur bei Restzeit)
- Ein Modul hat mehrere Modulversionen mit den inhaltlichen Feldern aus FA-03.
- Veröffentlichte Handbücher und die darin verwendeten Modulversionen
  sind nicht änderbar. Eine Änderung erzeugt eine neue Modulversion.
- Eine Modulzuordnung verweist dann auf eine Modulversion statt auf das Modul.
- Bis dahin gilt: Eine Modulzuordnung verweist auf das Modul, und Änderungen
  am Modul wirken in allen Handbüchern, die es verwenden.
- Der Entwurf muss so gebaut sein, dass FA-05 später ohne Umbau der
  Handbuch- und Planerlogik ergänzt werden kann.

### FA-06 Word-Export
- Erzeugt eine .docx-Datei je Handbuch, auch für veröffentlichte Handbücher.
- Aufbau in dieser Reihenfolge: Titelseite, Studienverlaufsplan, Modulblätter.
- Die Titelseite enthält Studiengang, Version, Prüfungsordnung und gültig ab.
- Der Studienverlaufsplan enthält die Module je Semester mit Credits und
  Credit-Summe.
- Die Modulblätter enthalten alle zugeordneten Module mit ihren Feldern, sortiert
  nach Semester.
- Solange FA-11 fehlt, wird ein PDF-Export (`format=pdf`) mit Status 501 abgelehnt.

### FA-10 Studienplaner (Drag-and-drop)
- Dreispaltige Ansicht je Modulhandbuch: links die Menüleiste, in der Mitte
  ein Raster mit einer Zeile je Semester, rechts die Liste der verfügbaren Module.
- Module werden aus der Liste in ein Semester gezogen, zwischen Semestern
  verschoben und zurück in die Liste gezogen, um die Zuordnung zu entfernen.
- Die Liste zeigt nur Module, die im Handbuch noch nicht zugeordnet sind, und
  ist durchsuchbar.
- Je Semester sind höchstens N anrechenbare Credits erlaubt (N je Handbuch einstellbar, beim
  Anlegen optional, Standard 30). Die Credits bilden den Workload ab. Anrechenbar sind alle
  Pflichtmodule plus das größte Wahlpflichtmodul des Semesters, weil ein Student je Semester
  höchstens ein Wahlpflichtfach belegt. Beispiel: 3 Pflicht- und 3 Wahlpflichtmodule mit je 5 CP
  ergeben 20 anrechenbare CP.
- Ein Semester darf beim Planen überfüllt werden, damit sich z. B. ein weiteres Wahlpflichtmodul
  aufnehmen lässt. Das Raster zeigt je Semester die anrechenbaren Credits und N und hebt
  überfüllte Semester hervor. Geprüft wird erst beim Veröffentlichen (FA-02).
- Jede Änderung wird sofort über die REST-API gespeichert (FA-04).
- Pflicht/Wahlpflicht und Studienrichtung lassen sich an der Karte im Raster ändern.
- Die Anzahl der Semester und N sind je Handbuch einstellbar.
- Die Anzahl der Semester lässt sich nicht unter die aktuelle Belegung senken (FA-02); N schon.
- In einem veröffentlichten Handbuch werden alle Änderungen abgelehnt und der Grund
  angezeigt (FA-02).

### FA-11 PDF-Export (optional, nur bei Restzeit)
- Der Export aus FA-06 steht zusätzlich als PDF zur Verfügung.
- Inhalt und Reihenfolge sind identisch zum Word-Export: Titelseite, Studienverlaufsplan,
  Modulblätter nach Semester.
- Das Format wird beim Export gewählt (Parameter `format=docx|pdf`, Standard `docx`).
- Der Entwurf des Exports (FA-06) muss so gebaut sein, dass ein weiteres Format ohne
  Änderung des Ablaufs ergänzt werden kann.

### FA-07 Oberfläche
- FA-01 bis FA-04, FA-06, FA-09 und FA-10 sind über die Web-UI bedienbar.
  FA-05 nur, wenn es umgesetzt wird.

### FA-08 REST-API
- FA-01 bis FA-04, FA-06, FA-09 und FA-10 sind über eine REST-API verfügbar.
  FA-05 nur, wenn es umgesetzt wird.
- Jedes Objekt hat ein Feld `id`.
- Listen unterstützen Paginierung, Sortierung und Filter und liefern die
  Gesamtzahl der Treffer.
- Mehrere Objekte lassen sich anhand ihrer IDs in einem Aufruf laden.
- Handbuch kopieren, veröffentlichen und exportieren sind eigene Endpunkte.
- Der Export liefert die .docx-Datei als Download.
- Fehler liefern passende Statuscodes (400, 404, 409, 501 für noch nicht umgesetzte
  Funktionen) und eine Fehlermeldung.
- Die API ist mit OpenAPI dokumentiert.

### FA-09 Dozenten und Literatur verwalten
- Anlegen, anzeigen, ändern, löschen.
- Verwendete Einträge können nicht gelöscht werden.
- Literatur hat Autoren, Titel, Jahr, Auflage und Verlag. Jahr, Auflage und Verlag
  sind optional.

## 4. Nicht-funktionale Anforderungen
- NFA-01: Backend mit Spring Boot, Frontend mit React und react-admin (TypeScript, Vite).
  Das Frontend greift ausschließlich über die REST-API auf das Backend zu.
- NFA-02: Keine redundante Datenhaltung. Abgeleitete Werte (Selbststudium,
  Notengewicht, Verlaufsplan) werden berechnet.
- NFA-03: Geschäftsregeln sind durch automatisierte Tests abgedeckt.
- NFA-04: Die REST-API ist im Browser mit einer interaktiven Dokumentation
  erreichbar, in der sich Aufrufe ausprobieren lassen.
- NFA-05 (optional, nur bei Restzeit): Zweites, unabhängiges Frontend im LCARS-Design
  (eigene React-Komponentenbibliothek, ohne react-admin). Es nutzt dieselbe REST-API wie das
  react-admin-Frontend. Dafür darf das Backend keine Annahmen über ein bestimmtes Frontend
  enthalten. Der Funktionsumfang richtet sich nach FA-07 und FA-10, er kann kleiner sein
  (zum Beispiel nur Studienplaner und Export).

## 5. Nicht im Umfang
- Layout und Inhaltsverzeichnis des Word-Dokuments
- Persönliche Stundenplanung für Studierende
- Drag-and-drop außerhalb des Studienplaners (FA-10)

## 6. Annahmen (bestätigt)
- A-01: Keine Anmeldung und keine Rollen nötig.
- A-02: Workload und Kontaktzeit werden gespeichert (nicht aus Credits ableitbar:
  5 ECTS = 125 h, 6 CP = 180 h). Selbststudium = Workload - Kontaktzeit wird am Modul
  berechnet. Notengewicht = Credits / Gesamt-Credits des Studiengangs (180) wird im
  Studienverlaufsplan berechnet, nicht am Modul.
- A-03: Der Verlaufsplan entsteht allein aus den Zuordnungen.
- A-04: Wahlpflichtmodule stehen mit einem empfohlenen Semester im Plan.
- A-05: Studienrichtungen (z. B. Anwendungsentwicklung, KI, Systemintegration)
  sind ein optionales Feld der Modulzuordnung. Der Verlaufsplan zeigt sie als
  parallele Spalten je Semester.
- A-06: Wahlpflichtblöcke und Container des Beispiel-Handbuchs sind nicht im Umfang.
  Wahlpflicht wird über die Art der Zuordnung (Pflicht, Wahlpflicht) abgebildet.
