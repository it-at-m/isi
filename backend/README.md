<div id="top"></div>

<!-- PROJECT LOGO -->
<br />
<div align="center">
  <a href="https://github.com/it-at-m/isi">
    <img src="/images/logo.png" alt="Logo" height="200">
  </a>

<h3 align="center">Informationssystem für soziale Infrastrukturplanung (ISI)</h3>

  <p align="center">
    <i>Backend Implementierung für die ISI-Anwendung</i>
    <br /><a href="https://github.com/it-at-m/isi/issues">Fehler melden</a>
    ·
    <a href="https://github.com/it-at-m/isi/issues">Anforderung einstellen</a>
  </p>
</div>

<!-- ABOUT THE PROJECT -->

## Über das Projekt

Das **Informationssystem für soziale Infrastrukturplanung (ISI)** ist eine integrierte Lösung
für das Referat für Stadtplanung und Bauordnung der Landeshauptstadt München, die die
kommunale Pflichtaufgabe zur Planung einer bedarfs- und zeitgerechten Versorgung mit
**Kindertagesbetreuungs- und Grundschulplätzen** unterstützt und bestehende Planungsinstrumente ablöst.

Dieses Projekt implementiert die API der ISI-Anwendung: Abfragen, Bauvorhaben, Infrastruktureinrichtungen, Stammdaten, Suche und Dateiablage.

Das Projekt ist Teil des [ISI-Monorepos](/README.md). Wie alle Teile zusammenspielen und wie man ISI lokal startet,
steht dort.

<p align="right">(<a href="#top">nach oben</a>)</p>

### Verwendete Technologien

- Java 21, Spring Boot 4
- Spring Data JPA und Flyway mit PostgreSQL/PostGIS
- Hibernate Search mit Elasticsearch
- GeoTools
- S3-Dateiablage über die [refarch S3 Integration](https://github.com/it-at-m/refarch/tree/main/refarch-integrations/refarch-s3-integration)

<p align="right">(<a href="#top">nach oben</a>)</p>

<!-- ROADMAP -->

## Roadmap

<br />
<div align="center">
    <img src="/images/roadmap.png" alt="Roadmap">

  <p align="center">
    <i>ISI Roadmap</i>
  </p>
  <br/>
</div>

Siehe auch unter [open issues](https://github.com/it-at-m/isi/issues) die Liste der vorgeschlagenen Verbesserungen (und bekannten Fehler).

<p align="right">(<a href="#top">nach oben</a>)</p>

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

### Projekt builden

```
mvn clean package
```

### Test Suite ausführen

```
mvn verify
```

### Codeformatierung mit Spotless

Formatiert wird wie in den [refarch-templates](https://github.com/it-at-m/refarch-templates) mit
[Spotless](https://github.com/diffplug/spotless) und dem Eclipse-Format der Stadt
([itm-java-codeformat](https://github.com/it-at-m/itm-java-codeformat)). Früher lief das über Prettier; wir haben auf
Spotless gewechselt, um näher an der Referenzarchitektur zu sein. Der Maven-Build prüft die Formatierung
(`mvn verify` schlägt bei Abweichungen fehl), Node.js wird dafür nicht gebraucht.

```
mvn spotless:check   # prüfen (läuft auch in mvn verify und in der CI)
mvn spotless:apply   # formatieren
```

### Image bauen

```
mvn clean package -DskipTests
podman build -t ghcr.io/it-at-m/isi/backend:local .
```

Im Stack mit `ISI_IMAGE_TAG=local podman compose --profile app up -d` verwenden.

<p align="right">(<a href="#top">nach oben</a>)</p>

## Dokumentation

Die Dokumentation befindet sich unter <a href="https://isi.oss.muenchen.de/">isi.oss.muenchen.de</a>,
der Quelltext dazu im Ordner [docs](/docs).

<p align="right">(<a href="#top">nach oben</a>)</p>

<!-- CONTRIBUTING -->

## Beiträge

Beiträge sind es, die die Open Source Community so wertvoll machen - zum Lernen und Erstellen sowie zur Inspiration.
Beiträge sind **sehr willkommen**:

Um Verbesserungsvorschläge einzureichen, öffne bitte ein _Issue_ mit dem _Tag_ "enhancement", erstelle einen _Fork_ des Repos und
erzeuge einen _Pull Request_. Es ist natürlich auch möglich, nur ein Issue mit dem _Tag_ "enhancement" zu öffnen.

Vielen Dank, dass du diesem Projekt einen _Star_ vergibst!

1. Öffne ein **Issue** mit dem Tag "enhancement"
2. Erstelle einen **Fork** des Projekts
3. Erzeuge deinen eigenen **Feature Branch** (`git checkout -b feature/AmazingFeature`)
4. **Commit** deine Änderungen (`git commit -m 'Add some AmazingFeature'`)
5. **Push** in den Feature Branch (`git push origin feature/AmazingFeature`)
6. Erstelle einen **Pull Request**

Mehr dazu in der Datei [CODE_OF_CONDUCT](/CODE_OF_CONDUCT.md).

<p align="right">(<a href="#top">nach oben</a>)</p>

<!-- LICENSE -->

## Lizenzierung

Die Distribution erfolgt unter der MIT License. Mehr dazu in der Datei [LICENSE](/LICENSE).

<p align="right">(<a href="#top">nach oben</a>)</p>

<!-- CONTACT -->

## Kontakt

it@m - opensource@muenchen.de

<p align="right">(<a href="#top">nach oben</a>)</p>
