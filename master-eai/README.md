<div id="top"></div>

<!-- PROJECT LOGO -->
<br />
<div align="center">
  <a href="https://github.com/it-at-m/isi">
    <img src="/images/logo.png" alt="Logo" height="200">
  </a>

<h3 align="center">Informationssystem für soziale Infrastrukturplanung (ISI)</h3>

  <p align="center">
    <i>EAI für Adressdaten der ISI-Anwendung</i>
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

Diese EAI sucht für das Frontend Münchner Adressen, z. B. bei der Eingabe eines Bauvorhabens. Die Adressen kommen aus einem Adressdienst.

Das Projekt ist Teil des [ISI-Monorepos](/README.md). Wie alle Teile zusammenspielen und wie man ISI lokal startet,
steht dort.

<p align="right">(<a href="#top">nach oben</a>)</p>

### Verwendete Technologien

- Java 21, Spring Boot 3
- Spring WebFlux (WebClient)
- OpenAPI Generator (Client für den Adressdienst)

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

Läuft `master-eai` schon als Container (`podman compose --profile app up`), zuerst den Container stoppen,
damit der Port 8086 frei ist:

```
cd stack
podman compose stop master-eai
```

Dann im Ordner `master-eai`:

```
ISI_MASTER_URL=<URL des Adressdienstes> mvn spring-boot:run
```

Die Anwendung läuft auf <http://localhost:8086>, Health-Check unter <http://localhost:8086/actuator/health>.
Über das Gateway ist sie unter `http://localhost:12345/api/isi-master-eai/...` erreichbar.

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
podman build -t ghcr.io/it-at-m/isi/master-eai:local .
```

Im Stack mit `ISI_IMAGE_TAG=local podman compose --profile app up -d` verwenden.

<p align="right">(<a href="#top">nach oben</a>)</p>

## Adressdienst

Der Adressdienst gehört **nicht** zum Repository und nicht zum Stack. In der Stadt ist es der zentrale
Address-Service des GeodatenService München. Wer ISI außerhalb betreibt oder entwickelt, braucht einen eigenen
Dienst mit derselben Schnittstelle. Ohne ihn starten EAI und ISI trotzdem, nur die Adresssuche liefert einen Fehler.

Die URL wird über `isi.master.url` gesetzt (Umgebungsvariable `ISI_MASTER_URL`, im Stack in `stack/.env`).

### Anforderungen an den Dienst

Die vollständige Schnittstelle steht als OpenAPI 3 in [apidoc/master/api-docs.json](apidoc/master/api-docs.json).
Daraus erzeugt der Build den Client. Die EAI nutzt davon nur einen Aufruf:

```
GET <ISI_MASTER_URL>/v2/adresse/search?query=<Suchtext>&page=<Seite>&pagesize=<Seitengröße>
```

| Parameter  | Pflicht | Bedeutung                       |
| ---------- | ------- | ------------------------------- |
| `query`    | ja      | Freitext, z. B. `Marienplatz 8` |
| `page`     | nein    | Seite, beginnend bei 0          |
| `pagesize` | nein    | Anzahl Treffer pro Seite        |

Die Antwort ist eine Seite mit `content`, jedes Element enthält eine `adresse` mit Straße, Hausnummer, Buchstabe,
Postleitzahl, Ort, Stadtbezirk und Koordinaten (UTM und WGS 84). Die Felder im Detail stehen in der
Spezifikation unter `MuenchenAdresse`. Weitere Filter (`plzfilter`, `hausnummerfilter`, `buchstabefilter`,
`searchtype`, `sort`, `sortdir`) sieht die Spezifikation vor, die EAI setzt sie nicht.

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
