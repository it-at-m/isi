# pentaho

## Über das Projekt

Dieses Projekt enthält die Pentaho-Data-Integration-Jobs (Kettle), die die Daten aus der Backend- und der Reporting-Datenbank für die Auswertungen aufbereiten.

Das Projekt ist Teil des [ISI-Monorepos](/README.md). Wie alle Teile zusammenspielen und wie man ISI lokal startet,
steht dort.

### Verwendete Technologien

- Pentaho Data Integration 9.3 (Spoon, Carte)
- PostgreSQL

## Erste Schritte

### Voraussetzungen

- [Pentaho Data Integration 9.3](https://pentaho.com/) mit Java 11
- die Datenbanken aus [stack](/stack) (`postgres_backend` auf 5432, `postgres_reporting` auf 5431)

### Ordnerstruktur

| Ordner                  | Inhalt                                                                                                               |
| ----------------------- | -------------------------------------------------------------------------------------------------------------------- |
| `jobs`                  | Jobs (`.kjb`) und Transformationen (`.ktr`)                                                                          |
| `files`                 | Dateien für die Jobs, z. B. CSV-Importe. Im Repository stehen nur die Kopfzeilen, die Daten liefert der Fachbereich. |
| `configs/local/.kettle` | `kettle.properties` für den lokalen Stack. Die Konfiguration der Umgebungen der Stadt liegt nicht im Repository.     |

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
