<div id="top"></div>

<!-- PROJECT LOGO -->
<br />
<div align="center">
  <a href="https://github.com/it-at-m/isi">
    <img src="/images/logo.png" alt="Logo" height="200">
  </a>

<h3 align="center">Informationssystem für soziale Infrastrukturplanung (ISI)</h3>

  <p align="center">
    <i>Frontend Implementierung für die ISI-Anwendung</i>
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

Dieses Projekt implementiert die UI der ISI-Anwendung.

Das Projekt ist Teil des [ISI-Monorepos](/.github/README.md). Wie alle Teile zusammenspielen und wie man ISI lokal startet,
steht dort.

<p align="right">(<a href="#top">nach oben</a>)</p>

### Verwendete Technologien

- Vue.js 3 mit TypeScript
- Vuetify
- Vite
- Pinia
- Leaflet
- Vitest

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

- Node.js 24 und npm
- die lokale Umgebung aus [stack](/stack) mit allen Anwendungen außer dem Frontend:

```
cd stack
podman compose --profile app up -d
podman compose stop frontend
```

### Installieren der Abhängigkeiten

```
npm install
```

### Starten des Frontends

```
npm run dev
```

Der Entwicklungsserver läuft auf Port 8081. ISI öffnet man über das Gateway unter <http://localhost:12345>,
dort erfolgt auch der Login (Testbenutzer siehe [stack](/stack)).

### Projekt builden

```
npm run build
```

### Test Suite ausführen

```
npm run test
```

### Codeformatierung mit Prettier

```
npm run lint   # prüfen (wie in der CI)
npm run fix    # formatieren
```

### Konfiguration

| Datei              | Verwendung                    |
| ------------------ | ----------------------------- |
| `.env.development` | `npm run dev`                 |
| `.env.production`  | `npm run build` und das Image |
| `public/config.js` | Laufzeit-Konfiguration        |

Die Werte in den `.env`-Dateien landen beim Build fest im JavaScript-Bundle. Sie dürfen deshalb keine Geheimnisse enthalten.
Das Image wird einmal gebaut und in allen Umgebungen gleich verwendet.

Werte, die sich je Umgebung unterscheiden (derzeit `VITE_ARCGIS_URL`), liest das Frontend zur Laufzeit aus `config.js`
(`window.__ISI_CONFIG__`, siehe `src/utils/RuntimeConfig.ts`). Lokal ist die Datei leer, dann gilt der Wert aus der
`.env`-Datei. Im Betrieb wird sie je Umgebung ersetzt, z. B. durch eine ConfigMap.

### Image bauen

```
npm run build
podman build -t ghcr.io/it-at-m/isi/frontend:local .
```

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
