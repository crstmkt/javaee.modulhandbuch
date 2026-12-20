# Fachkonzeptmodell (Entwurf)

Basis: `requirements.md` (FA-01 bis FA-10). FA-05 (Modulversionen) ist optional und
hier nicht enthalten, siehe Erweiterungspfad am Ende.

## Klassendiagramm

```mermaid
classDiagram
    direction LR

    class Studiengang {
        +Long id
        +String name
        +String abschluss
        +int gesamtCredits
    }

    class Modulhandbuch {
        +Long id
        +String version
        +String pruefungsordnung
        +LocalDate gueltigAb
        +Status status
        +int anzahlSemester
        +int maxCreditsProSemester
    }

    class Modulzuordnung {
        +Long id
        +int studiensemester
        +Art art
        +String studienrichtung
        +int position
    }

    class Modul {
        +Long id
        +String kennnummer
        +String titel
        +int credits
        +int workload
        +int kontaktzeit
        +int dauerSemester
        +Haeufigkeit haeufigkeit
        +String lernergebnisse
        +String inhalte
        +String lehrUndLernformen
        +String formaleVoraussetzungen
        +String inhaltlicheVoraussetzungen
        +String pruefungsform
        +String pruefungsvorleistung
        +String vergabeVoraussetzungen
        +String verwendung
        +String sonstiges
        +selbststudium() int
    }

    class Lehrveranstaltung {
        +Long id
        +String art
        +double sws
        +Integer gruppengroesse
    }

    class Dozent {
        +Long id
        +String titel
        +String vorname
        +String nachname
    }

    class Literatur {
        +Long id
        +String autoren
        +String titel
        +Integer jahr
        +String auflage
        +String verlag
    }

    class Status {
        <<enumeration>>
        ENTWURF
        VEROEFFENTLICHT
    }

    class Art {
        <<enumeration>>
        PFLICHT
        WAHLPFLICHT
    }

    class Haeufigkeit {
        <<enumeration>>
        WINTERSEMESTER
        SOMMERSEMESTER
        JEDES_SEMESTER
    }

    Studiengang "1" --> "*" Modulhandbuch : hat Versionen
    Modulhandbuch "1" *-- "*" Modulzuordnung : enthält
    Modulzuordnung "*" --> "1" Modul : verweist auf
    Modul "1" *-- "*" Lehrveranstaltung : besteht aus
    Modul "*" --> "0..1" Dozent : modulbeauftragter
    Modul "*" --> "*" Dozent : lehrende
    Modul "*" --> "*" Literatur : empfiehlt
```

## Regeln zum Modell

| Regel | Anforderung |
|---|---|
| Versionsbezeichnung je Studiengang eindeutig | FA-02 |
| `Modul.titel` eindeutig, `Modul.kennnummer` optional und bei Angabe eindeutig | FA-03 |
| Pro Handbuch höchstens eine Zuordnung je Modul | FA-04 |
| `studiensemester` zwischen 1 und `Modulhandbuch.anzahlSemester` | FA-04 |
| Je Semester höchstens `maxCreditsProSemester` anrechenbare Credits (beim Anlegen optional, Standard 30); im Entwurf darf ein Semester überfüllt werden, geprüft wird beim Veröffentlichen | FA-02, FA-10 |
| `anzahlSemester` nicht unter das höchste belegte Semester senkbar; `maxCreditsProSemester` frei änderbar | FA-02, FA-10 |
| Veröffentlichtes Handbuch: Kopfdaten und Zuordnungen nicht änderbar, nicht löschbar; Kopieren und Exportieren erlaubt | FA-02 |
| Veröffentlichen nur aus ENTWURF, nur mit mindestens einer Zuordnung und ohne überfülltes Semester | FA-02 |
| `position` ordnet die Karten innerhalb eines Semesters | FA-10 |
| Studiengang mit Handbüchern, Modul mit Zuordnungen, Dozent oder Literatur in Verwendung: nicht löschbar | FA-01, FA-03, FA-09 |

## Abgeleitete Werte (nicht gespeichert)

| Wert | Berechnung |
|---|---|
| Selbststudium | `workload - kontaktzeit` |
| Notengewicht | `credits / Studiengang.gesamtCredits`, berechnet im Studienverlaufsplan (nicht am Modul) |
| Anrechenbare Credits eines Semesters | Summe der PFLICHT-Module plus das größte WAHLPFLICHT-Modul, weil ein Student je Semester höchstens ein Wahlpflichtfach belegt (`Semesterlast`) |
| Studienverlaufsplan | Zuordnungen eines Handbuchs, gruppiert nach `studiensemester` (und optional `studienrichtung`) |

`workload` und `kontaktzeit` (Stunden) werden am Modul gespeichert, nicht an der Lehrveranstaltung,
weil sie sich nicht aus den Credits ableiten
lassen (5 ECTS = 125 h, 6 CP = 180 h).

## Architektur

Schichten: REST-Controller → Service → Repository. Das Frontend spricht nur mit den Controllern.
Entities verlassen die Service-Schicht nicht, die Controller arbeiten mit DTOs.

```mermaid
classDiagram
    direction LR

    class ModulzuordnungController {
        +platziere(ModulzuordnungDto)
        +verschiebe(zuordnungId, ModulzuordnungDto)
        +entferne(zuordnungId)
    }
    class ModulhandbuchController {
        +kopiere(id)
        +veroeffentliche(id)
        +exportiere(id)
    }
    class StudienplanerService {
        <<facade>>
        +platziere(handbuchId, modulId, semester, position)
        +entferne(zuordnungId)
    }
    class ModulhandbuchService {
        +kopiere(id) Modulhandbuch
        +veroeffentliche(id)
    }
    class ExportService {
        +exportiere(handbuchId) byte[]
    }
    class Platzierungsregel {
        <<interface>>
        +pruefe(Modulhandbuch, Platzierung)
    }
    class ModulNurEinmalRegel
    class SemesterImBereichRegel
    class HandbuchExporter {
        <<abstract>>
        +exportiere(Modulhandbuch) byte[]
        #titelseite(Modulhandbuch)*
        #verlaufsplan(Modulhandbuch)*
        #modulblatt(Modul)*
        #abschliessen()* byte[]
    }
    class WordHandbuchExporter
    class PdfHandbuchExporter
    class HandbuchDokumentBuilder {
        +titelseite(Modulhandbuch) HandbuchDokumentBuilder
        +verlaufsplan(Modulhandbuch) HandbuchDokumentBuilder
        +modulblatt(Modul) HandbuchDokumentBuilder
        +build() byte[]
    }
    class ModulhandbuchRepository {
        <<interface>>
    }
    class ModulzuordnungRepository {
        <<interface>>
    }
    class ModulRepository {
        <<interface>>
    }
    class ModulMapper {
        <<mapper>>
        +toDto(Modul) ModulDto
        +toEntity(ModulDto) Modul
    }

    ModulzuordnungController --> StudienplanerService
    ModulhandbuchController --> ModulhandbuchService
    ModulhandbuchController --> ExportService
    StudienplanerService --> Platzierungsregel : prüft alle
    Platzierungsregel <|.. ModulNurEinmalRegel
    Platzierungsregel <|.. SemesterImBereichRegel
    StudienplanerService --> ModulzuordnungRepository
    StudienplanerService --> ModulhandbuchRepository
    ModulhandbuchService --> ModulhandbuchRepository
    ExportService --> HandbuchExporter
    HandbuchExporter <|-- WordHandbuchExporter
    HandbuchExporter <|-- PdfHandbuchExporter : optional, FA-11
    WordHandbuchExporter --> HandbuchDokumentBuilder
    ExportService --> ModulhandbuchRepository
    ModulMapper ..> ModulRepository : lädt Referenzen
```

| Pattern | Klassen | Begründung |
|---|---|---|
| Layered Architecture | Controller, Service, Repository | Trennung von REST, Geschäftsregeln und Datenzugriff |
| Repository | `*Repository` (Spring Data JPA) | Datenzugriff hinter Interfaces |
| DTO + Mapper | `ModulMapper` (z. B. MapStruct) | Keine Entities im API, berechnetes `selbststudium` im Modul-DTO; `notengewicht` nur im Studienverlaufsplan |
| Facade | `StudienplanerService` | Eine Schnittstelle für den Planer, Regeln und Repositories bleiben verborgen. Die Endpunkte liegen im `ModulzuordnungController`, einen eigenen `StudienplanerController` gibt es nicht. |
| Strategy | `Platzierungsregel` und ihre Implementierungen | Jede Platzierungsregel aus FA-04 einzeln testbar, neue Regeln ohne Umbau |
| Builder | `HandbuchDokumentBuilder` | Word-Dokument (Apache POI) schrittweise aufbauen, FA-06. Wird vom `WordHandbuchExporter` verwendet. |
| Template Method | `HandbuchExporter`, `WordHandbuchExporter` (Kern, FA-06); `PdfHandbuchExporter` optional (FA-11) | `exportiere` legt den Ablauf fest (Titelseite, Verlaufsplan, Modulblätter nach Semester, Abschluss), die Unterklassen liefern nur die Ausgabe je Format. Word und PDF teilen sich so den Ablauf. |
| Prototype (tiefe Kopie) | `ModulhandbuchService.kopiere` | Zuordnungen werden neu angelegt, Module nur referenziert (FA-02) |

Die Regeln werden als Spring-Beans registriert, der Service bekommt `List<Platzierungsregel>`
injiziert. Eine verletzte Regel wirft eine Fachausnahme, die der Controller als `409` mit
Meldung zurückgibt (FA-08).

## Erweiterungspfad für FA-05 (Modulversionen)

Die inhaltlichen Felder des Moduls wandern in eine neue Klasse `Modulversion`
(`Modul "1" *-- "*" Modulversion`). `Modul` behält nur die Identität (`id`, `titel`,
`kennnummer`). `Modulzuordnung` verweist dann auf `Modulversion` statt auf `Modul`. Handbuch- und
Plannerlogik bleiben unverändert, weil sie nur die Zuordnung verwenden.

## Offene Punkte

- `studienrichtung` ist ein Freitext an der Zuordnung (A-05). Eine eigene Klasse wäre nur nötig,
  wenn Richtungen je Studiengang verwaltet werden sollen.
- `Lehrveranstaltung.art` ist ein Freitext (Vorlesung, Übung, Praktikum ...). Eine Enumeration
  wäre möglich, im Handbuch kommen aber unterschiedliche Bezeichnungen vor.
