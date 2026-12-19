# Design-Entscheidungen

Ergänzt `requirements.md` und `domain.md`. Hier stehen technische Entscheidungen, die in der Aufgabe
nicht vorgegeben sind.

## Stack

| Bereich | Entscheidung |
|---|---|
| Backend | Spring Boot, Spring Data JPA, Bean Validation |
| Frontend | React, react-admin, TypeScript, Vite, dnd-kit für den Studienplaner (FA-10) |
| API | REST, JSON, Vertrag in `openapi.yaml`, Beschreibung zur Laufzeit von springdoc erzeugt, TypeScript-Typen daraus generiert |
| API-Oberfläche | Scalar (statt Swagger UI), liest `/v3/api-docs` |
| Word-Export | Apache POI |
| Migrationen | Flyway |
| Tests | JUnit 5, Spring Boot Test |

## Datenbank

| Umgebung | Datenbank | Profil |
|---|---|---|
| Entwicklung und Tests | H2 | Standard (`application.yaml`) |
| Produktion | PostgreSQL | `postgres` (`application-postgres.yaml`) |

- Die Anwendung startet ohne Zusatzinstallation mit H2 (`java -jar`).
- Für PostgreSQL liegt eine `docker-compose.yml` im Repository.
- H2 läuft im PostgreSQL-Kompatibilitätsmodus (`MODE=PostgreSQL`), damit sich Entwicklung und
  Produktion möglichst wenig unterscheiden.
- Flyway-Migrationen sind portables SQL ohne datenbankspezifische Typen. Dieselben Skripte laufen
  auf beiden Datenbanken.
- Regeln werden zusätzlich als Constraints in der Datenbank abgesichert:
  - Unique auf (Handbuch, Modul) bei Modulzuordnungen (FA-04)
  - Unique auf `Modul.titel`, Unique auf `Modul.kennnummer` (FA-03)
  - Unique auf (Studiengang, Versionsbezeichnung) (FA-02)
  - Fremdschlüssel überall, kein Löschen verwendeter Einträge (FA-01, FA-03, FA-09)
- Ein Teil der Integrationstests sollte einmal gegen PostgreSQL laufen (Testcontainers), um
  Unterschiede zu H2 zu finden. Das ist optional und nur nötig, wenn Zeit bleibt.

## API-Dokumentation

- springdoc erzeugt `/v3/api-docs` aus den Controllern, Swagger UI ist abgeschaltet
  (`springdoc.swagger-ui.enabled=false`).
- Scalar wird als statische Seite unter `/api-docs` ausgeliefert und zeigt auf `/v3/api-docs`.
- Ein Test vergleicht Pfade und Methoden aus `/v3/api-docs` mit `openapi.yaml`, damit Vertrag und
  Code nicht auseinanderlaufen.
- In Produktion ist die Seite per Profil abschaltbar.

## Architektur

Siehe `domain.md`, Abschnitt Architektur: Layered Architecture, DTO und Mapper, Facade, Strategy
für Platzierungsregeln, Builder und Template Method für den Export.

## Auslieferung

- Der React-Build wird in Spring Boot als statische Dateien ausgeliefert, sodass ein JAR genügt.
- Pfade des React-Routers, die nicht unter `/api` liegen, werden auf `index.html` umgeleitet.
- Entwicklung: Vite-Entwicklungsserver mit Proxy für `/api`, damit kein CORS nötig ist.
- Repository: `backend/`, `frontend/`, `openspec/`, `docs/`. Ein optionales zweites Frontend
  im LCARS-Design (NFA-05) läge als `frontend-lcars/` daneben und nutzt dieselbe API.
- Konsequenz fürs Backend: Alle Frontend-Funktionen laufen über die in `openapi.yaml`
  beschriebene API. Die Besonderheiten von react-admin (`X-Total-Count`, `ids`-Filter) bleiben
  harmlos für andere Clients.

## Offen

- Datenbank-Details je Entity (Spaltentypen, Längen) folgen mit der ersten Migration.
- Lange Texte (Lernergebnisse, Inhalte) als `TEXT`, nicht als `VARCHAR` mit Länge.
