<div id="top"></div>

<!-- PROJECT LOGO -->
<br />
<div align="center">
  <a href="https://github.com/it-at-m/isi">
    <img src="/images/logo.png" alt="Logo" height="200">
  </a>

<h3 align="center">Informationssystem für soziale Infrastrukturplanung (ISI)</h3>

  <p align="center">
    <i>Lasttest für Backend und Reporting-EAI</i>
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

Der Lasttest prüft, wie sich `isi-backend` und `isi-reporting-eai` unter mehreren gleichzeitigen Nutzern verhalten:
Antwortzeiten, Fehler, Heap, GC und Container-Speicher. Derselbe Mehrbenutzer-Test läuft nacheinander gegen zwei
Stände (`base` und `opt`), am Ende entsteht eine Vergleichstabelle. Mit `bash run-comparison.sh dev` wird nur ein
Stand getestet und ein Bericht erzeugt.

| Variante | Stand (Standard) | anpassen mit                             |
| -------- | ---------------- | ---------------------------------------- |
| `base`   | `origin/main`    | `BASE_BACKEND_REF`, `BASE_REPORTING_REF` |
| `opt`    | `origin/main`    | `OPT_BACKEND_REF`, `OPT_REPORTING_REF`   |

Für einen sinnvollen Vergleich mindestens eine Variante auf einen anderen Stand setzen, z. B.
`BASE_BACKEND_REF=v1.2.0 BASE_REPORTING_REF=v1.2.0 bash run-comparison.sh`. Beide Varianten laufen mit identischer
Umgebung, identischen Container-Limits und denselben, reproduzierbar erzeugten Testdaten.

Das Projekt ist Teil des [ISI-Monorepos](/README.md). Wie alle Teile zusammenspielen und wie man ISI lokal startet,
steht dort.

<p align="right">(<a href="#top">nach oben</a>)</p>

### Verwendete Technologien

- [k6](https://k6.io/)
- Docker oder Podman Compose
- mock-oauth2-server, WireMock, Mailpit
- Bash und Python 3 für Auswertung und Bericht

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

### Was getestet wird

Vier Nutzergruppen arbeiten gleichzeitig (Standard: 15 + 6 + 4 + 4 virtuelle Nutzer, 1 Minute Hochlauf, 10 Minuten Last):

| Szenario        | Ablauf                                                                                                                                                                                                                                                                                                                                             |
| --------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `suche`         | Suchvorschläge, Suche mit wechselnden Suchwörtern, Filtern und Sortierungen, danach Details von Treffern öffnen (Abfrage samt Statusübergängen, Bauvorhaben samt referenzierten Abfragen und Einrichtungen)                                                                                                                                        |
| `bearbeitung`   | Bauvorhaben anlegen, laden und ändern, Abfrage zum Bauvorhaben anlegen, laden und ändern                                                                                                                                                                                                                                                           |
| `statuswechsel` | Abfrage anlegen und ändern, dann der Bearbeitungsprozess: Freigabe → in Bearbeitung → **Sachbearbeitung speichert** → Stellungnahme → zurück an Sachbearbeitung → **Sachbearbeitung speichert** → erledigt → erneute Bearbeitung → **Sachbearbeitung speichert** → erledigt. Nach jedem Statuswechsel wird die Abfrage neu geladen wie im Frontend |
| `infrastruktur` | Reihum alle 7 Typen (Kinderkrippe, Kindergarten, Haus für Kinder, Nachmittagsbetreuung Grundschule, Grundschule, Mittelschule, Nachbarschaftstreff) anlegen, laden und ändern. Einrichtungen ohne Bauvorhaben werden danach gelöscht, bei den übrigen werden die Einrichtungen des Bauvorhabens abgerufen                                          |

Die Abfragen und Bauvorhaben enthalten wie in Produktion große Verortungen mit den Polygonen aller Stadtbezirke, Viertel, Gemarkungen, Flurstücke und Sprengel (rund 1 MB JSON pro Objekt). Jede Abfrage hat zwei Varianten mit Bauraten über sechs Jahre.

Beim Speichern durch die Sachbearbeitung berechnet das Backend die Wohneinheiten und Bedarfe und überträgt sie an die Reporting-EAI. Beim ersten Mal werden sie neu angelegt, beim zweiten und dritten Mal aktualisiert. Genau dort setzt die Optimierung der Reporting-EAI an (Abgleich statt Löschen und Neuanlegen).

Vor dem Test werden 20 Bauvorhaben mit je 2 Abfragen und je einer Einrichtung jedes Typs angelegt, damit die Suche von Anfang an Treffer liefert.

### Umgebung

| Container                    | Zweck                                                                                                            |
| ---------------------------- | ---------------------------------------------------------------------------------------------------------------- |
| `backend`                    | isi-backend, Profil `loadtest` (mit Security), Limit 1536 MB / 2 CPUs                                            |
| `reporting`                  | isi-reporting-eai, Profil `loadtest,no-security`, Limit 768 MB / 1,5 CPUs                                        |
| `oauth`                      | [mock-oauth2-server](https://github.com/navikt/mock-oauth2-server), ersetzt Keycloak (Tokens, JWKS, `/userinfo`) |
| `db-backend`, `db-reporting` | PostgreSQL 15 wie in Produktion (Backend mit PostGIS)                                                            |
| `elasticsearch`              | Elasticsearch 8.19 für die Suche                                                                                 |
| `pentaho-stub`               | WireMock, ersetzt Pentaho und bestätigt jeden ETL-Job                                                            |
| `mailpit`                    | fängt die Mails bei Statuswechseln ab (Oberfläche: <http://localhost:8025>)                                      |
| `k6`                         | führt den Lasttest aus und liest alle 5 Sekunden die JVM-Metriken von Backend und Reporting                      |

#### Anmeldung

Das Backend läuft **mit** Security. Ohne Token wäre die Rollenliste leer, und `AuthenticationUtils.isOnlyRoleAnwender()` liefert für eine leere Liste `true`. Das Backend würde den Aufrufer dann als reinen Anwender behandeln, der nur erledigte Abfragen sehen darf. Deshalb holt sich jede virtuelle Nutzerin bzw. jeder virtuelle Nutzer vom OAuth2-Mock ein eigenes Token mit Rolle `admin` und allen Backend-Authorities (`images/oauth/config.json`). Der UserInfo-Cache wird dabei wie in Produktion genutzt.

Die Aufrufe vom Backend an die Reporting-EAI holen ihr Token per Client-Credentials ebenfalls beim Mock. Die Reporting-EAI selbst läuft ohne Security.

#### Stammdaten

Die Stammdaten-CSVs sind nicht eingecheckt. Der Build verwendet die Beispieldateien aus `src/test/resources`. Die SoBoN-Orientierungswerte werden dabei als Jahr 2022 übernommen, weil das Backend sie über die Jahresbezeichnung von `SobonOrientierungswertJahr.JAHR_2022` sucht. Versorgungsquoten und Gruppenstärken werden nach dem Start aus `sql/backend-stammdaten.sql` eingespielt. Alle Werte sind plausible Beispielwerte, keine fachlich gültigen Planungsgrundlagen. Für den Vergleich reicht das, weil beide Varianten mit denselben Daten rechnen.

### Voraussetzungen

- Docker (mit Compose v2) **oder** Podman (mit `podman compose` oder `podman-compose`)
- Bash: unter Windows Git Bash, unter Linux/macOS die normale Shell
- `git`, `curl`, Python 3 (nur für den Vergleich, ohne Zusatzpakete)
- Mindestens 8 GB Arbeitsspeicher für die Container-Engine
- Backend und Reporting-EAI liegen neben diesem Ordner (`../backend`, `../reporting-eai`), wie im Monorepo

Das Skript holt vor jedem Build per `git fetch` den neuesten Stand der verglichenen Branches und baut immer
`origin/<branch>`, sofern kein `*_REF` gesetzt ist. Gebaut wird ein Export des Git-Stands (nur der jeweilige
Unterordner), der Arbeitsstand und der ausgecheckte Branch bleiben dabei unverändert.

Hat ein lokaler Branch noch nicht gepushte Commits, warnt das Skript, denn diese Commits sind im Test nicht enthalten.
Entweder pushen oder den lokalen Stand gezielt bauen, z. B. `OPT_BACKEND_REF=feature/mein-branch`.

### Ausführen

```bash
bash run-comparison.sh            # neuesten Stand holen, Images bauen, beide Läufe, Vergleich (ca. 35 Minuten)
```

Einzelne Schritte:

```bash
bash run-comparison.sh build      # nur Images bauen (Maven-Build beider Stände)
bash run-comparison.sh build-config  # nur Konfiguration, Stubs und k6-Skripte neu einbauen (Sekunden)
bash run-comparison.sh run base   # nur Lauf "base"
bash run-comparison.sh run opt    # nur Lauf "opt"
bash run-comparison.sh compare    # Vergleich aus vorhandenen Ergebnissen
bash run-comparison.sh dev        # nur dev testen und Bericht erzeugen, ohne Vergleich (ca. 20 Minuten)
bash run-comparison.sh report base  # Bericht eines vorhandenen Laufs neu erzeugen
bash run-comparison.sh down       # Umgebung stoppen und aufräumen
```

#### Mit Podman

Das Skript erkennt die Engine automatisch: Docker, wenn es läuft, sonst Podman. Erzwingen lässt sich Podman so:

```bash
CONTAINER_ENGINE=podman bash run-comparison.sh
```

Hinweise zu Podman:

- Unter Windows/macOS braucht die Podman-Maschine genug Speicher, z. B. `podman machine init --memory 8192 --cpus 6` (oder `podman machine set --memory 8192` bei gestoppter Maschine).
- Die Images werden als `localhost/isi-loadtest-*` gebaut, alle Fremd-Images sind voll qualifiziert (`docker.io/...`). Die Short-Name-Auflösung von Podman spielt dadurch keine Rolle.
- Es werden keine Bind-Mounts verwendet. Skripte und Konfiguration sind in die Images eingebaut, damit gibt es keine Probleme mit SELinux oder Windows-Pfaden.
- `RUN --mount=type=cache` im Maven-Build wird von Podman/Buildah unterstützt und hält das Maven-Repository zwischen den Builds.
- Die Startreihenfolge steuert das Skript über Health-Checks. `depends_on: condition` wird nicht benötigt, das unterstützt nicht jede `podman-compose`-Version.
- Rootless Podman unter Linux: Die Limits `mem_limit`/`cpus` und `podman stats` brauchen cgroups v2 mit delegierten Controllern `memory` und `cpu`. Fehlt die Delegation, meldet Podman beim Start einen Fehler zu `cpu`. Dann die Delegation einrichten (siehe Podman-Doku „rootless cgroups v2“) oder rootful starten.
- `podman stats` gibt Speicher in MB/GB aus (Docker: MiB/GiB). Die Vergleichstabelle rechnet beides um, der Unterschied von rund 5 % betrifft beide Varianten gleich.

#### Parameter

Alle Parameter werden als Umgebungsvariablen gesetzt, z. B. `DURATION=20m SUCHE_VUS=30 bash run-comparison.sh`.

| Variable                                                                         | Standard                                                                        | Bedeutung                                                                                                                                                           |
| -------------------------------------------------------------------------------- | ------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `SUCHE_VUS` / `BEARBEITUNG_VUS` / `STATUS_VUS` / `INFRASTRUKTUR_VUS`             | 15 / 6 / 4 / 4                                                                  | gleichzeitige Nutzer je Szenario (`INFRASTRUKTUR_VUS=0` schaltet das Szenario ab)                                                                                   |
| `RAMP_UP` / `DURATION`                                                           | 1m / 10m                                                                        | Hochlaufzeit / Dauer der Volllast                                                                                                                                   |
| `SEED_BAUVORHABEN`                                                               | 20                                                                              | Bauvorhaben im Grundbestand (je 2 Abfragen und alle 7 Einrichtungstypen)                                                                                            |
| `POLYGON_POINTS`                                                                 | 1500                                                                            | Punkte pro großem Polygon, bestimmt die Payload-Größe                                                                                                               |
| `BACKEND_MEM` / `BACKEND_CPUS`                                                   | 1536m / 2                                                                       | Container-Limit Backend                                                                                                                                             |
| `REPORTING_MEM` / `REPORTING_CPUS`                                               | 768m / 1.5                                                                      | Container-Limit Reporting-EAI                                                                                                                                       |
| `BACKEND_JAVA_OPTS` / `REPORTING_JAVA_OPTS`                                      | `-XX:MaxRAMPercentage=60 -XX:+UseG1GC` / `-XX:MaxRAMPercentage=75 -XX:+UseG1GC` | JVM-Optionen. Das Backend braucht außerhalb des Heaps rund 360 MiB plus Threads und GC-Strukturen                                                                   |
| `BASE_BACKEND_BRANCH` / `OPT_BACKEND_BRANCH`                                     | `main` / `main`                                                                 | Branches Backend, die geholt und gebaut werden (`origin/<branch>`)                                                                                                  |
| `BASE_REPORTING_BRANCH` / `OPT_REPORTING_BRANCH`                                 | `main` / `main`                                                                 | verglichene Branches Reporting                                                                                                                                      |
| `FETCH`                                                                          | true                                                                            | `false` baut ohne vorheriges `git fetch` (offline)                                                                                                                  |
| `BASE_BACKEND_REF`, `OPT_BACKEND_REF`, `BASE_REPORTING_REF`, `OPT_REPORTING_REF` | –                                                                               | baut statt `origin/<branch>` einen beliebigen Stand (lokaler Branch, Tag, Commit)                                                                                   |
| `LOG_ERRORS`                                                                     | false                                                                           | `true` gibt fehlgeschlagene Requests im k6-Log aus                                                                                                                  |
| `KEEP_RUNNING`                                                                   | false                                                                           | `true` lässt die Umgebung nach dem Lauf stehen (zum Nachsehen)                                                                                                      |
| `CONTAINER_ENGINE`                                                               | automatisch                                                                     | `docker` oder `podman`                                                                                                                                              |
| `LOADTEST_PROXY`                                                                 | leer                                                                            | Proxy für Downloads und den Maven-Build, z. B. `LOADTEST_PROXY=http://<proxy>:<port>`. Leer bedeutet ohne Proxy. `localhost` und `*.muenchen.de` gehen immer direkt |

Ein knapperes Speicherlimit (z. B. `BACKEND_MEM=1g`) macht Unterschiede deutlicher. Die Basis kommt dann früher in GC-Druck oder läuft in einen `OutOfMemoryError`.

### Ergebnisse

Nach einem Lauf liegen unter `results/`:

| Datei                                                     | Inhalt                                                                                          |
| --------------------------------------------------------- | ----------------------------------------------------------------------------------------------- |
| `vergleich.md`                                            | Vergleichstabelle base gegen opt, mit Objektvergleich                                           |
| `<variante>/bericht.md`                                   | Bericht für einen einzelnen Lauf: Wo hat dieser Stand unter Last Probleme? (siehe unten)        |
| `<variante>/jvm-timeline.csv`                             | Heap, Old Gen, GC, DB-Connection-Pool und Threads von Backend und Reporting-EAI alle 5 Sekunden |
| `<variante>/backend-metrics.txt`, `reporting-metrics.txt` | Prometheus-Metriken am Ende des Tests (u. a. Antwortzeiten pro URI aus Spring)                  |
| `<variante>/run-info.json`                                | Laufparameter (Nutzer, Dauer, Limits)                                                           |
| `<variante>/summary.json`                                 | vollständige k6-Auswertung                                                                      |
| `<variante>/container-stats.csv`                          | Speicher und CPU der Container alle 5 Sekunden (`docker/podman stats`)                          |
| `<variante>/k6.log`, `backend.log`, `reporting.log`       | Logs zur Fehlersuche                                                                            |
| `<variante>/variante.txt`                                 | verwendete Git-Stände mit Commit                                                                |

#### Bericht für einen einzelnen Lauf (`bericht.md`)

Nach jedem Lauf entsteht `results/<variante>/bericht.md`. Er vergleicht nicht, sondern zeigt, wo genau dieser Stand unter Last an Grenzen stößt. Mit `bash run-comparison.sh dev` wird nur dev getestet. Der Bericht liegt dann unter `results/base/bericht.md`.

Inhalt:

- **Ergebnis auf einen Blick**: alle Befunde mit Ampel (🔴 Problem, 🟡 auffällig, 🟢 in Ordnung), die schwersten zuerst
- **Antwortzeiten pro Endpunkt**: Median, p95, Maximum und Fehlerquote für jeden fachlichen Aufruf
- **Objektvergleich**: angelegte Objekte, Requests, Antwortzeiten und Fehler je Objekt (Abfragen, Bauvorhaben, Infrastruktureinrichtungen aller Typen zusammen). Dieselbe Kategorie steht in `vergleich.md` als Basis gegen Optimierung
- **Serverseitige Sicht**: Welche URIs das Backend insgesamt am meisten beschäftigt haben, inklusive 4xx/5xx (aus den Spring-Metriken)
- **Speicher und GC**: Heap-Spitze gegen Maximum, GC-Anteil, Zeitverlauf pro Minute. Daran erkennt man Speicher, der über die Zeit wächst, und einen ausgeschöpften DB-Connection-Pool
- **Fehler und Exceptions**: fehlgeschlagene Endpunkte und die häufigsten Exceptions aus den Logs
- **Bewertungsmaßstab**: die Schwellen hinter der Ampel, damit die Bewertung nachvollziehbar ist

#### Ausfall des Backends

Erreicht der Backend-Container sein Speicherlimit, beendet ihn der Kernel (OOM-Kill), auch wenn der Heap nicht voll ist. Der Test läuft dann ohne Backend weiter. Das Skript warnt in diesem Fall und hält den Zustand in `<variante>/backend-state.txt` fest. Bericht und Vergleich kennzeichnen den Lauf als ungültig und ziehen keine Schlussfolgerungen daraus. Dann den Lauf wiederholen. Tritt der Ausfall wieder auf, ist das selbst ein Befund. Für die Messung lässt sich mehr Speicher geben, z. B. `BACKEND_MEM=2048m`.

#### Welche Kennzahlen zeigen einen Unterschied?

Der Test arbeitet mit einer festen Zahl gleichzeitiger Nutzer (geschlossenes Lastmodell). Ist eine Variante schneller, erledigt sie in derselben Zeit mehr Requests und allokiert dadurch insgesamt **mehr**. Die Summe aller Allokationen wird deshalb nicht ausgewiesen. Für den Speicher zählen die normierten Werte:

- **Allokiert pro 1.000 Requests** (Backend): Wie viel Speicher die JVM für dieselbe Arbeit anfordert. Das ist die wichtigste Kennzahl, weil die meisten Optimierungen unnötige Objekte vermeiden (keine EAGER-Ladevorgänge, Projektionen, wiederverwendete Mapper, keine Body-Kopien).
- **GC-Pausen und GC-Läufe pro 1.000 Requests**: Weniger Allokationen bedeuten weniger GC-Arbeit.
- **GC-Anteil an der Testzeit**: Wie viel Zeit das Backend mit Aufräumen verbracht hat. Ab etwa 10 % ist der Heap stark ausgelastet.
- **Allokiert, GC-Pausen und GC-Läufe pro Speichern durch Sachbearbeitung** (Reporting-EAI): Nur dabei werden Wohneinheiten und Bedarfe übertragen.
- **Old Gen – Durchschnitt**: Wie viel länger lebender Speicher gehalten wird, z. B. durch große Persistence Contexts.
- **Heap belegt – Maximum** und **Container-Speicher**: der Spitzenbedarf, relevant für das Container-Limit in OpenShift.
- **Durchläufe, Antwortzeiten, Fehlerquote**: Bei gleicher Nutzerzahl zeigen mehr Durchläufe und kürzere Antwortzeiten, wie viel Luft die Optimierung verschafft.

Liegt „Heap belegt – Maximum“ bei beiden Varianten nahe am Heap-Maximum (60 % von `BACKEND_MEM`), ist die JVM gesättigt. Dann wirken sich die Optimierungen vor allem auf GC-Pausen, Antwortzeiten und Durchsatz aus. Mit weniger Nutzern (z. B. `SUCHE_VUS=8 BEARBEITUNG_VUS=3 STATUS_VUS=2`) bleibt der Heap unter dem Limit, dann werden die Unterschiede im Speicherbedarf direkt sichtbar.

Messwerte schwanken etwas. Für belastbare Aussagen beide Läufe zweimal durchführen oder `DURATION` erhöhen.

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
