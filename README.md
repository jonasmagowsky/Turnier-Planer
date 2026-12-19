# Bierpong-Turnier

Turnierplaner für private Bierpong-Turniere, lokal auf dem eigenen Laptop:
**Spring Boot 3.5 · Java 21 · PostgreSQL 17 · Flyway · Docker Compose**.

Funktionen: Turniere anlegen, Teams mit Spielern, 5 Spielmodi (Gruppenphase + K.-o., neuer
Champions-League-Modus mit Ligaphase, Liga, Schweizer System, K.-o.), zufällige Auslosung,
Ergebnisse, Tabellen mit Tiebreakern, K.-o.-Baum, Regeln, Kosten, Checkliste, Statistik,
Beamer-Ansicht, Historie mit Hall of Fame. Spielplan, Tabelle und ein Komplettbericht lassen
sich als **PDF** exportieren, alle Daten zusätzlich als JSON-Backup.

---

## Schnellstart (nur Docker nötig)

```bash
cp .env.example .env          # Passwort anpassen
docker compose up -d --build  # erster Build dauert ein paar Minuten
```

Dann <http://localhost:8080> öffnen. Stoppen mit `docker compose down`.
Die Daten liegen im Docker-Volume `bierpong-data` und **bleiben erhalten**, auch wenn du die
Container oder Images löschst.

> ⚠️ `docker compose down -v` oder `docker volume rm bierpong-data` löscht alle Turniere
> unwiderruflich. Vorher ein Backup machen (siehe unten).

## Entwicklung

```bash
docker compose up -d db       # nur PostgreSQL starten
mvn spring-boot:run           # App lokal mit Java 21 starten (oder in IntelliJ: BierpongApplication)
mvn test                      # Tests; der Integrationstest startet PostgreSQL per Testcontainers
```

Ist kein Docker vorhanden, wird der Integrationstest automatisch übersprungen.
`http/api.http` enthält Beispielaufrufe für den HTTP-Client von IntelliJ oder VS Code.

## Architektur

```
Browser (static/index.html)
  │   Turnierlogik: Auslosung, Spielplan, Tabellen, Tiebreaker, K.-o.-Baum, PDF (jsPDF)
  │   REST/JSON
  ▼
TournamentController   /api/tournaments …          ← HTTP, Statuscodes, Export-Datei
  ▼
TournamentService      Upsert, Validierung, Import  ← Transaktionen, Fachregeln
  ▼
TournamentRepository   Spring Data JPA
  ▼
PostgreSQL             Tabelle tournament (jsonb + Metadaten-Spalten), Schema per Flyway
```

**Warum ein JSON-Dokument pro Turnier?** Ein Turnier wird immer als Ganzes geladen und gespeichert,
und das Datenmodell (Modi, Regeln, Kosten …) ändert sich in einem Hobbyprojekt schnell. Mit `jsonb`
braucht nicht jede neue Einstellung eine Migration. Name, Datum, Modus und Sieger stehen trotzdem als
eigene Spalten daneben, damit Listen und Auswertungen per SQL möglich bleiben. Zum Beispiel:

```sql
select name, champion, jsonb_array_length(data->'teams') as teams from tournament order by event_date desc;
```

Wichtige Bausteine:

| Datei | Aufgabe |
|---|---|
| `tournament/Tournament.java` | JPA-Entity, `@Version` für optimistisches Locking |
| `tournament/TournamentMeta.java` | Validierung + Ableitung der Metadaten (reine Funktion, Unit-getestet) |
| `tournament/TournamentService.java` | Anwendungslogik, Import „alles oder nichts“ |
| `tournament/TournamentController.java` | REST-Endpunkte |
| `common/ApiExceptionHandler.java` | Fehler → RFC-9457-Problem-Details (400/404/409) |
| `db/migration/V1__create_tournament.sql` | Schema (Flyway) |
| `static/index.html` | Frontend; `<meta name="bierpong-api">` schaltet es auf die REST-API |
| `static/vendor/` | jsPDF + AutoTable lokal, damit der PDF-Export auch offline funktioniert |

## REST-API

| Methode | Pfad | Beschreibung |
|---|---|---|
| GET | `/api/tournaments` | alle Turniere (vollständig) |
| GET | `/api/tournaments/summary` | schlanke Liste |
| GET | `/api/tournaments/{id}` | ein Turnier |
| PUT | `/api/tournaments/{id}` | anlegen oder ersetzen |
| DELETE | `/api/tournaments/{id}` | löschen |
| GET | `/api/tournaments/export` | JSON-Backup aller Turniere als Datei |
| POST | `/api/tournaments/import` | JSON-Backup einspielen (`{"tournaments":[…]}`) |
| GET | `/actuator/health` | Healthcheck |

## Backups

- **In der App:** Daten & Backup → „Alle Turniere als JSON speichern“. Das Format ist dasselbe wie
  in der Claude-Artifact-Version, du kannst Turniere also in beide Richtungen umziehen.
- **Datenbank-Dump:** `./scripts/backup.sh` legt einen SQL-Dump in `backups/` ab,
  `./scripts/restore.sh backups/<datei>.sql` spielt ihn wieder ein.

## Mögliche nächste Schritte

1. **Turnierlogik ins Backend portieren** (Tabellenberechnung, Tiebreaker, Auslosung) und mit
   JUnit testen. Dann wird das Backend zur „Single Source of Truth“, und der PDF-Export kann
   serverseitig laufen (z. B. mit OpenPDF).
2. Relationales Modell (`team`, `player`, `match`, `cost`) per Flyway-Migration `V2__…` einführen,
   etwa für spielerbezogene Statistiken über alle Turniere.
3. OpenAPI-Doku mit `springdoc-openapi` ergänzen.
4. Login (Spring Security), falls die App später im WLAN für mehrere Geräte erreichbar sein soll.
   Dafür in `docker-compose.yml` das `127.0.0.1:` vor dem Port entfernen.
5. CI mit GitHub Actions: `mvn verify` bei jedem Push.
