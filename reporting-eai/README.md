<div id="top"></div>

<!-- PROJECT LOGO -->
<br />
<div align="center">
  <a href="https://github.com/it-at-m/isi">
    <img src="/images/logo.png" alt="Logo" height="200">
  </a>

<h3 align="center">Informationssystem für soziale Infrastrukturplanung (ISI)</h3>

  <p align="center">
    <i>EAI für das Reporting der ISI-Anwendung</i>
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

Diese EAI nimmt vom Backend die Daten für das Reporting entgegen, speichert sie in einer eigenen Datenbank und stößt die ETL-Jobs in Pentaho an. Die Auswertungen selbst laufen in Metabase.

Das Projekt ist Teil des [ISI-Monorepos](/README.md). Wie alle Teile zusammenspielen und wie man ISI lokal startet,
steht dort.

<p align="right">(<a href="#top">nach oben</a>)</p>

### Verwendete Technologien

- Java 21, Spring Boot 4
- Spring Data JPA und Flyway mit PostgreSQL
- MapStruct
- Pentaho Carte (REST-Aufruf der Jobs)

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
podman build -t ghcr.io/it-at-m/isi/reporting-eai:local .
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
