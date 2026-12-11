# backend

## Über das Projekt

Dieses Projekt implementiert die API der ISI-Anwendung: Abfragen, Bauvorhaben, Infrastruktureinrichtungen, Stammdaten, Suche und Dateiablage.

Das Projekt ist Teil des [ISI-Monorepos](/README.md). Wie alle Teile zusammenspielen und wie man ISI lokal startet,
steht dort.

### Verwendete Technologien

- Java 21, Spring Boot 4
- Spring Data JPA und Flyway mit PostgreSQL/PostGIS
- Hibernate Search mit Elasticsearch
- GeoTools
- S3-Dateiablage über die [refarch S3 Integration](https://github.com/it-at-m/refarch/tree/main/refarch-integrations/refarch-s3-integration)

## Erste Schritte

### Voraussetzungen

- JDK 21 und Maven 3.9
- Podman (oder Docker) mit Compose
- die lokale Umgebung aus [stack](/stack) läuft (`podman compose up -d` im Ordner `stack`)
- in der hosts-Datei: `127.0.0.1 keycloak s3`

### Starten

Läuft `backend` schon als Container (`podman compose --profile app up`), zuerst den Container stoppen,
damit der Port 8089 frei ist:

```
cd stack
podman compose stop backend
```

Dann im Ordner `backend`:

```
./runLocal.sh          # bzw. runLocal.bat, Profil local
```

Die Anwendung läuft auf <http://localhost:8089>, Health-Check unter <http://localhost:8089/actuator/health>.
Über das Gateway ist sie unter `http://localhost:12345/api/isi-backend-service/...` erreichbar.

Die Konfiguration für den Stack steht in `src/main/resources/application-local.yml`. Ohne Login startet
`./runLocalNoSecurity.sh` (Profil `local,no-security`).

#### Stammdaten

Beim Start liest das Backend die SoBoN- und städtebaulichen Orientierungswerte als CSV aus dem Klassenpfad
(`stammdaten.csv-locations` in `application.yml`). Die echten Dateien sind nicht im Repository. Für die lokale
Entwicklung gibt es Beispieldateien in [stack/stammdaten](/stack/stammdaten), die der Container-Stack automatisch einbindet.

#### Abhängige Dienste

| Dienst                 | Zweck                  | Lokal                                                  |
| ---------------------- | ---------------------- | ------------------------------------------------------ |
| PostgreSQL mit PostGIS | Datenhaltung           | `postgres_backend` im Stack                            |
| Elasticsearch          | Volltextsuche          | `elasticsearch` im Stack                               |
| S3                     | Dokumente              | `s3` (SeaweedFS) im Stack                              |
| SMTP                   | Benachrichtigungen     | `mailpit` im Stack, Oberfläche <http://localhost:8025> |
| reporting-eai          | Übergabe ans Reporting | Container oder lokal auf 8088                          |
| Metabase               | Links zu Reports       | nicht im Stack, die Links zeigen ins Leere             |
