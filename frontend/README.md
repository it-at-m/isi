# frontend

## Über das Projekt

Dieses Projekt implementiert die UI der ISI-Anwendung.

Das Projekt ist Teil des [ISI-Monorepos](/README.md). Wie alle Teile zusammenspielen und wie man ISI lokal startet,
steht dort.

### Verwendete Technologien

- Vue.js 3 mit TypeScript
- Vuetify
- Vite
- Pinia
- Leaflet
- Vitest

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
