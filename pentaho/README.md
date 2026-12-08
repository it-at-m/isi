<div id="top"></div>

<!-- PROJECT LOGO -->
<br />
<div align="center">
  <a href="https://github.com/it-at-m/isi">
    <img src="/images/logo.png" alt="Logo" height="200">
  </a>

<h3 align="center">Informationssystem für soziale Infrastrukturplanung (ISI)</h3>

  <p align="center">
    <i>ETL-Jobs für das Reporting der ISI-Anwendung</i>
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

Dieses Projekt enthält die Pentaho-Data-Integration-Jobs (Kettle), die die Daten aus der Backend- und der Reporting-Datenbank für die Auswertungen aufbereiten.

Das Projekt ist Teil des [ISI-Monorepos](/.github/README.md). Wie alle Teile zusammenspielen und wie man ISI lokal startet,
steht dort.

<p align="right">(<a href="#top">nach oben</a>)</p>

### Verwendete Technologien

- Pentaho Data Integration 9.3 (Spoon, Carte)
- PostgreSQL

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

- [Pentaho Data Integration 9.3](https://pentaho.com/) mit Java 11
- die Datenbanken aus [stack](/stack) (`postgres_backend` auf 5432, `postgres_reporting` auf 5431)

### Ordnerstruktur

| Ordner                       | Inhalt                                                                                                                                                                                             |
| ---------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `jobs`                       | Jobs (`.kjb`) und Transformationen (`.ktr`)                                                                                                                                                        |
| `files`                      | Dateien für die Jobs, z. B. CSV-Importe. Im Repository stehen nur die Kopfzeilen, die Daten liefert der Fachbereich.                                                                               |
| `configs/local/.kettle` | `kettle.properties` für den lokalen Stack. Die Konfiguration der Umgebungen der Stadt liegt nicht im Repository. |

### Starten

Unter Windows die Umgebungsvariablen `pentaho_home` (Installationsordner von PDI) und `pentaho_isi`
(dieser Ordner) setzen, dann:

```
startSpoonLocal.bat     # Spoon zum Bearbeiten der Jobs
startCarteLocal.bat     # Carte-Server auf 127.0.0.1:8087 (Benutzer cluster / cluster)
```

`startCarteLocal.bat` als Administrator ausführen. Beide Skripte setzen `KETTLE_HOME` auf `configs/local`.

Läuft Carte lokal, im Stack den Stub stoppen (`podman compose stop pentaho-stub`), damit Port 8087 frei ist.
Die Reporting-EAI ruft die Jobs dann echt auf.

### Betrieb

Im Betrieb kommt der Carte-Server aus dem Image [it-at-m/pentaho-carte](https://github.com/it-at-m/pentaho-carte). Die
Jobs aus diesem Ordner werden zusammen mit der umgebungsabhängigen Konfiguration und den Fachdaten beim Deployment auf
den Server kopiert. Passwörter gehören nie in `kettle.properties` im Repository, sie bleiben als `{password}` stehen.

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

Mehr dazu in der Datei [CODE_OF_CONDUCT](/.github/CODE_OF_CONDUCT.md).

<p align="right">(<a href="#top">nach oben</a>)</p>

<!-- LICENSE -->

## Lizenzierung

Die Distribution erfolgt unter der MIT License. Mehr dazu in der Datei [LICENSE](/LICENSE).

<p align="right">(<a href="#top">nach oben</a>)</p>

<!-- CONTACT -->

## Kontakt

it@m - opensource@muenchen.de

<p align="right">(<a href="#top">nach oben</a>)</p>
