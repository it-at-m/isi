# Technischer Setup

Diese Seite erklärt Schritt für Schritt, wie man ISI auf dem eigenen Rechner startet: zuerst nur zum Ausprobieren,
danach zum Mitentwickeln. Alles läuft lokal, ein Zugang zum Netz der Stadt ist nicht nötig.

## Voraussetzungen

| Wofür                                   | Was                                                                                       |
| --------------------------------------- | ----------------------------------------------------------------------------------------- |
| ISI ausprobieren                        | [Podman](https://podman.io/) mit `podman compose` (oder Docker mit `docker compose`), Git |
| an Backend oder EAIs entwickeln         | zusätzlich JDK 21 und Maven 3.9                                                           |
| am Frontend oder an der Doku entwickeln | zusätzlich Node.js 24 und npm                                                             |
| Rechner                                 | rund 8 GB freier Arbeitsspeicher für die Container, Windows, macOS oder Linux             |

Unter Windows und macOS laufen die Container in einer virtuellen Maschine. Bei Podman muss sie gestartet sein
(`podman machine start`) und genug Speicher haben, z. B. `podman machine init --memory 8192`.

Alle Befehle auf dieser Seite sind für Podman geschrieben. Mit Docker gelten sie genauso, statt `podman` steht dann
`docker`.

## Schritt 1: hosts-Eintrag

Browser, Container und lokal gestartete Anwendungen müssen Keycloak (Anmeldung) und den S3-Speicher (Dokumente) unter
derselben Adresse erreichen. Deshalb einmalig in die hosts-Datei eintragen:

```text
127.0.0.1 keycloak s3
```

- Windows: `C:\Windows\System32\drivers\etc\hosts`, den Editor dafür als Administrator öffnen
- Linux und macOS: `/etc/hosts`, z. B. mit `sudo nano /etc/hosts`

## Schritt 2: ISI aus fertigen Images starten

```bash
git clone https://github.com/it-at-m/isi.git
cd isi/stack
podman compose --profile app up -d
```

Beim ersten Start werden alle Images geladen, das dauert einige Minuten. Danach braucht das Backend noch rund eine
Minute, bis es bereit ist. Den Stand zeigt:

```bash
podman compose --profile app ps
```

Wenn alle Dienste laufen, `http://localhost:12345` im Browser öffnen. Es erscheint die Anmeldung von Keycloak.

## Schritt 3: anmelden

Für jede Rolle gibt es einen Testbenutzer mit genau dieser Rolle, das Passwort ist immer `test`:

| Benutzer                       | Rolle                          | Aufgabe                                                                                                                              |
| ------------------------------ | ------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------ |
| `admin`                        | `admin`                        | administrative Aufgaben, darf alles                                                                                                  |
| `abfrageerstellung`            | `abfrageerstellung`            | Abfragen anlegen, später die gemeldeten Bedarfe übernehmen                                                                           |
| `sachbearbeitung`              | `sachbearbeitung`              | Angaben prüfen und bearbeiten, Abfragen mit Bauvorhaben verknüpfen, maßgebliche Abfragevariante und Werte für die Berichte festlegen |
| `bedarfsmeldung-kita`          | `bedarfsmeldung_kita`          | Kinderkrippen und Kindergärten pflegen, Bedarfe zu Abfragen melden                                                                   |
| `bedarfsmeldung-schule`        | `bedarfsmeldung_schule`        | Schulen pflegen, Bedarfe zu Abfragen melden                                                                                          |
| `bedarfsmeldung-sozialplanung` | `bedarfsmeldung_sozialplanung` | Nachbarschaftstreffs pflegen, Bedarfe zu Abfragen melden                                                                             |
| `flaechenbedarfsmeldung`       | `flaechenbedarfsmeldung`       | künftig eigene Werte bei der Bedarfsmeldung eintragen                                                                                |
| `bedarfsmeldung`               | `bedarfsmeldung`               | wird mit dem nächsten Release entfernt                                                                                               |
| `anwender`                     | `anwender`                     | Daten ansehen                                                                                                                        |

Die Rollen sind in der [Einführung](/einfuehrung#rollen) beschrieben. Welche Rechte eine Rolle genau hat, ist in
Keycloak im Reiter _Authorization_ des Clients `isi` festgelegt (Keycloak-Verwaltung siehe unten).

Zum ersten Ausprobieren am besten `admin` / `test`. Datenbanken, Suche, Dokumentenablage und Mailserver laufen mit,
Beispiel-Stammdaten werden beim ersten Start automatisch eingespielt.

## Was sonst noch läuft

| Adresse                                       | Was                                     | Zugang                    |
| --------------------------------------------- | --------------------------------------- | ------------------------- |
| `http://localhost:12345`                      | ISI                                     | Testbenutzer              |
| `http://localhost:8025`                       | Mailpit: alle Mails, die ISI verschickt | ohne Anmeldung            |
| `http://keycloak:8100/auth/admin`             | Keycloak-Verwaltung (Benutzer, Rollen)  | `admin` / `admin`         |
| `http://localhost:5050`                       | pgAdmin für beide Datenbanken           | ohne Anmeldung            |
| `http://localhost:8089/swagger-ui/index.html` | Schnittstellenbeschreibung des Backends | Token, siehe unten        |
| `localhost:5432` / `localhost:5431`           | PostgreSQL Backend / Reporting          | `isidbuser` / `isidbuser` |

Alle Ports und Zugangsdaten stehen in der
[README des Stacks](https://github.com/it-at-m/isi/tree/main/stack#dienste). Sie gelten nur für diese lokale Umgebung.

## Stoppen und zurücksetzen

```bash
podman compose --profile app down      # stoppen, die Daten bleiben erhalten
podman compose --profile app down -v   # stoppen und alle Daten löschen
```

Nach `down -v` startet ISI beim nächsten `up` wie beim ersten Mal, mit leeren Datenbanken und frischem Keycloak.

## Mitentwickeln

Für die Entwicklung läuft der Stack weiter, und nur die Anwendung, an der man arbeitet, startet man aus dem Quelltext.
Das Gateway leitet immer an dieselben Ports am Rechner weiter. Es merkt deshalb keinen Unterschied, ob eine Anwendung
im Container oder in der IDE läuft.

Beispiel Backend:

```bash
cd stack
podman compose --profile app up -d     # alles starten
podman compose stop backend            # Container stoppen, Port 8089 wird frei
cd ../backend
./runLocal.sh                          # Windows: runLocal.bat
```

ISI öffnet man weiterhin über `http://localhost:12345`, das Gateway nutzt jetzt das Backend aus dem Quelltext.

| Anwendung     | im Ordner       | starten mit                                            | Port |
| ------------- | --------------- | ------------------------------------------------------ | ---- |
| Frontend      | `frontend`      | `npm install`, dann `npm run dev`                      | 8081 |
| Backend       | `backend`       | `./runLocal.sh` bzw. `runLocal.bat`                    | 8089 |
| Reporting-EAI | `reporting-eai` | `mvn spring-boot:run -Dspring-boot.run.profiles=local` | 8088 |
| Geodaten-EAI  | `geodata-eai`   | `mvn spring-boot:run`                                  | 8085 |
| Master-EAI    | `master-eai`    | `mvn spring-boot:run`                                  | 8086 |

Die passende Konfiguration für den lokalen Stack bringen die Anwendungen mit (`application-local.yml` bzw.
`.env.development`). In der IDE startet man die Spring-Boot-Anwendungen mit dem Profil `local`.

Wer nur die Infrastruktur ohne Anwendungen braucht, lässt `--profile app` weg:

```bash
podman compose up -d
```

### Tests und Formatierung

```bash
mvn verify          # Java: Build, Tests und Prüfung der Formatierung
mvn spotless:apply  # Java: Formatierung korrigieren
npm run test        # Frontend: Tests
npm run lint        # Frontend und Doku: Formatierung prüfen, so wie die Prüfung bei Pull Requests
npm run fix         # Frontend und Doku: Formatierung korrigieren
```

Java wird wie in den refarch-templates mit Spotless formatiert (früher Prettier; gewechselt, um näher an der
Referenzarchitektur zu sein). Frontend und Doku nutzen weiterhin Prettier.

Die Java-Tests starten Datenbanken mit [Testcontainers](https://testcontainers.com/) und brauchen dafür Podman oder
Docker. Mit Podman muss Testcontainers den Podman-Socket finden, siehe unten.

### Selbst gebaute Images ausprobieren

```bash
cd backend
mvn clean package -DskipTests
podman build -t ghcr.io/it-at-m/isi/backend:local .
cd ../stack
ISI_IMAGE_TAG=local podman compose --profile app up -d
```

Beim Frontend statt Maven `npm run build`. Alle Images, die nicht lokal gebaut sind, müssen dann ebenfalls mit dem Tag
`local` vorliegen, oder man baut nur die eine Anwendung und startet die anderen weiter mit `dev`.

### Die Schnittstelle direkt aufrufen

Für Tests mit curl, Postman oder der Swagger-Oberfläche holt man sich ein Token von Keycloak und ruft das Backend direkt
auf Port 8089 auf:

```bash
TOKEN=$(curl -s -X POST http://keycloak:8100/auth/realms/ISI/protocol/openid-connect/token \
  -d grant_type=password -d client_id=isi -d client_secret=isi-local-secret \
  -d username=admin -d password=test -d scope=openid | jq -r .access_token)

curl -H "Authorization: Bearer $TOKEN" http://localhost:8089/lookup-lists
```

## Externe Dienste

Adressdienst, Geodatendienst, die Fachebenen der Karte und Metabase gehören der Stadt und sind nicht Teil des Stacks.
ISI läuft ohne sie, nur die Adresssuche, die Verortung auf der Karte und die Berichte fehlen. Wer eigene Dienste hat,
trägt die Adressen in `stack/.env` ein. Was genau fehlt und welche Schnittstellen eigene Dienste haben müssen, steht
unter [Externe Dienste](/externe-dienste).

## Wenn etwas nicht klappt

**Nach der Anmeldung erscheint „Server nicht gefunden“ für `keycloak`.** Der hosts-Eintrag fehlt oder wurde nicht
gespeichert. Nach dem Eintragen den Browser neu starten.

**Das Hochladen von Dokumenten schlägt fehl.** Auch hier fehlt meist der hosts-Eintrag, diesmal für `s3`.

**Ein Dienst startet nicht, weil ein Port belegt ist.** Eine andere Anwendung nutzt den Port, oft eine lokal gestartete
ISI-Anwendung oder eine zweite Datenbank. Welche Ports ISI braucht, steht oben und in der README des Stacks.

**`podman compose ps` zeigt einen Dienst als `unhealthy` oder ständig neu startend.** Die Ursache steht im Log, z. B.
`podman compose logs backend`. Beim ersten Start ist das Backend oft nur noch nicht fertig, es wartet auf Datenbank,
Elasticsearch und Keycloak.

**Das Gateway erreicht die Anwendungen nicht (Fehler 502 oder 504).** Mit älteren Podman-Versionen funktioniert der
Name `host.docker.internal` nicht. In `stack/docker-compose.yml` beim Dienst `refarch-gateway` in den Routen
`host.containers.internal` eintragen.

**Änderungen an Benutzern oder Rollen in `keycloak/ISI-realm.json` wirken nicht.** Keycloak liest die Datei nur beim
allerersten Start. Danach gilt der Stand im Volume. Zurücksetzen mit `podman compose down` und
`podman volume rm isi_keycloak_data`.

**Die Java-Tests finden keine Container-Umgebung (mit Podman).** Testcontainers erwartet die Docker-Schnittstelle.
Unter Linux und macOS `DOCKER_HOST` auf den Podman-Socket setzen (`podman machine inspect` bzw.
`podman info` zeigt den Pfad), unter Windows stellt Podman Desktop die Pipe `docker_engine` bereit. Bei Problemen mit
dem Aufräum-Container hilft `TESTCONTAINERS_RYUK_DISABLED=true`.

**Die Frontend-Tests brechen unter Windows mit „reading config“ ab.** Die Tests aus einem Pfad mit großem
Laufwerksbuchstaben starten (`C:\…` statt `c:\…`), z. B. in einer neuen PowerShell oder mit `cd C:\…\frontend`.
