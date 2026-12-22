# Images mit GitHub Actions bauen, in der Stadt nur deployen

## Heute

```text
GitLab (intern) ── mvn package / npm run build
        └─ oc start-build --from-dir (S2I, Binary-Build in OpenShift)
               Basis: ubi9/openjdk-21 bzw. ubi10/nginx-126
               └─ Image nach <interne-registry>/<organisation>/<app>:latest
                      └─ Helm deploy.image <interne-registry>/…/<app>:<env>, Promotion dev → test → demo → prod per Umtaggen
```

## Ziel

```text
GitHub (it-at-m/isi, öffentlich), Workflows wie in it-at-m/refarch-templates
  build.yml          PR             → Build + Tests, kein Image
                     Push main      → ghcr.io/it-at-m/isi/<app>:dev
                     manuell        → ghcr.io/it-at-m/isi/<app>:<branchname> (Feature-Branch vor dem Merge testen)
  release-maven.yml  manuell je App → Version, Git-Tag <app>-<version>, ghcr.io/it-at-m/isi/<app>:<version> und :latest
  release-npm.yml    manuell        → dasselbe für das Frontend
  retag-image.yml    manuell        → vorhandenen Tag als Umgebung setzen (dev, test, demo, prod)

Stadt (GitLab/OpenShift, intern)
  ImageStream je Anwendung importiert ghcr.io/it-at-m/isi/<app>:<env> und rollt automatisch aus (siehe unten),
  Helm-Deployment wie bisher, Secrets/ConfigMaps bleiben in den internen Konfigurations-Repos
```

Der Bauweg ist derselbe wie in `it-at-m/refarch-templates`: `lhm_actions` (`action-maven-build`, `action-npm-build`,
`action-build-image`, `action-maven-release`, `action-npm-release`) und ein `Dockerfile` pro Anwendung. Die Images
werden für `linux/amd64` und `linux/arm64` gebaut. Die Dockerfiles in diesem Ordner nehmen dieselben
Basis-Images wie die heutigen S2I-BuildConfigs, damit sich zur Laufzeit nichts ändert
(`/deployments/application.jar` bzw. `/opt/app-root/src` beim Frontend, dorthin wird weiterhin `config.js` gemountet).

## Was angelegt ist

| Datei                                                      | Inhalt                                                          |
| ---------------------------------------------------------- | --------------------------------------------------------------- |
| `.github/workflows/build.yml`                              | Änderungserkennung je Ordner, Build, Push nach ghcr.io          |
| `.github/workflows/release-maven.yml`, `release-npm.yml`   | Release einer Anwendung mit Version, Tag und Image              |
| `backend/Dockerfile`, `*-eai/Dockerfile`                   | `ubi9/openjdk-21-runtime` + Jar                                 |
| `frontend/.env.production`                                 | Build-Werte des Frontends (keine Secrets, im Repo)              |
| `frontend/Dockerfile`, `frontend/docker/nginx/health.conf` | `ubi10/nginx-126` + `dist/`, Health-Endpoint `/actuator/health` |

Nicht als Image: `pentaho` (Jobs werden heute per `oc rsync` in den Carte-Pod kopiert – kann im städtischen GitLab bleiben,
oder später ein eigenes Image `FROM <Carte-Image>` + `COPY jobs files`), `loadtest`, `stack`.

## Offene Punkte vor dem ersten Lauf

1. **Maven-Build in GitHub**: Alle Anwendungen bauen ohne städtisches Artifactory (der Parent `de.muenchen:muenchen-pom` ist entfernt, GeoTools kommt aus dem OSGeo-Repository im `pom.xml`). Lokal mit `-DskipTests` geprüft; die Tests mit Testcontainers müssen im ersten Workflow-Lauf noch zeigen, dass sie auf GitHub-Runnern laufen.
2. **Sichtbarkeit der Packages**: ghcr-Packages nach dem ersten Push auf „public“ stellen, dann braucht die Stadt keine Zugangsdaten zum Pullen.

## Pullen und Deployen in der Stadt

Die OpenShift-Umgebungen der Stadt holen die Images direkt von ghcr.io, wie das [API-Gateway](https://github.com/it-at-m/helm-charts/tree/main/charts/refarch-gateway). Jede Umgebung
verwendet den gleichnamigen Tag (`dev`, `test`, `demo`, `prod`). Ein ImageStream importiert ihn regelmäßig und rollt
bei einem neuen Image automatisch aus (Helm-Values im städtischen Repository `isi-infrastructure-helm`).

- `dev` setzt jeder Build von `main`.
- `test`, `demo` und `prod` setzt der Workflow _retag-image_ (_Actions_ → _retag-image_ → _Run workflow_): Module,
  vorhandener Tag (z. B. `dev`, `test` oder eine Release-Version `1.2.3`) und Ziel-Umgebung angeben.

### Feature-Branch vor dem Merge deployen

Für einen Feature-Branch baut GitHub nur auf Anforderung ein Image: unter _Actions_ → _build_ → _Run workflow_ den
Branch auswählen und die gewünschten Anwendungen angeben. Das Image bekommt den Branchnamen als Tag, z. B.
`ghcr.io/it-at-m/isi/backend:ISI2-208`. Zeichen, die in Tags nicht erlaubt sind (etwa `/`), werden zu `-`. Branches mit
den Namen `main`, `dev`, `test`, `demo`, `prod`, `latest` oder einer Versionsnummer lehnt der Workflow ab, damit keine
offiziellen Images überschrieben werden. Danach setzt _retag-image_ den Branch-Tag als `dev`; der nächste Build von
`main` überschreibt `dev` wieder.

Secrets, die ConfigMap `isi-frontend-<env>` und der CA-Truststore-Mount bleiben unverändert.

Die Spring-Profile der Umgebungen (`application-dev.yml`, `-kon.yml`, `-demo.yml`, `-prod.yml`) liegen wie beim
Reporting im Image und enthalten nur Einstellungen, die für jede Installation gleich sind. Umgebungsabhängige Werte
(Hosts, URLs, Mail-Empfänger, S3-Bucket, Metabase-Reports) setzen die Helm-Values als Umgebungsvariablen, Passwörter und
Schlüssel die Secrets.

Die Stammdaten-CSVs sind nicht öffentlich und kommen als ConfigMap nach `/deployments/stammdaten/csv`. Damit das
Backend sie im Klassenpfad findet, startet es über den `PropertiesLauncher` von Spring Boot. Das lässt sich im
Red-Hat-OpenJDK-Image allein mit Umgebungsvariablen einstellen:

```yaml
JAVA_MAIN_CLASS: "org.springframework.boot.loader.launch.PropertiesLauncher"
JAVA_CLASSPATH: "/deployments/application.jar"
JAVA_OPTS_APPEND: "-Dloader.path=/deployments/stammdaten"
```

Alternativen, falls sich die Rahmenbedingungen ändern: ein Proxy-Cache für `ghcr.io/it-at-m/isi` in der internen
Registry, oder die Cluster ziehen direkt von ghcr.io.

## Empfehlung zur Absicherung

- Images per Digest deployen (`@sha256:…`) oder zumindest unveränderliche Versions-Tags, nicht `:latest`.
- Build-Provenance/SBOM aus GitHub (`actions/attest-build-provenance`) und in der Stadt mit `gh attestation verify` bzw. `cosign` prüfen, bevor kopiert wird.
- Branch-Protection auf `main` und Schutz der Release-Tags (`<app>-<version>`), damit nur Maintainer Release-Images erzeugen.
