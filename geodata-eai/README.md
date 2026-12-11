# geodata-eai

## Über das Projekt

Diese EAI liefert dem Frontend Geodaten zu einem Punkt oder einer Fläche: Stadtbezirke, Bezirksteile, Viertel, Gemarkungen, Flurstücke, Baublöcke, Bebauungspläne, Schulsprengel und Kitaplanungsbereiche. Außerdem vereinigt sie Polygone. Die Daten selbst kommen aus einem ArcGIS-FeatureServer.

Das Projekt ist Teil des [ISI-Monorepos](/README.md). Wie alle Teile zusammenspielen und wie man ISI lokal startet,
steht dort.

### Verwendete Technologien

- Java 21, Spring Boot 3
- Spring WebFlux (WebClient)
- GeoTools / JTS
- OpenAPI (springdoc)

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
