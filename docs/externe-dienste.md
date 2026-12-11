# Externe Dienste

ISI bindet einige Dienste der Landeshauptstadt München ein, die nicht Teil des Repositorys sind und von außerhalb des
städtischen Netzes nicht erreichbar sind. **Keiner davon ist nötig, damit ISI startet.** Alle Anwendungen laufen, man
kann sich anmelden, Abfragen, Bauvorhaben und Einrichtungen anlegen, bearbeiten und durch den Ablauf führen, und die
Bedarfe werden berechnet. Ohne die Dienste fehlen nur die unten beschriebenen Funktionen.

| Dienst                                      | angebunden über   | ohne den Dienst                                                                                     |
| ------------------------------------------- | ----------------- | --------------------------------------------------------------------------------------------------- |
| [Adressdienst](#adressdienst)               | `master-eai`      | keine Adresssuche, die Lage wird als Freitext angegeben                                             |
| [Geodatendienst](#geodatendienst)           | `geodata-eai`     | keine Verortung auf der Karte und keine Zuordnung zu Stadtbezirken, Planungsbereichen und Sprengeln |
| [Kartenebenen](#kartenebenen)               | direkt im Browser | Hintergrundkarte ist da, die Fachebenen bleiben leer                                                |
| [Reporting](#reporting) (Metabase, Pentaho) | `reporting-eai`   | keine Berichte, die Daten werden trotzdem übergeben                                                 |

## Adressdienst

**Wofür:** Beim Anlegen einer Abfrage, eines Bauvorhabens oder einer Einrichtung sucht man die Adresse über ein
Suchfeld. Straße, Hausnummer, Postleitzahl und Ort werden aus dem Treffer übernommen, ebenso die Koordinate, auf die
die Karte springt. In der Stadt ist das der zentrale Adressdienst des GeodatenService München.

**Ohne den Dienst:** Die Adresssuche liefert einen Fehler, die Adressfelder bleiben leer. Speichern geht trotzdem: Als
Pflichtangabe reicht alternativ das Freitextfeld _Angabe zur Lage und ergänzende Adressinformationen_.

**Eigener Dienst:** Wer echte Adressen haben möchte, braucht einen Dienst mit derselben Schnittstelle. `master-eai` ruft
davon genau einen Endpunkt auf:

```text
GET <ISI_MASTER_URL>/v2/adresse/search?query=<Suchtext>&page=<Seite>&pagesize=<Seitengröße>
```

Die Antwort ist eine Seite mit Treffern, je Treffer eine Adresse mit Straße, Hausnummer, Buchstabe, Postleitzahl, Ort
und Koordinate (WGS 84). Die vollständige Beschreibung als OpenAPI liegt in
[`master-eai/apidoc/master/api-docs.json`](https://github.com/it-at-m/isi/blob/main/master-eai/apidoc/master/api-docs.json),
Details stehen in der [README von master-eai](https://github.com/it-at-m/isi/tree/main/master-eai#adressdienst).
Die URL wird über die Umgebungsvariable `ISI_MASTER_URL` gesetzt, im lokalen Stack in `stack/.env`.

Andere Adressquellen, z. B. für eine andere Stadt, lassen sich anbinden, indem man einen kleinen Adapter mit dieser
Schnittstelle davorsetzt oder den Client in `master-eai` anpasst.

## Geodatendienst

**Wofür:** Die Lage eines Vorhabens wird auf der Karte festgelegt, indem man die betroffenen Flurstücke anklickt
(_Verortung_). `geodata-eai` fragt dafür beim Geodatendienst nach, welches Flurstück an der Stelle liegt, vereinigt die
gewählten Flächen und ermittelt, in welchen Stadtbezirken, Bezirksteilen, Vierteln, Gemarkungen, Kitaplanungsbereichen
und Grund- bzw. Mittelschulsprengeln sie liegen. In der Stadt ist das ein ArcGIS-FeatureServer des GeodatenService
München.

**Ohne den Dienst:** Die Verortung ist nicht möglich. Das hat Folgen über die Karte hinaus:

- Abfragen, Bauvorhaben und Einrichtungen haben keine Zuordnung zu Stadtbezirken, Kitaplanungsbereichen und Sprengeln.
- Bauvorhaben bekommen keine Bauvorhabennummer, weil sie aus dem Stadtbezirk gebildet wird.
- Die Bauratendatei für das Reporting und Auswertungen je Planungsbereich oder Sprengel bleiben leer.
- In Benachrichtigungen fehlt der Stadtbezirk.

Anlegen, Bearbeiten, der Ablauf und die Bedarfsberechnung funktionieren trotzdem.

**Eigener Dienst:** Gebraucht wird ein Dienst mit der Schnittstelle des
[ArcGIS-FeatureServers](https://developers.arcgis.com/rest/services-reference/enterprise/query-feature-service/)
(`…/<Dienst>/FeatureServer/<Layer-ID>/query`), der folgende Ebenen mit den erwarteten Attributen liefert:

| Ebene                       | Dienst                    | Layer-ID |
| --------------------------- | ------------------------- | -------- |
| Stadtbezirke                | Administrative_Gliederung | 15       |
| Bezirksteile                | Administrative_Gliederung | 16       |
| Viertel                     | Administrative_Gliederung | 17       |
| Baublöcke                   | Administrative_Gliederung | 18       |
| Umgriffe der Bebauungspläne | Bebauungspläne            | 3        |
| Schulstandorte              | Schulsprengel             | 5        |
| Grundschulsprengel          | Schulsprengel             | 4        |
| Mittelschulsprengel         | Schulsprengel             | 1        |
| Kitaplanungsbereiche        | Kitaplanungsbereiche      | 11       |
| Gemarkungen                 | Gemarkungen               | 96       |
| Flurstücke                  | Stadtgrundkarte           | 28       |

Anfrageformat, Koordinatensystem und alle Attributnamen stehen in der
[README von geodata-eai](https://github.com/it-at-m/isi/tree/main/geodata-eai#geodatendienst). Die Basis-URL
(z. B. `https://<server>/arcgis/rest/services`) wird über die Umgebungsvariable `ISI_GEODATA_FEATURE_SERVER_URI`
gesetzt, im lokalen Stack in `stack/.env`. Eigene Dienstnamen und Layer-IDs lassen sich in `geodata-eai` anpassen
(`FeatureServerLayer`).

Das ArcGIS-Format ist kein Muss. Mit einem eigenen Client in `geodata-eai` lässt sich auch ein anderer Dienst anbinden,
z. B. ein WFS oder eine PostGIS-Datenbank mit den Geometrien. Die Schnittstelle von `geodata-eai` zum Frontend bleibt
dabei gleich.

## Kartenebenen

Die Karte im Frontend lädt ihre Ebenen direkt im Browser, nicht über eine EAI:

- **Hintergrundkarte** von `geoportal.muenchen.de`: öffentlich erreichbar, funktioniert überall.
- **Fachebenen** (Gruppen _Verwaltung_, _Planung und Bauen_, _Schul- und Kitaplanung_) von `gsp.muenchen.de`: nur im
  Netz der Stadt erreichbar. Von außen bleiben diese Ebenen leer, die Karte selbst funktioniert.

Die Adressen der Kartendienste stehen in `frontend/.env.development` und `frontend/.env.production`
(`VITE_BACKGROUND_MAP_URL`, `VITE_ARCGIS_URL`, `VITE_ARCGIS_URL2`).

## Reporting

Für Auswertungen und Berichte verwendet ISI [Metabase](https://www.metabase.com/), ein Open-Source-Werkzeug für
Dashboards und Berichte. Die Daten dafür laufen so:

```text
backend ──► reporting-eai ──► Reporting-Datenbank ◄── pentaho (ETL-Jobs) ◄── Backend-Datenbank, Bevölkerungs- und Prognosedaten
                                      │
                                      ▼
                                  Metabase ──► Berichte und Dashboards
```

1. Speichert die Sachbearbeitung eine Abfrage, übergibt das Backend Wohneinheiten und Bedarfe an `reporting-eai`. Die
   EAI legt sie in einer eigenen Reporting-Datenbank ab und startet die passenden ETL-Jobs.
2. Die [Pentaho](https://github.com/it-at-m/isi/tree/main/pentaho)-Jobs übertragen weitere Daten in die
   Reporting-Datenbank und bereiten sie für die Auswertung auf. Das sind zum Beispiel Bauvorhaben und Einrichtungen
   aus der Backend-Datenbank sowie Bevölkerungs- und Prognosedaten je Kitaplanungsbereich.
3. Metabase liest die Reporting-Datenbank und stellt daraus die Berichte bereit, z. B. die Ergebnisse der
   planungsursächlichen und der SoBoN-Bedarfsberechnung, Wohneinheiten, die Bauratendatei und Auswertungen je
   Kitaplanungsbereich.

In der Oberfläche führen Links bei einer Abfragevariante und im Menü direkt zu den passenden Metabase-Dashboards, mit
der Abfrage als Filter. Wohin die Links zeigen, steht in der Backend-Konfiguration unter `metabase.reporting.url` und
`metabase.reporting.reports.*`.

**Ohne Metabase und Pentaho:** Metabase ist nicht Teil des Repositorys und nicht des lokalen Stacks. Statt Pentaho
läuft im Stack ein Stub, der jeden ETL-Job als erfolgreich bestätigt. Die Übergabe an `reporting-eai` funktioniert also,
nur die Links auf Berichte führen ins Leere.

**Eigenes Reporting:** Metabase lässt sich selbst betreiben, z. B. als Container (`metabase/metabase`), und auf die
Reporting-Datenbank richten. Dazu braucht es einen Pentaho-Carte-Server mit den Jobs aus dem Ordner `pentaho`. Die
Berichte und Dashboards selbst sind in der Metabase-Instanz der Stadt angelegt und nicht im Repository enthalten.

## Anmeldung, Datenbanken, Dateiablage

Dafür braucht man keine Dienste der Stadt. Der lokale Stack bringt Keycloak mit Testbenutzern, PostgreSQL/PostGIS,
Elasticsearch, einen S3-Speicher und einen Mailserver mit. Im eigenen Betrieb lassen sich beliebige kompatible Dienste
verwenden, z. B. ein vorhandener Keycloak oder ein anderer S3-Speicher.
