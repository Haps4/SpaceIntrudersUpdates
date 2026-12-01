# Space Intruders – Scoreboard API

REST-Backend für das Scoreboard von Space Intruders.
Gebaut mit **Kotlin**, **Spring Boot 4.2** und **Gradle 9.9**; die Daten liegen in einer **SQLite**-Datei.
Das Datenbankschema wird über **Liquibase** verwaltet.

## Voraussetzungen

| Was     | Version | Hinweis |
|---------|---------|---------|
| JDK     | **25**  | Wird über die Gradle-Toolchain verlangt (`build.gradle.kts`). Ein anderes installiertes JDK reicht zum Starten von Gradle, solange ein JDK 25 auf dem Rechner gefunden wird (z. B. über IntelliJ heruntergeladen unter `~/.jdks`). |
| Gradle  | –       | Nicht nötig: Der mitgelieferte Wrapper (`gradlew` / `gradlew.bat`) lädt Gradle 9.9.3 automatisch herunter. |

Kein separater Datenbankserver nötig, denn SQLite legt die DB-Datei beim ersten Start selbst an.

## Schnellstart

Alle Befehle im Ordner `scoreboard/` ausführen.

**Windows (PowerShell / CMD)**
```powershell
.\gradlew.bat bootRun
```

**macOS / Linux / Git Bash**
```bash
./gradlew bootRun
```

Die App läuft danach auf **http://localhost:8080**.

| URL | Beschreibung |
|-----|--------------|
| http://localhost:8080/ | Scoreboard-UI (Highscore-Liste, nur lesend) |
| http://localhost:8080/swagger-ui/index.html | Swagger UI: API im Browser ausprobieren |
| http://localhost:8080/v3/api-docs           | OpenAPI-Spezifikation (JSON) |

## Wichtige Gradle-Befehle

| Befehl | Was passiert |
|--------|--------------|
| `gradlew bootRun` | App im Entwicklungsmodus starten (mit DevTools und Auto-Restart) |
| `gradlew build`   | Kompilieren, Tests ausführen und ein ausführbares JAR bauen |
| `gradlew test`    | Nur die Tests ausführen (Report: `build/reports/tests/test/index.html`) |
| `gradlew clean`   | Build-Ordner löschen |

### Als JAR starten

```bash
./gradlew bootJar
java --enable-native-access=ALL-UNNAMED -jar build/libs/scoreboard-0.0.1-SNAPSHOT.jar
```

## Mit Docker starten

Dafür wird nur Docker benötigt, kein lokales JDK. Das JAR wird im Container gebaut.

Vorher einmal den API-Key anlegen (siehe [API-Key](#api-key)):
```bash
cp .env.example .env             # dann SCOREBOARD_API_KEY in .env eintragen
```
Ohne Key bricht `docker compose up` mit einer Fehlermeldung ab.

```bash
docker compose up -d --build     # bauen & im Hintergrund starten
docker compose logs -f           # Logs ansehen
docker compose down              # stoppen (Daten bleiben erhalten)
docker compose down -v           # stoppen UND Datenbank löschen
```

Danach ist die App unter http://localhost:8080 erreichbar.

- **Daten:** Die SQLite-Datei liegt im Docker-Volume `scoreboard-data` (im Container unter `/data/scoreboard.db`). Sie übersteht Neustarts und neue Builds.
- **Anderer Port:** `SCOREBOARD_PORT=9090 docker compose up -d`. Der Port lässt sich auch in einer `.env`-Datei neben der `docker-compose.yml` setzen, z. B. wenn `bootRun` schon auf 8080 läuft.
- **Image:** Der Build läuft in zwei Stufen. Gebaut wird mit `eclipse-temurin:25-jdk`, ausgeführt mit `eclipse-temurin:25-jre` als Nicht-Root-User `app`. Der erste Build dauert einige Minuten, weil Gradle und die Abhängigkeiten heruntergeladen werden. Danach sind sie gecacht.
- **Backup:** `docker cp scoreboard:/data/scoreboard.db ./backup.db`

### Fertiges Image aus der GitHub Container Registry

Der Workflow `.github/workflows/scoreboard-docker.yml` testet und baut das Image und legt es unter `ghcr.io/haps4/space-intruders-scoreboard` ab:

| Auslöser                                  | Tags                          |
|-------------------------------------------|-------------------------------|
| Push auf `version.1.2` (Änderung in `scoreboard/`) | `latest`, `sha-<kurz>`  |
| Git-Tag `scoreboard-v1.2.3`               | `1.2.3`, `1.2`, `sha-<kurz>`  |
| Pull Request                              | nur bauen, kein Push          |
| Manuell (*Actions → Run workflow*)        | `sha-<kurz>` (+ `latest` auf `version.1.2`) |

```bash
docker pull ghcr.io/haps4/space-intruders-scoreboard:latest
```
Um das Image in `docker-compose.yml` zu nutzen statt lokal zu bauen, `build: .` entfernen und `image:` auf die obige Adresse setzen.

## Konfiguration

Die Konfiguration steht in `src/main/resources/application.yaml`. Diese Werte lassen sich über Umgebungsvariablen überschreiben:

| Variable             | Standard        | Bedeutung |
|----------------------|-----------------|-----------|
| `PORT`               | `8080`          | HTTP-Port des Servers |
| `SCOREBOARD_API_KEY` | *(leer)*        | API-Key für `POST /v1/newScore`. Ist er leer, scheitert **jeder** POST mit `500` |
| `SCOREBOARD_DB_PATH` | `scoreboard.db` | Pfad zur SQLite-Datei (relativ zum Arbeitsverzeichnis) |

Beispiel (PowerShell):
```powershell
$env:PORT = "9090"; .\gradlew.bat bootRun
```

## API

| Methode | Pfad                             | Body | Beschreibung |
|---------|----------------------------------|------|--------------|
| `GET`   | `/v1/scores`                     | –    | Die 10 besten Scores mit Rang |
| `GET`   | `/v1/scores/search?username=...` | –    | Bis zu 20 Scores, deren Username den Suchbegriff enthält (Groß-/Kleinschreibung egal), mit Rang in der Gesamtwertung. `400` bei leerem Suchbegriff oder mehr als 32 Zeichen |
| `POST`  | `/v1/newScore`                   | `{"username": "...", "score": 123}` | Score speichern. Pro Username gibt es genau einen Eintrag: Existiert der Name schon, wird sein Score überschrieben. **Braucht den Header `X-API-Key`.** Antwort `201` mit dem gespeicherten Eintrag, `401` bei fehlendem/falschem Key, `400` bei leerem/zu langem Namen (> 32 Zeichen) oder negativem Score |

Die beiden `GET`-Endpunkte liefern Einträge der Form `{"rank": 4, "username": "Astro", "score": 9100}`.
Gleiche Punktzahl ergibt den gleichen Rang, danach wird übersprungen (1, 2, 3, 4, 4, 6 …).

Fehler kommen einheitlich als [Problem Details](https://www.rfc-editor.org/rfc/rfc9457) zurück, z. B.:
```json
{ "title": "Unauthorized", "status": 401, "detail": "Provided api key is not valid" }
```
Im Code wirft man dafür eine `ApiException` bzw. eine Unterklasse (`BadRequestException`, `UnauthorizedException`).
Der `ApiExceptionHandler` übersetzt sie in die passende Antwort.

Beispiel:
```bash
curl -X POST http://localhost:8080/v1/newScore \
     -H "Content-Type: application/json" \
     -H "X-API-Key: <dein-key>" \
     -d '{"username":"player1","score":4200}'
```

### API-Key

Scores eintragen darf nur, wer den statischen API-Key kennt, also das Spiel. Lesen (`GET`) ist offen.

- Der Key kommt aus der Umgebungsvariable `SCOREBOARD_API_KEY`. Erzeugen z. B. mit `openssl rand -hex 32`.
- **Lokal (`bootRun`):** Variable vor dem Start setzen:
  ```powershell
  $env:SCOREBOARD_API_KEY = "<dein-key>"; .\gradlew.bat bootRun
  ```
  ```bash
  SCOREBOARD_API_KEY=<dein-key> ./gradlew bootRun
  ```
- **Docker:** in die `.env` eintragen (Vorlage: `.env.example`).
- Ohne gesetzten Key startet die App trotzdem, beantwortet aber jeden POST mit `500` („Service API key is empty“, auch im Log).
- Die `.env` ist per `.gitignore` ausgeschlossen. Den Key nie committen.
- In der Swagger UI über den Button **Authorize** eintragen.

> Hinweis: Ein statischer Key schützt nur, solange er geheim bleibt. Steckt er im Spiel-Client (z. B. in einem Browser-Spiel), kann ihn jeder mit etwas Aufwand auslesen.

## Datenbank

- Die SQLite-Datei (`scoreboard.db`) wird beim Start automatisch erzeugt und ist per `.gitignore` von Git ausgeschlossen.
- Schemaänderungen kommen **ausschließlich** über Liquibase:
  `src/main/resources/db/changelog/db.changelog-master.yaml`. Dafür ein neues `changeSet` anhängen, bestehende nie ändern.
- Hibernate steht auf `ddl-auto: validate`. Es prüft also nur, ob Entities und Tabellen zusammenpassen, und ändert selbst nichts am Schema.
- Bisher gibt es die Tabelle `score` (`id`, `username`, `score`) mit einem Index auf `score` (für Top 10 und Rangberechnung).

## Projektstruktur

```
scoreboard/
├── build.gradle.kts                 # Abhängigkeiten & Build-Konfiguration
├── settings.gradle.kts
├── gradlew / gradlew.bat            # Gradle-Wrapper
├── Dockerfile                       # Multi-Stage-Build (JDK 25 → JRE 25)
├── docker-compose.yml               # Service + Volume für die Datenbank
└── src/
    ├── main/
    │   ├── kotlin/spaceIntruders/api/scoreboard/
    │   │   ├── ScoreboardApplication.kt     # Einstiegspunkt
    │   │   ├── controller/                  # REST-Controller
    │   │   ├── repository/                  # Spring-Data-Repositories
    │   │   └── service/                     # Entity & Logik
    │   └── resources/
    │       ├── static/index.html            # Scoreboard-UI
    │       ├── application.yaml             # Konfiguration
    │       └── db/changelog/                # Liquibase-Migrationen
    └── test/                                # Tests
```

## Scoreboard-UI

Die UI ist eine einzelne statische Seite (`src/main/resources/static/index.html`, ohne Build-Schritt) und lädt die Daten über die REST-API.
- Zeigt die Top 10, die ersten drei Plätze in Gold, Silber und Bronze
- Suchfeld für den Username: Ergebnisse erscheinen beim Tippen und zeigen den echten Rang. `Esc` oder ✕ führt zurück zur Top 10
- Lädt die aktuelle Ansicht (Top 10 oder Suche) alle 10 Sekunden neu
- Rein lesend: Scores werden ausschließlich über `POST /v1/newScore` eingetragen
- Die Pixel-Schrift *Press Start 2P* kommt von Google Fonts. Ohne Internet wird eine Monospace-Schrift verwendet.

Mit `bootRun` (DevTools) reicht nach Änderungen an der Seite ein Neuladen im Browser.

## Troubleshooting

- **`table score already exists` beim Start**: Ein bestehendes Changeset wurde geändert (z. B. `id` oder `author`), daher will Liquibase die Tabelle erneut anlegen. Bestehende Changesets nie ändern. Lokal hilft es, `scoreboard.db` zu löschen. Dabei gehen die lokalen Daten verloren.

- **`Cannot find a Java installation ... languageVersion=25`**: Es fehlt ein JDK 25. Installieren (z. B. Temurin 25) oder in IntelliJ unter *File → Project Structure → SDKs → Download JDK* herunterladen.
- **`Port 8080 was already in use`**: Eine andere Instanz läuft noch. Diese beenden oder einen anderen Port über `PORT` setzen.
- **Warnung `restricted method in java.lang.System`**: Kommt vom SQLite-Treiber und ist harmlos. Bei `bootRun` und den Tests ist sie per `--enable-native-access=ALL-UNNAMED` bereits abgeschaltet.
