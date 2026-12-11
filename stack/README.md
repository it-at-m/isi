<div id="top"></div>

<!-- PROJECT LOGO -->
<br />
<div align="center">
  <a href="https://github.com/it-at-m/isi">
    <img src="/images/logo.png" alt="Logo" height="200">
  </a>

<h3 align="center">Informationssystem für soziale Infrastrukturplanung (ISI)</h3>

  <p align="center">
    <i>Lokale Umgebung für Entwicklung und Test</i>
    <br /><a href="https://github.com/it-at-m/isi/issues">Fehler melden</a>
    ·
    <a href="https://github.com/it-at-m/isi/issues">Anforderung einstellen</a>
  </p>
</div>

## Über das Projekt

Der Stack startet mit Podman Compose (oder Docker Compose) alles, was ISI lokal braucht: Keycloak mit Testbenutzern,
Datenbanken, Elasticsearch, S3, Mailserver, das Refarch-Gateway und auf Wunsch alle ISI-Anwendungen als Images.
Er ersetzt die Dienste der Stadt, die von außen nicht erreichbar sind. Nicht enthalten sind der Geodatendienst und der
Adressdienst, siehe [geodata-eai](/geodata-eai) und [master-eai](/master-eai).

<p align="right">(<a href="#top">nach oben</a>)</p>

### Verwendete Technologien

- Podman Compose / Docker Compose
- Keycloak 26 mit dem Authority-Mapper der LHM
- PostgreSQL 15 (Backend mit PostGIS, Reporting) wie in Produktion
- Elasticsearch 8
- SeaweedFS (S3), Mailpit, WireMock
- [Refarch-Gateway](https://github.com/it-at-m/refarch) und Appswitcher

<p align="right">(<a href="#top">nach oben</a>)</p>

## Erste Schritte

### Einmalig: hosts-Eintrag

Browser, Container und lokal gestartete Anwendungen müssen Keycloak und S3 unter **derselben Adresse** erreichen,
sonst passt der Issuer im Token bzw. die Signatur der Download-Links nicht. Deshalb einmalig in die hosts-Datei eintragen:

```text
127.0.0.1 keycloak s3
```

- Windows: `C:\Windows\System32\drivers\etc\hosts` (Editor als Administrator öffnen)
- Linux/macOS: `/etc/hosts`

### Alles aus Images starten

```bash
podman compose --profile app up -d     # mit Docker: docker compose --profile app up -d
```

Beim ersten Start dauert es einige Minuten, bis alle Images geladen und die Anwendungen bereit sind.
Danach ISI unter <http://localhost:12345> öffnen und mit einem Testbenutzer anmelden, z. B. `admin` / `test`.

Welcher Stand gestartet wird, steht in [.env](.env): `ISI_IMAGE_TAG=dev` ist der letzte Stand von `main`,
Releases haben die Version als Tag (z. B. `1.2.3`, je Anwendung). Selbst gebaute Images (`podman build -t ghcr.io/it-at-m/isi/<anwendung>:local`)
startet `ISI_IMAGE_TAG=local podman compose --profile app up -d`.

### Nur die Infrastruktur starten

```bash
podman compose up -d
```

Die Anwendungen startet man dann selbst aus der IDE bzw. mit `npm run dev`, wie in den READMEs der Anwendungen beschrieben.

### Mischen

Das Gateway leitet immer an die Ports am Rechner weiter (`host.docker.internal`). Container und lokal gestartete
Anwendungen lassen sich deshalb beliebig kombinieren. Um z. B. am Backend zu arbeiten:

```bash
podman compose --profile app up -d
podman compose stop backend              # Port 8089 freigeben
cd ../backend && ./runLocal.sh           # Backend aus dem Quelltext auf 8089
```

### Stoppen und zurücksetzen

```bash
podman compose --profile app down        # stoppen, Daten bleiben erhalten
podman compose --profile app down -v     # stoppen und alle Daten löschen (Datenbanken, S3, Keycloak)
```

<p align="right">(<a href="#top">nach oben</a>)</p>

## Dienste

| Port  | Dienst                       | Zugang                                                             |
| ----- | ---------------------------- | ------------------------------------------------------------------ |
| 12345 | Gateway, ISI im Browser      | Testbenutzer, siehe unten                                          |
| 8081  | frontend                     | über das Gateway                                                   |
| 8089  | backend                      | über das Gateway, `/api/isi-backend-service/...`                   |
| 8088  | reporting-eai                | über das Gateway, `/api/isi-reporting-eai/...`                     |
| 8085  | geodata-eai                  | über das Gateway, `/api/isi-geodata-eai/...`                       |
| 8086  | master-eai                   | über das Gateway, `/api/isi-master-eai/...`                        |
| 8100  | Keycloak                     | Admin-Konsole <http://keycloak:8100/auth/admin>, `admin` / `admin` |
| 5432  | PostgreSQL Backend (PostGIS) | `isidbuser` / `isidbuser`, Datenbank `postgres_backend`            |
| 5431  | PostgreSQL Reporting         | `isidbuser` / `isidbuser`, Datenbank `postgres_reporting`          |
| 9200  | Elasticsearch                | ohne Anmeldung                                                     |
| 8333  | S3 (SeaweedFS)               | `isilocal` / `isilocal-secret`, Bucket `isi-local`                 |
| 8025  | Mailpit                      | <http://localhost:8025>, zeigt alle Mails des Backends             |
| 8087  | Pentaho-Stub (WireMock)      | bestätigt jeden ETL-Job der Reporting-EAI                          |
| 5050  | pgAdmin                      | <http://localhost:5050>, beide Datenbanken sind eingerichtet       |
| 8084  | Appswitcher                  | Links zu den Werkzeugen                                            |

Alle Zugangsdaten gelten nur für diese lokale Umgebung.

## Datenbanken und Backups

| Service              | Port | Image                    | Produktion                    |
| -------------------- | ---- | ------------------------ | ----------------------------- |
| `postgres_backend`   | 5432 | `postgis/postgis:15-3.4` | PostgreSQL 15, PostGIS 3.2.10 |
| `postgres_reporting` | 5431 | `postgres:15.20-alpine`  | PostgreSQL 15                 |

- **PostgreSQL 15 beibehalten**, das ist die Hauptversion der Produktion. Bestehende Volumes lassen sich außerdem nicht
  mit einer anderen Hauptversion starten.
- **Reporting von 17 auf 15 umgestellt:** Ein vorhandenes Volume mit Daten von PostgreSQL 17 startet mit 15 nicht
  (`database files are incompatible with server`). Einmalig das Volume löschen und die Daten neu einspielen:

  ```powershell
  podman compose rm -sf postgres_reporting
  podman volume rm isi_postgres_reporting_data
  podman compose up -d postgres_reporting
  ```

- **PostGIS ist lokal neuer als in Produktion:** Ein offizielles Image `postgis/postgis:15-3.2` gibt es nicht, `15-3.4`
  ist die nächstliegende Version. Keine PostGIS-Funktionen verwenden, die es erst ab 3.3 gibt, und das Image nicht ohne
  Abwägung weiter anheben.
- pgAdmin läuft auf <http://localhost:5050> und ist mit beiden Datenbanken vorkonfiguriert.

### Backup einspielen: „unsupported version (1.16) in file header“

Backups von `pg_dump` 17.6 oder neuer (auch 18) haben das Archivformat 1.16. Das kann `pg_restore` 15 in keiner Version
lesen. Ein neueres `pg_restore` spielt dagegen problemlos in eine ältere Datenbank ein.

Deshalb verwendet pgAdmin für PostgreSQL-15-Server die Programme von Version 18 (`PGADMIN_CONFIG_DEFAULT_BINARY_PATHS`,
Eintrag `'pg-15': '/usr/local/pgsql-18'`). Die Variable ersetzt die komplette Standardtabelle des Images, deshalb stehen
alle Versionen darin.

- Backups am besten **über pgAdmin** einspielen. Das gilt für beide Datenbanken.
- Die Einstellung wird nur beim Erstellen des Containers übernommen. Nach Änderungen:
  `podman compose up -d --force-recreate pg-admin`.
- Ohne pgAdmin: `pg_restore` 18 aus dem pgAdmin-Image verwenden (`/usr/local/pgsql-18/pg_restore`), nicht das
  `pg_restore` in den Containern `postgres_backend` oder `postgres_reporting`.
- Die Meldung `unrecognized configuration parameter "transaction_timeout"` beim Einspielen ist harmlos (Einstellung, die
  es erst ab PostgreSQL 17 gibt). Die Daten werden trotzdem eingespielt.

## Testbenutzer

Passwort für alle: `test`

| Benutzer                       | Rolle                        |
| ------------------------------ | ---------------------------- |
| `admin`                        | admin                        |
| `anwender`                     | anwender                     |
| `abfrageerstellung`            | abfrageerstellung            |
| `sachbearbeitung`              | sachbearbeitung              |
| `bedarfsmeldung`               | bedarfsmeldung               |
| `bedarfsmeldung-kita`          | bedarfsmeldung_kita          |
| `bedarfsmeldung-schule`        | bedarfsmeldung_schule        |
| `flaechenbedarfsmeldung`       | flaechenbedarfsmeldung       |
| `bedarfsmeldung-sozialplanung` | bedarfsmeldung_sozialplanung |

Der Benutzer `admin` im Realm `ISI` ist ein anderer als der Administrator der Keycloak-Admin-Konsole
(Realm `master`, `admin` / `admin`).

### Aufbau des Realms

| Element                                          | Inhalt                                                                                                                                                                                        |
| ------------------------------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Client `isi`                                     | vertraulich, Secret `isi-local-secret`. Login über das Gateway, Direct Access Grants (Tokens per Passwort, z. B. für Postman), Service-Account mit Rolle `admin` für Server-zu-Server-Aufrufe |
| Reiter „Authorization“ des Clients `isi`         | Rechte (Resources, Policies, Permissions) wie im Keycloak der Stadt                                                                                                                           |
| Client-Scope `lhm-core`                          | Claims `username`, `surname`, `givenname`, `department` (fest `LHM-LOKAL`), `resource_access.isi.roles` und `authorities` in der UserInfo                                                     |
| Plugin `keycloak/plugins/authority-mapper-*.jar` | schreibt die erlaubten Resources als Claim `authorities` (`de.muenchen.keycloak:authority-mapper` aus [refarch-templates](https://github.com/it-at-m/refarch-templates))                      |

Der Realm wird beim ersten Start aus `keycloak/ISI-realm.json` importiert. Änderungen aus der Admin-Konsole bleiben im
Volume `keycloak_data`. Um wieder mit der Datei zu starten: `podman compose down` und `podman volume rm isi_keycloak_data`.

<p align="right">(<a href="#top">nach oben</a>)</p>

## Konfiguration

| Datei / Ordner                                            | Inhalt                                                                               |
| --------------------------------------------------------- | ------------------------------------------------------------------------------------ |
| `docker-compose.yml`                                      | alle Dienste                                                                         |
| `.env`                                                    | Image-Quelle und -Stand, URLs von Geodaten- und Adressdienst                         |
| `app-config/<anwendung>/application-stack.yml`            | Profil `stack` der Anwendungen im Container                                          |
| `stammdaten/csv`                                          | Beispiel-Orientierungswerte, die das Backend beim Start importiert                   |
| `stammdaten/sql/*.sql`                                    | Stammdaten (Fördermixe, Umlegung Förderarten, idealtypische Bauraten, Versorgungsquoten), spielt `stammdaten-init` bei jedem Start ein |
| `certs/`                                                  | CA-Zertifikate der Stadt für HTTPS-Aufrufe (nicht im Repo), daraus baut `truststore-init` den Truststore |
| `app-config/logback-stack.xml`                            | Logging von Backend und EAIs (Level, Konsole und Dateien in `logs/`)                 |
| `keycloak/`                                               | Realm, Plugin und Werkzeuge                                                          |
| `pentaho-stub/`, `s3/`, `pgadmin/`, `appswitcher-server/` | Konfiguration der jeweiligen Dienste                                                 |

Alle Stammdaten sind plausible Beispielwerte, keine fachlich gültigen Planungsgrundlagen.

### Logs

Backend, Reporting-, Geodata- und Master-EAI loggen nach `app-config/logback-stack.xml`: eigener Code (`de.muenchen.isi`)
mit DEBUG, ausgehende HTTP-Aufrufe mit URL und Status, sonst INFO.

- Live: `podman compose logs -f backend geodata-eai master-eai reporting-eai`
- Dateien: `logs/isi-backend.log`, `logs/isi-geodata-eai.log`, `logs/isi-master-eai.log`, `logs/isi-reporting-eai.log`
  (eine Datei pro Tag, 7 Tage aufbewahrt, der Ordner ist in `.gitignore`)

Level ändern: `app-config/logback-stack.xml` anpassen und `podman compose restart <dienst>`.

### Geodaten- und Adressdienst

Ohne diese Dienste starten alle Anwendungen, nur Geodaten-Abfragen und Adresssuche liefern Fehler. Wer einen Dienst
mit passender Schnittstelle hat, trägt die URL in `.env` ein (`ISI_GEODATA_FEATURE_SERVER_URI`, `ISI_MASTER_URL`)
und startet die EAI neu (`podman compose --profile app up -d`). Die Anforderungen stehen in den READMEs von
[geodata-eai](/geodata-eai) und [master-eai](/master-eai).

Die Dienste der Stadt (z. B. `gsp-test.muenchen.de`, `address-service-test.muenchen.de`) haben Zertifikate der
städtischen CA, die Java nicht kennt. Ohne sie scheitert jeder Aufruf mit `PKIX path building failed`. Deshalb:

1. Root- und Zwischenzertifikat der Stadt als `*.crt`, `*.cer` oder `*.pem` nach `certs/` legen (der Ordner ist bis
   auf das Skript in `.gitignore`).
2. `podman compose --profile app up -d` – der Dienst `truststore-init` baut daraus bei jedem Start
   `/truststore/cacerts` (JDK-Zertifikate plus die aus `certs/`), alle Anwendungen nutzen ihn über `JAVA_TOOL_OPTIONS`.

Im Log von `truststore-init` steht, welche Zertifikate übernommen wurden.

<p align="right">(<a href="#top">nach oben</a>)</p>

## Werkzeuge (`keycloak/tools`)

| Skript                                                                | Zweck                                                                                        |
| --------------------------------------------------------------------- | -------------------------------------------------------------------------------------------- |
| `login_flow.py <benutzer>`                                            | spielt einen Browser-Login über das Gateway durch und liest danach `/api/sso/userinfo`       |
| `verify.py <keycloak-export.json>`                                    | prüft für jeden Testbenutzer Issuer, Rolle, Authorities und Claims                           |
| `build_realm.py <keycloak-url> <keycloak-export.json> <ausgabe.json>` | baut den Realm auf einem frischen Keycloak per Admin-API auf und exportiert `ISI-realm.json` |

`verify.py` und `build_realm.py` brauchen den Autorisierungs-Export des Keycloaks der Stadt. Sie sind für Maintainer
gedacht, die den Realm nach Änderungen an Rollen oder Rechten neu erzeugen.

## Hinweise für Podman

- `podman compose` oder `podman-compose` verwenden. Profile (`--profile app`) und `depends_on` mit Bedingungen
  unterstützen aktuelle Versionen. Das Gateway hat zusätzlich `restart: on-failure`.
- Rootless Podman unter Linux mit SELinux: an die Bind-Mounts ein `,Z` anhängen (z. B. `:ro,Z`).
- Erreicht das Gateway die Anwendungen nicht, in den Routen `host.containers.internal` statt `host.docker.internal` verwenden.
- Das Keycloak-Image enthält kein `curl`. Der Health-Check nutzt deshalb Bash (`/dev/tcp`).

<p align="right">(<a href="#top">nach oben</a>)</p>

## Lizenzierung

Die Distribution erfolgt unter der MIT License. Mehr dazu in der Datei [LICENSE](/LICENSE).

## Kontakt

it@m - opensource@muenchen.de

<p align="right">(<a href="#top">nach oben</a>)</p>
