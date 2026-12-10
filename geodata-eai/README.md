<div id="top"></div>

<!-- PROJECT LOGO -->
<br />
<div align="center">
  <a href="https://github.com/it-at-m/isi">
    <img src="/images/logo.png" alt="Logo" height="200">
  </a>

<h3 align="center">Informationssystem für soziale Infrastrukturplanung (ISI)</h3>

  <p align="center">
    <i>EAI für Geodaten der ISI-Anwendung</i>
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

Diese EAI liefert dem Frontend Geodaten zu einem Punkt oder einer Fläche: Stadtbezirke, Bezirksteile, Viertel, Gemarkungen, Flurstücke, Baublöcke, Bebauungspläne, Schulsprengel und Kitaplanungsbereiche. Außerdem vereinigt sie Polygone. Die Daten selbst kommen aus einem ArcGIS-FeatureServer.

Das Projekt ist Teil des [ISI-Monorepos](/README.md). Wie alle Teile zusammenspielen und wie man ISI lokal startet,
steht dort.

<p align="right">(<a href="#top">nach oben</a>)</p>

### Verwendete Technologien

- Java 21, Spring Boot 3
- Spring WebFlux (WebClient)
- GeoTools / JTS
- OpenAPI (springdoc)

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

Läuft `geodata-eai` schon als Container (`podman compose --profile app up`), zuerst den Container stoppen,
damit der Port 8085 frei ist:

```
cd stack
podman compose stop geodata-eai
```

Dann im Ordner `geodata-eai`:

```
ISI_GEODATA_FEATURE_SERVER_URI=<Basis-URL der ArcGIS-REST-Dienste> mvn spring-boot:run
```

Die Anwendung läuft auf <http://localhost:8085>, Health-Check unter <http://localhost:8085/actuator/health>.
Über das Gateway ist sie unter `http://localhost:12345/api/isi-geodata-eai/...` erreichbar.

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
podman build -t ghcr.io/it-at-m/isi/geodata-eai:local .
```

Im Stack mit `ISI_IMAGE_TAG=local podman compose --profile app up -d` verwenden.

<p align="right">(<a href="#top">nach oben</a>)</p>

## Geodatendienst

Der Geodatendienst gehört **nicht** zum Repository und nicht zum Stack. In der Stadt ist es der ArcGIS-Server des
GeodatenService München. Wer ISI außerhalb betreibt oder entwickelt, braucht einen eigenen Dienst mit derselben
Schnittstelle. Ohne ihn starten EAI und ISI trotzdem, nur liefern die Geodaten-Abfragen einen Fehler.

Die Basis-URL der ArcGIS-REST-Dienste wird über `feature.server.base-uri` gesetzt, als Umgebungsvariable
`ISI_GEODATA_FEATURE_SERVER_URI` (im Stack in `stack/.env`), z. B. `https://gsp-test.muenchen.de/arcgis/rest/services`.
Dienstname und Layer hängt die EAI selbst an.

### Anforderungen an den Dienst

Die EAI ruft je Layer den [`query`-Endpunkt eines Layers im ArcGIS-FeatureServer](https://developers.arcgis.com/rest/services-reference/enterprise/query-feature-service-layer/)
auf, also `<Basis-URL>/<Dienst>/FeatureServer/<Layer-ID>/query`. Abgefragt wird bewusst der einzelne Layer und nicht der
ganze Dienst (`/FeatureServer/query?layerDefs=…`), weil die Abfrage über den ganzen Dienst nicht bei jedem Dienst
anonym erlaubt ist.

**Anfrage:** `POST`, `Content-Type: application/x-www-form-urlencoded`

| Parameter           | Wert                                                             |
| ------------------- | ---------------------------------------------------------------- |
| `outFields`         | `*`                                                              |
| `geometry`          | Punkt `{"x": …, "y": …}` oder Polygon `{"rings": [[[x, y], …]]}` |
| `geometryType`      | `esriGeometryPoint` oder `esriGeometryPolygon`                   |
| `spatialRel`        | `esriSpatialRelIntersects`                                       |
| `inSR`, `outSR`     | `{ "wkid": 4326 }` (WGS 84)                                      |
| `geometryPrecision` | `25`                                                             |
| `f`                 | `json`                                                           |

**Antwort:** JSON im Format `{"features": [{"geometry": …, "attributes": {…}}]}`. Meldet der Dienst einen Fehler
(`{"error": {"code": …, "message": …}}`, oft mit HTTP-Status 200), bricht die Abfrage mit dieser Meldung ab.
Die Geometrie ist ein Punkt oder `rings` in WGS 84.

### Layer und Attribute

| Dienst                    | Layer-ID | Inhalt                      | Attribute                                                                                                                                                                                                                                           |
| ------------------------- | -------- | --------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Administrative_Gliederung | 15       | Stadtbezirke                | `OBJECTID`, `SB_NUMMER`, `NAME`, `FLAECHE_QM`, `X`, `Y`                                                                                                                                                                                             |
| Administrative_Gliederung | 16       | Bezirksteile                | `OBJECTID`, `BT_NUMMER`, `FLAECHE_QM`, `X`, `Y`                                                                                                                                                                                                     |
| Administrative_Gliederung | 17       | Viertel                     | `OBJECTID`, `VI_NUMMER`, `FLAECHE_QM`, `X`, `Y`                                                                                                                                                                                                     |
| Administrative_Gliederung | 18       | Baublöcke                   | `OBJECTID`, `BL_NUMMER`, `FLAECHE_QM`, `X`, `Y`                                                                                                                                                                                                     |
| Bebauungspläne            | 3        | Umgriffe der Bebauungspläne | `OBJECTID`, `EBENE`, `EBENE_BEDEUTUNG`, `NR_VA`, `NR_PLAN`, `NR`, `ART`, `ART_BEDEUTUNG`, `FLAECHE_QM`, `X`, `Y`                                                                                                                                    |
| Schulsprengel             | 5        | Schulstandorte              | `OBJECTID`, `SCHULNR`, `SCHULNAME`, `SCHULART`, `SCHULAMT`, `STRASSE`, `PLZ`, `KREIS`, `KREISSCHL`, `VERBUNDNR`, `VERBUNDNAM`, `INTERNETADRESSE`, `SCHULLINK`, `RABL`, `RABLLINK`, `EBENE`, `EBENE_BEDEUTUNG`, `WINKEL`                             |
| Schulsprengel             | 4        | Grundschulsprengel          | `OBJECTID`, `SCHULNR`, `VERBUNDNR`, `VERBUNDNAM`, `EBENE`, `EBENE_BEDEUTUNG`, `FLAECHE_QM`, `X`, `Y`                                                                                                                                                |
| Schulsprengel             | 1        | Mittelschulsprengel         | `OBJECTID`, `SCHULNR`, `VERBUNDNR`, `VERBUNDNAM`, `EBENE`, `EBENE_BEDEUTUNG`, `FLAECHE_QM`, `X`, `Y`                                                                                                                                                |
| Kitaplanungsbereiche      | 11       | Kitaplanungsbereiche        | `OBJECTID`, `KITA_PLB`, `KITA_PLB_T`                                                                                                                                                                                                                |
| Gemarkungen               | 96       | Gemarkungen                 | `OBJECTID`, `OID_1`, `GEMARKUNG`, `GEMARKUNG_NAME`                                                                                                                                                                                                  |
| Stadtgrundkarte           | 28       | Flurstücke                  | `OBJECTID`, `OID_1`, `GEMARKUNG`, `GEMARKUNG_NAME`, `FLSTNR_Z`, `FLSTNR_N`, `FLST_ID`, `LAGE`, `GEMEINDE`, `GEMEINDE_BEDEUTUNG`, `OBJEKTART`, `NUTZUNGSART`, `NUTZUNGSART_BEDEUTUNG`, `EIGENTUMSART`, `EIGENTUMSART_BEDEUTUNG`, `AFL`, `FLAECHE_QM` |

Dienste und Layer-IDs (Stand gsp-test) stehen in `FeatureServerLayer`, die Attribute in den Klassen unter
`src/main/java/de/muenchen/isi/geodataeai/infrastructure/entity/type`. Ein eigener Dienst kann andere Namen und IDs
verwenden, dann müssen sie dort angepasst werden.

<div align="center">
    <img src="images/komponentendiagramm.png" alt="Komponentendiagramm">
</div>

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
