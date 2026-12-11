# reporting-eai

## Über das Projekt

Diese EAI nimmt vom Backend die Daten für das Reporting entgegen, speichert sie in einer eigenen Datenbank und stößt die ETL-Jobs in Pentaho an. Die Auswertungen selbst laufen in Metabase.

Das Projekt ist Teil des [ISI-Monorepos](/README.md). Wie alle Teile zusammenspielen und wie man ISI lokal startet,
steht dort.

### Verwendete Technologien

- Java 21, Spring Boot 4
- Spring Data JPA und Flyway mit PostgreSQL
- MapStruct
- Pentaho Carte (REST-Aufruf der Jobs)

## Erste Schritte

### Voraussetzungen

- JDK 21 und Maven 3.9
- Podman (oder Docker) mit Compose
- die lokale Umgebung aus [stack](/stack) läuft (`podman compose up -d` im Ordner `stack`)
- in der hosts-Datei: `127.0.0.1 keycloak s3`

### Starten

Läuft `reporting-eai` schon als Container (`podman compose --profile app up`), zuerst den Container stoppen,
damit der Port 8088 frei ist:

```
cd stack
podman compose stop reporting-eai
```

Dann im Ordner `reporting-eai`:

```
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

Die Anwendung läuft auf <http://localhost:8088>, Health-Check unter <http://localhost:8088/actuator/health>.
Über das Gateway ist sie unter `http://localhost:12345/api/isi-reporting-eai/...` erreichbar.

Das Profil `local` (`src/main/resources/application-local.yml`) nutzt die Datenbank `postgres_reporting` (Port 5431)
und den Keycloak aus dem Stack.

#### Pentaho

Die Jobs aus [pentaho](/pentaho) startet die EAI über den Carte-Server:
`GET <isi.pentaho.url>/kettle/executeJob/?job=<isi.pentaho.job.home>/<Job>` (Job-Parameter als weitere Query-Parameter) mit Basic Auth
(`isi.pentaho.user`, `isi.pentaho.password`). Im Stack ersetzt ein WireMock-Stub (`pentaho-stub`, Port 8087)
den Carte-Server und meldet jeden Job als erfolgreich. Echte Auswertungen brauchen einen Carte-Server mit den Jobs,
siehe [pentaho](/pentaho).
