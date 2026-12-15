<!-- General project links -->

[open-issues]: https://github.com/it-at-m/isi/issues
[new-issue]: https://github.com/it-at-m/isi/issues/new/choose
[documentation]: https://isi.oss.muenchen.de/
[itm-opensource]: https://opensource.muenchen.de/
[license]: LICENSE
[code-of-conduct]: ./CODE_OF_CONDUCT.md

<!-- Shields.io links -->

[documentation-shield]: https://img.shields.io/badge/documentation-blue?style=for-the-badge
[new-issue-shield]: https://img.shields.io/badge/new%20issue-blue?style=for-the-badge
[made-with-love-shield]: https://img.shields.io/badge/made%20with%20%E2%9D%A4%20by-it%40M-yellow?style=for-the-badge
[license-shield]: https://img.shields.io/github/license/it-at-m/isi?style=for-the-badge

<div id="top"></div>

<br />
<div align="center">
  <a href="https://github.com/it-at-m/isi">
    <img src="/images/logo.png" alt="Logo" height="200">
  </a>

<h3 align="center">Informationssystem für soziale Infrastrukturplanung (ISI)</h3>

  <p align="center">
    <i>Monorepo mit allen Anwendungen, der lokalen Umgebung und der Dokumentation</i>
  </p>

[![Documentation][documentation-shield]][documentation]
[![New issue][new-issue-shield]][new-issue]
[![Made with love by it@M][made-with-love-shield]][itm-opensource]
[![GitHub license][license-shield]][license]

</div>

<details>
  <summary>Inhalt</summary>

1. [Über das Projekt](#über-das-projekt)
2. [Aufbau des Repositorys](#aufbau-des-repositorys)
3. [Schnellstart: ISI aus Images starten](#schnellstart-isi-aus-images-starten)
4. [Entwickeln](#entwickeln)
5. [Externe Dienste](#externe-dienste)
6. [Konfiguration](#konfiguration)
7. [Build, Images und Releases](#build-images-und-releases)
8. [Dokumentation](#dokumentation)
9. [Beiträge](#beiträge)
10. [Lizenzierung](#lizenzierung)
11. [Kontakt](#kontakt)

</details>

## Über das Projekt

Das **Informationssystem für soziale Infrastrukturplanung (ISI)** ist eine integrierte Lösung
für das Referat für Stadtplanung und Bauordnung der Landeshauptstadt München, die die
kommunale Pflichtaufgabe zur Planung einer bedarfs- und zeitgerechten Versorgung mit
**Kindertagesbetreuungs- und Grundschulplätzen** unterstützt und bestehende Planungsinstrumente ablöst.

Dieses Repository enthält alle Teile von ISI. Es ist wie die [RefArch-Templates](https://github.com/it-at-m/refarch-templates)
von it@M aufgebaut: ein Ordner je Anwendung, die lokale Umgebung in `stack`, die Dokumentation in `docs` und die
Workflows aus [lhm_actions](https://github.com/it-at-m/lhm_actions).

<div align="center">
    <img src="/images/roadmap.png" alt="Roadmap">
  <p align="center"><i>ISI Roadmap</i></p>
</div>

<p align="right">(<a href="#top">nach oben</a>)</p>

## Aufbau des Repositorys

| Ordner                         | Inhalt                                                                               | Technologie                |
| ------------------------------ | ------------------------------------------------------------------------------------ | -------------------------- |
| [frontend](frontend)           | Oberfläche                                                                           | Vue 3, TypeScript, Vuetify |
| [backend](backend)             | API: Abfragen, Bauvorhaben, Infrastruktureinrichtungen, Stammdaten, Suche, Dokumente | Java 21, Spring Boot       |
| [geodata-eai](geodata-eai)     | Geodaten zu Punkten und Flächen aus einem ArcGIS-FeatureServer                       | Java 21, Spring Boot       |
| [master-eai](master-eai)       | Adresssuche über einen Adressdienst                                                  | Java 21, Spring Boot       |
| [reporting-eai](reporting-eai) | Datenübergabe ans Reporting, Start der ETL-Jobs                                      | Java 21, Spring Boot       |
| [pentaho](pentaho)             | ETL-Jobs für das Reporting                                                           | Pentaho Data Integration   |
| [stack](stack)                 | lokale Umgebung: Keycloak, Datenbanken, S3, Gateway, alle Anwendungen                | Podman / Docker Compose    |
| [loadtest](loadtest)           | Lasttest für Backend und Reporting-EAI                                               | k6                         |
| [docs](docs)                   | Dokumentation, veröffentlicht unter <https://isi.oss.muenchen.de>                    | VitePress                  |

So hängen die Teile zusammen:

```
Browser ──► Refarch-Gateway :12345 ──► frontend :8081
               │  Login über Keycloak
               ├──► backend :8089 ──► PostgreSQL/PostGIS, Elasticsearch, S3, SMTP
               │        └──► reporting-eai :8088 ──► PostgreSQL ──► Pentaho (Carte) ──► Metabase
               ├──► geodata-eai :8085 ──► ArcGIS-FeatureServer      (extern)
               └──► master-eai :8086  ──► Adressdienst              (extern)
```

<p align="right">(<a href="#top">nach oben</a>)</p>

## Schnellstart: ISI aus Images starten

Voraussetzungen: Podman (oder Docker) mit Compose, rund 8 GB freier Arbeitsspeicher.

1. Einmalig in die hosts-Datei eintragen (Windows: `C:\Windows\System32\drivers\etc\hosts`, Linux/macOS: `/etc/hosts`):

   ```text
   127.0.0.1 keycloak s3
   ```

2. Alles starten:

   ```bash
   git clone https://github.com/it-at-m/isi.git
   cd isi/stack
   podman compose --profile app up -d
   ```

3. <http://localhost:12345> öffnen und anmelden, z. B. mit `admin` / `test`. Weitere Testbenutzer je Rolle stehen in
   der [README des Stacks](stack/README.md#testbenutzer).

Die Images kommen aus der GitHub Container Registry (`ghcr.io/it-at-m/isi/<anwendung>`). Datenbanken, S3 und Keycloak
laufen lokal, Beispiel-Stammdaten werden beim ersten Start eingespielt. Mails landen in Mailpit (<http://localhost:8025>).

Stoppen mit `podman compose --profile app down`, alle Daten löschen mit `podman compose --profile app down -v`.
Mit Docker gelten dieselben Befehle mit `docker compose`.

<p align="right">(<a href="#top">nach oben</a>)</p>

## Entwickeln

### Werkzeuge

| Für                                       | Werkzeug             |
| ----------------------------------------- | -------------------- |
| Java-Anwendungen                          | JDK 21, Maven 3.9    |
| Frontend und Doku                         | Node.js 24, npm      |
| lokale Umgebung, Tests mit Testcontainers | Podman (oder Docker) |
| Lasttest                                  | Bash, Python 3       |

### Arbeitsweise

Der Stack läuft immer, die Anwendung, an der man arbeitet, startet man aus dem Quelltext. Das Gateway leitet an die
Ports am Rechner weiter, deshalb merkt es keinen Unterschied, ob eine Anwendung im Container oder in der IDE läuft.

```bash
cd stack
podman compose --profile app up -d       # alles starten
podman compose stop backend              # die Anwendung stoppen, an der man arbeitet
```

Dann die Anwendung lokal starten:

| Anwendung     | Start                                                  | Port |
| ------------- | ------------------------------------------------------ | ---- |
| frontend      | `npm install` und `npm run dev`                        | 8081 |
| backend       | `./runLocal.sh` bzw. `runLocal.bat` (Profil `local`)   | 8089 |
| reporting-eai | `mvn spring-boot:run -Dspring-boot.run.profiles=local` | 8088 |
| geodata-eai   | `mvn spring-boot:run`                                  | 8085 |
| master-eai    | `mvn spring-boot:run`                                  | 8086 |

Geöffnet wird ISI weiterhin über das Gateway unter <http://localhost:12345>. Wer nur die Infrastruktur ohne Anwendungen
will, startet den Stack ohne `--profile app`.

Wie man eine Anwendung startet und was sie braucht, steht in ihrer README. Build, Tests und Formatierung sind für
alle gleich:

```bash
mvn verify                # Java: Build, Tests und Formatierung prüfen (Testcontainers braucht Podman oder Docker)
mvn spotless:apply        # Java: Formatierung korrigieren (Spotless wie in den refarch-templates)
npm run lint              # Frontend und Doku: Formatierung prüfen wie in der CI
npm run fix               # Frontend und Doku: Formatierung korrigieren
```

Die Java-Anwendungen formatieren wie die [refarch-templates](https://github.com/it-at-m/refarch-templates) mit
[Spotless](https://github.com/diffplug/spotless) und dem Eclipse-Format der Stadt
([itm-java-codeformat](https://github.com/it-at-m/itm-java-codeformat)). Früher lief das über Prettier; wir haben auf
Spotless gewechselt, um näher an der Referenzarchitektur zu sein. `mvn verify` und die CI schlagen bei Abweichungen fehl,
Node.js wird dafür nicht gebraucht.

### Selbst gebaute Images im Stack

```bash
cd backend
mvn clean package -DskipTests
podman build -t ghcr.io/it-at-m/isi/backend:local .
cd ../stack
ISI_IMAGE_TAG=local podman compose --profile app up -d
```

Beim Frontend statt Maven `npm run build`. Alle Anwendungen bauen ohne Zugang zum Netz der Stadt, die Abhängigkeiten
kommen aus Maven Central, dem OSGeo-Repository (GeoTools) und npmjs.

<p align="right">(<a href="#top">nach oben</a>)</p>

## Externe Dienste

Zwei Dienste stellt die Stadt bereit, sie sind nicht Teil des Repositorys und nicht des Stacks:

| Dienst                                         | gebraucht von | ohne den Dienst                                                       | Anforderungen                                       |
| ---------------------------------------------- | ------------- | --------------------------------------------------------------------- | --------------------------------------------------- |
| ArcGIS-FeatureServer mit den Münchner Geodaten | geodata-eai   | Geodaten-Abfragen (Stadtbezirk, Flurstück, Sprengel …) liefern Fehler | [geodata-eai](geodata-eai/README.md#geodatendienst) |
| Adressdienst                                   | master-eai    | die Adresssuche liefert Fehler                                        | [master-eai](master-eai/README.md#adressdienst)     |

Alles andere startet und lässt sich bedienen. Wer einen passenden Dienst hat, trägt die URL in
[stack/.env](stack/.env) ein. Die Karte lädt die Hintergrundkarte direkt vom öffentlichen `geoportal.muenchen.de`.
Die Fachebenen kommen von `gsp.muenchen.de` und sind nur im Netz der Stadt sichtbar. Was ohne die Dienste genau fehlt,
steht in der Doku unter [Externe Dienste](https://isi.oss.muenchen.de/externe-dienste).

Ebenfalls nicht im Stack: Metabase für die Auswertungen. Statt Pentaho läuft ein Stub, der jeden ETL-Job bestätigt.

<p align="right">(<a href="#top">nach oben</a>)</p>

## Konfiguration

| Wo                                                     | Was                                                                 |
| ------------------------------------------------------ | ------------------------------------------------------------------- |
| `<anwendung>/src/main/resources/application.yml`       | Standardwerte                                                       |
| `<anwendung>/src/main/resources/application-local.yml` | Profil `local` für den Start aus der IDE gegen den Stack            |
| `stack/app-config/<anwendung>/application-stack.yml`   | Profil `stack` für die Anwendungen im Container                     |
| `frontend/.env.development`, `.env.production`         | Build-Werte des Frontends (keine Geheimnisse, sie landen im Bundle) |
| `frontend/public/config.js`                            | Laufzeit-Konfiguration des Frontends, wird je Umgebung ersetzt      |

Zugangsdaten im Repository gelten nur für die lokale Umgebung. Für den Betrieb setzt man Werte über
Umgebungsvariablen oder Secrets (Spring Boot liest z. B. `SPRING_DATASOURCE_URL`). Geheimnisse gehören nie ins Repository.

<p align="right">(<a href="#top">nach oben</a>)</p>

## Build, Images und Releases

Die Workflows sind die der RefArch-Templates und nutzen [lhm_actions](https://github.com/it-at-m/lhm_actions):

| Workflow                                                                                                                                                                     | Auslöser                                  | Ergebnis                                                                                           |
| ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------- | -------------------------------------------------------------------------------------------------- |
| [build](.github/workflows/build.yml)                                                                                                                                         | Pull Request, Push auf `main`             | Build und Tests der geänderten Anwendungen, auf `main` Image `ghcr.io/it-at-m/isi/<anwendung>:dev` |
| [release-maven](.github/workflows/release-maven.yml)                                                                                                                         | manuell                                   | Release einer Java-Anwendung: Version, Tag `<anwendung>-<version>`, Image mit Version und `latest` |
| [release-npm](.github/workflows/release-npm.yml)                                                                                                                             | manuell                                   | dasselbe für das Frontend                                                                          |
| [retag-image](.github/workflows/retag-image.yml)                                                                                                                             | manuell                                   | Setzt einen vorhandenen Tag als Umgebung (`dev`, `test`, `demo`, `prod`), z. B. `dev` → `test`     |
| [deploy-docs](.github/workflows/deploy-docs.yml)                                                                                                                             | Push auf `main` mit Änderungen in `docs/` | Dokumentation auf GitHub Pages                                                                     |
| [codeql](.github/workflows/codeql.yml), [trivy](.github/workflows/trivy.yml), [dependency-review](.github/workflows/dependency-review.yml)                                   | Pull Request, `main`, täglich             | Sicherheits- und Lizenzprüfungen                                                                   |
| [actionlint](.github/workflows/actionlint.yml), [pr-labeler](.github/workflows/pr-labeler.yml), [dockercompose-healthcheck](.github/workflows/dockercompose-healthcheck.yml) | Pull Request                              | Prüfung der Workflows, Labels, Start des Stacks                                                    |

Jede Anwendung hat ein `Dockerfile` (Red Hat UBI mit OpenJDK 21 bzw. nginx). Die Images enthalten keine
umgebungsabhängigen Werte. Die Stadt zieht sie aus ghcr.io und setzt beim Deployment ihre Konfiguration,
siehe [Build und Deployment](docs/images-mit-github-actions.md).

<p align="right">(<a href="#top">nach oben</a>)</p>

## Dokumentation

Die Dokumentation befindet sich unter [isi.oss.muenchen.de][documentation], der Quelltext im Ordner [docs](docs).
Lokal ansehen:

```bash
cd docs
npm install
npm run dev
```

<p align="right">(<a href="#top">nach oben</a>)</p>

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

Mehr dazu in der Datei [CODE_OF_CONDUCT][code-of-conduct].

<p align="right">(<a href="#top">nach oben</a>)</p>

## Lizenzierung

Die Distribution erfolgt unter der MIT License. Mehr dazu in der Datei [LICENSE][license].

<p align="right">(<a href="#top">nach oben</a>)</p>

## Kontakt

it@m - opensource@muenchen.de

<p align="right">(<a href="#top">nach oben</a>)</p>
