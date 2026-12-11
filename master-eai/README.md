# master-eai

## Über das Projekt

Diese EAI sucht für das Frontend Münchner Adressen, z. B. bei der Eingabe eines Bauvorhabens. Die Adressen kommen aus einem Adressdienst.

Das Projekt ist Teil des [ISI-Monorepos](/README.md). Wie alle Teile zusammenspielen und wie man ISI lokal startet,
steht dort.

### Verwendete Technologien

- Java 21, Spring Boot 3
- Spring WebFlux (WebClient)
- OpenAPI Generator (Client für den Adressdienst)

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
