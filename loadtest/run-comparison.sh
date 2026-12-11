#!/usr/bin/env bash
# Lasttest-Vergleich ISI: baut Backend und Reporting-EAI aus zwei Git-Ständen, lässt denselben Lasttest
# nacheinander gegen beide Varianten laufen und vergleicht die Ergebnisse.
#
#   bash run-comparison.sh            # alles: fetch, build, base, opt, compare
#   bash run-comparison.sh build      # nur neuesten Stand holen und Images bauen
#   bash run-comparison.sh build-config  # nur Konfiguration und k6-Skripte neu einbauen (ohne Maven)
#   bash run-comparison.sh run base   # nur einen Lauf (base oder opt)
#   bash run-comparison.sh compare    # nur Ergebnisse vergleichen
#   bash run-comparison.sh dev        # nur dev testen und Bericht erzeugen (results/base/bericht.md), kein Vergleich
#   bash run-comparison.sh report base  # Bericht für einen vorhandenen Lauf neu erzeugen
#   bash run-comparison.sh down       # Umgebung stoppen und aufräumen
#
# Container-Engine: wird automatisch erkannt (docker, sonst podman). Erzwingen mit CONTAINER_ENGINE=podman.
set -euo pipefail

# Verhindert, dass Git Bash unter Windows Container-Pfade wie /results in Windows-Pfade umschreibt.
export MSYS_NO_PATHCONV=1

# Unter Git Bash liefert "pwd -W" einen Pfad wie C:/..., den auch native Programme (git, docker, podman) verstehen.
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && (pwd -W 2>/dev/null || pwd))"
cd "$SCRIPT_DIR"

# Proxy der Stadt München für Downloads (Maven Central, GitHub, Container-Registries).
# Proxy setzen (z. B. im Stadtnetz): LOADTEST_PROXY=http://host:port, Standard ist ohne Proxy
LOADTEST_PROXY="${LOADTEST_PROXY-}"
if [[ -n "$LOADTEST_PROXY" ]]; then
    export HTTPS_PROXY="$LOADTEST_PROXY"
    export HTTP_PROXY="$LOADTEST_PROXY"
    # curl und git lesen teils nur die kleingeschriebenen Variablen.
    export https_proxy="$HTTPS_PROXY" http_proxy="$HTTP_PROXY"
    # Die Health-Checks gehen an localhost und laufen deshalb nicht über den Proxy.
    export NO_PROXY="${NO_PROXY:+$NO_PROXY,}localhost,127.0.0.1,.muenchen.de"
    export no_proxy="$NO_PROXY"
fi

BACKEND_REPO="${BACKEND_REPO:-$SCRIPT_DIR/../backend}"
REPORTING_REPO="${REPORTING_REPO:-$SCRIPT_DIR/../reporting-eai}"

# Verglichene Stände. Vor jedem Build wird der neueste Stand vom Remote geholt und origin/<branch> gebaut.
# Im Monorepo liegen Backend und Reporting-EAI im selben Repository. Für einen Vergleich zweier Stände
# BASE_*_REF und/oder OPT_*_REF auf Commits, Tags oder Branches setzen, z. B. BASE_BACKEND_REF=v1.2.0.
# "run-comparison.sh dev" testet nur den Stand der Variante base.
REMOTE="${REMOTE:-origin}"
BASE_BACKEND_BRANCH="${BASE_BACKEND_BRANCH:-main}"
OPT_BACKEND_BRANCH="${OPT_BACKEND_BRANCH:-main}"
BASE_BACKEND_REF="${BASE_BACKEND_REF-}"
BASE_REPORTING_BRANCH="${BASE_REPORTING_BRANCH:-main}"
OPT_REPORTING_BRANCH="${OPT_REPORTING_BRANCH:-main}"
# FETCH=false baut ohne vorheriges "git fetch" (z. B. offline).
FETCH="${FETCH:-true}"
# Mit *_REF lässt sich statt origin/<branch> ein beliebiger Stand bauen, z. B. ein lokaler Branch oder ein Commit-Hash.

# Diese Variablen werden an k6 weitergereicht, wenn sie gesetzt sind.
K6_VARIABLES=(SUCHE_VUS BEARBEITUNG_VUS STATUS_VUS INFRASTRUKTUR_VUS RAMP_UP DURATION SEED_BAUVORHABEN POLYGON_POINTS LOG_ERRORS)

log() { printf '\n\033[1;34m==> %s\033[0m\n' "$*"; }
fail() { printf '\n\033[1;31mFehler: %s\033[0m\n' "$*" >&2; exit 1; }

detect_engine() {
    if [[ -n "${CONTAINER_ENGINE:-}" ]]; then
        ENGINE="$CONTAINER_ENGINE"
    elif command -v docker >/dev/null 2>&1 && docker info >/dev/null 2>&1; then
        ENGINE=docker
    elif command -v podman >/dev/null 2>&1; then
        ENGINE=podman
    else
        fail "Weder docker noch podman gefunden bzw. gestartet."
    fi
    if [[ "$ENGINE" == docker ]]; then
        COMPOSE=(docker compose)
    elif podman compose version >/dev/null 2>&1; then
        COMPOSE=(podman compose)
    elif command -v podman-compose >/dev/null 2>&1; then
        COMPOSE=(podman-compose)
    else
        fail "Für podman wird 'podman compose' oder 'podman-compose' benötigt."
    fi
    echo "Container-Engine: $ENGINE, Compose: ${COMPOSE[*]}"
}

compose() { "${COMPOSE[@]}" -f "$SCRIPT_DIR/compose.yaml" "$@"; }

branch_of() {
    case "$1-$2" in
        backend-base) echo "$BASE_BACKEND_BRANCH" ;;
        backend-opt) echo "$OPT_BACKEND_BRANCH" ;;
        reporting-base) echo "$BASE_REPORTING_BRANCH" ;;
        reporting-opt) echo "$OPT_REPORTING_BRANCH" ;;
    esac
}

# Liefert den zu bauenden Stand: ein explizit gesetztes *_REF, sonst <remote>/<branch>.
ref_of() {
    local override
    case "$1-$2" in
        backend-base) override="${BASE_BACKEND_REF:-}" ;;
        backend-opt) override="${OPT_BACKEND_REF:-}" ;;
        reporting-base) override="${BASE_REPORTING_REF:-}" ;;
        reporting-opt) override="${OPT_REPORTING_REF:-}" ;;
    esac
    if [[ -n "$override" ]]; then
        echo "$override"
    else
        echo "$REMOTE/$(branch_of "$1" "$2")"
    fi
}

repo_of() { [[ "$1" == backend ]] && echo "$BACKEND_REPO" || echo "$REPORTING_REPO"; }

# Holt den neuesten Stand der verglichenen Branches. Arbeitsverzeichnis und ausgecheckter Branch bleiben unverändert,
# es werden nur die Remote-Tracking-Branches (origin/...) aktualisiert.
fetch_latest() {
    [[ "$FETCH" == true ]] || {
        echo "FETCH=false: verwende den vorhandenen Stand der Remote-Tracking-Branches."
        return 0
    }
    local app repo
    for app in backend reporting; do
        repo="$(repo_of "$app")"
        log "Hole neuesten Stand von $(branch_of "$app" base) und $(branch_of "$app" opt) ($repo)"
        git -C "$repo" fetch --quiet "$REMOTE" "$(branch_of "$app" base)" "$(branch_of "$app" opt)" ||
            fail "git fetch in $repo fehlgeschlagen (Netzwerk/VPN oder Branch auf dem Remote gelöscht?). Ohne Fetch bauen: FETCH=false"
    done
}

# Warnt, wenn ein lokaler Branch Commits enthält, die noch nicht gepusht sind und deshalb nicht gebaut werden.
warn_unpushed() {
    local app="$1" variant="$2" repo branch ahead
    repo="$(repo_of "$app")"
    branch="$(branch_of "$app" "$variant")"
    [[ "$(ref_of "$app" "$variant")" == "$REMOTE/$branch" ]] || return 0
    git -C "$repo" rev-parse --verify --quiet "refs/heads/$branch" >/dev/null || return 0
    ahead="$(git -C "$repo" rev-list --count "$REMOTE/$branch..$branch")"
    if [[ "$ahead" -gt 0 ]]; then
        printf '\033[1;33mWarnung: Der lokale Branch %s in %s hat %s noch nicht gepushte Commit(s).\n' "$branch" "$repo" "$ahead"
        printf 'Gebaut wird %s/%s ohne diese Commits. Pushen oder lokal bauen mit %s_%s_REF=%s\033[0m\n' \
            "$REMOTE" "$branch" "${variant^^}" "${app^^}" "$branch"
        git -C "$repo" log --oneline "$REMOTE/$branch..$branch" | sed 's/^/  /'
    fi
}

# Maven im Build-Container nutzt keine Proxy-Umgebungsvariablen. Ist MAVEN_PROXY (oder HTTPS_PROXY/HTTP_PROXY)
# gesetzt, z. B. MAVEN_PROXY=http://user:passwort@proxy.example:8080, wird er als Build-Argument übergeben und im
# Containerfile in eine Maven-Proxy-Konfiguration (settings.xml) umgesetzt.
maven_proxy_args() {
    MAVEN_PROXY_BUILD_ARGS=()
    local url="${MAVEN_PROXY:-${HTTPS_PROXY:-${https_proxy:-${HTTP_PROXY:-${http_proxy:-}}}}}"
    [[ -n "$url" ]] || return 0
    local rest="${url#*://}" userinfo="" host port user="" pass=""
    rest="${rest%%/*}"
    if [[ "$rest" == *@* ]]; then
        userinfo="${rest%@*}"
        rest="${rest##*@}"
        user="${userinfo%%:*}"
        [[ "$userinfo" == *:* ]] && pass="${userinfo#*:}"
    fi
    host="${rest%:*}"
    port="${rest##*:}"
    [[ "$port" == "$rest" ]] && port=80
    local no_proxy="${MAVEN_NON_PROXY_HOSTS:-${NO_PROXY:-${no_proxy:-localhost}}}"
    no_proxy="${no_proxy//,/|}"
    no_proxy="${no_proxy// /}"
    # Maven erwartet Platzhalter (*.muenchen.de) statt führendem Punkt (.muenchen.de).
    no_proxy="$(sed -E 's/(^|\|)\./\1*./g' <<<"$no_proxy")"
    # Prozent-kodierte Zugangsdaten (z. B. %40 für @) für Maven dekodieren.
    user="$(printf '%b' "${user//%/\\x}")"
    pass="$(printf '%b' "${pass//%/\\x}")"
    echo "Maven-Proxy für den Build: $host:$port${user:+ (Benutzer $user)}"
    MAVEN_PROXY_BUILD_ARGS=(--build-arg "MAVEN_PROXY_HOST=$host" --build-arg "MAVEN_PROXY_PORT=$port"
        --build-arg "MAVEN_PROXY_USER=$user" --build-arg "MAVEN_PROXY_PASSWORD=$pass"
        --build-arg "MAVEN_NON_PROXY_HOSTS=$no_proxy")
}

# Exportiert den Git-Stand in ein eigenes Verzeichnis (ohne den Arbeitsstand des Repos zu verändern) und baut das Image.
build_app() {
    local app="$1" variant="$2"
    local repo ref context commit
    repo="$(repo_of "$app")"
    ref="$(ref_of "$app" "$variant")"
    context="$SCRIPT_DIR/.work/$app-$variant"
    git -C "$repo" rev-parse --verify --quiet "$ref^{commit}" >/dev/null || fail "Ref '$ref' existiert in $repo nicht."
    commit="$(git -C "$repo" rev-parse --short "$ref^{commit}")"
    warn_unpushed "$app" "$variant"
    log "Baue $app ($variant) aus $ref ($commit: $(git -C "$repo" log -1 --format=%s "$ref"))"
    rm -rf "$context"
    mkdir -p "$context"
    # "<ref>:<unterordner>" exportiert nur den Ordner der Anwendung. Im Monorepo ist das z. B. backend/,
    # in einem eigenständigen Repository ist der Präfix leer und es wird das ganze Repository exportiert.
    git -C "$repo" archive --format=tar "$ref:$(git -C "$repo" rev-parse --show-prefix)" | (cd "$context" && tar -x)
    # Das Label hält fest, welcher Stand im Image steckt (für Bericht und Vergleich, auch nach späteren Fetches).
    maven_proxy_args
    "$ENGINE" build -f "images/$app/Containerfile" "${MAVEN_PROXY_BUILD_ARGS[@]}" --label "isi.loadtest.source=$ref ($commit)" \
        -t "localhost/isi-loadtest-$app-app:$variant" "$context"
    rm -rf "$context"
}

# Liefert den im Image hinterlegten Stand (Label aus build_app).
built_of() {
    local source
    source="$("$ENGINE" image inspect -f '{{ index .Config.Labels "isi.loadtest.source" }}' \
        "localhost/isi-loadtest-$1:$2" 2>/dev/null || true)"
    if [[ -n "$source" && "$source" != "<no value>" ]]; then
        echo "$source"
    else
        echo "Stand unbekannt (Image ohne Herkunftsangabe, bitte neu bauen)"
    fi
}

# Legt die Lasttest-Konfiguration als dünne Schicht über die App-Images. Schnell, kein Maven-Build.
build_config() {
    local app variant profiles variants=("$@")
    [[ ${#variants[@]} -gt 0 ]] || variants=(base opt)
    for variant in "${variants[@]}"; do
        for app in backend reporting; do
            # Das Backend braucht echte Tokens (Rollen/Authorities), die Reporting-EAI wird ohne Security betrieben.
            [[ "$app" == backend ]] && profiles=loadtest || profiles=loadtest,no-security
            "$ENGINE" build -f images/Containerfile.config \
                --build-arg "BASE_IMAGE=localhost/isi-loadtest-$app-app:$variant" --build-arg "APP=$app" \
                --build-arg "PROFILES=$profiles" -t "localhost/isi-loadtest-$app:$variant" images
        done
    done
}

build_helpers() {
    log "Baue Hilfs-Images (OAuth2-Mock, Pentaho-Stub, k6)"
    "$ENGINE" build -f images/oauth/Containerfile -t localhost/isi-loadtest-oauth:latest images/oauth
    "$ENGINE" build -f images/pentaho-stub/Containerfile -t localhost/isi-loadtest-pentaho-stub:latest images/pentaho-stub
    "$ENGINE" build -f images/k6/Containerfile -t localhost/isi-loadtest-k6:latest .
}

build() {
    fetch_latest
    build_helpers
    for variant in base opt; do
        build_app backend "$variant"
        build_app reporting "$variant"
    done
    log "Lege Lasttest-Konfiguration über die Images"
    build_config
}

wait_for() {
    local label="$1" timeout="$2"
    shift 2
    printf 'Warte auf %s ' "$label"
    for ((i = 0; i < timeout; i += 3)); do
        if "$@" >/dev/null 2>&1; then
            echo " bereit"
            return 0
        fi
        printf '.'
        sleep 3
    done
    echo
    return 1
}

start_stats() {
    local file="$1"
    echo "time;name;mem;cpu" >"$file"
    (
        while true; do
            "$ENGINE" stats --no-stream --format '{{.Name}};{{.MemUsage}};{{.CPUPerc}}' \
                isi-lt-backend isi-lt-reporting isi-lt-elasticsearch isi-lt-db-backend isi-lt-db-reporting 2>/dev/null |
                sed "s/^/$(date +%H:%M:%S);/" >>"$file" || true
            sleep 5
        done
    ) &
    STATS_PID=$!
}

# Summiert in Prometheus-Text (stdin) alle Werte einer Metrik, optional nur Zeilen mit einem bestimmten Label-Teilstring.
metric_sum() {
    awk -v name="$1" -v filter="${2:-}" '
        index($0, name) == 1 {
            rest = substr($0, length(name) + 1, 1)
            if (rest != "{" && rest != " ") next
            if (filter != "" && index($0, filter) == 0) next
            sum += $NF; found = 1
        }
        END { if (found) printf "%.3f", sum }'
}

# Schreibt alle 5 Sekunden die wichtigsten JVM- und Pool-Werte von Backend und Reporting-EAI mit (Zeitverlauf für den Bericht).
start_jvm_timeline() {
    local file="$1"
    echo "time;app;heap_mb;old_gen_mb;gc_pause_s;gc_count;threads;db_active;db_pending;db_max" >"$file"
    (
        while true; do
            for target in backend=http://localhost:8080 reporting=http://localhost:8088; do
                local metrics app="${target%%=*}" url="${target#*=}"
                metrics="$(curl -fs --max-time 4 "$url/actuator/metrics" 2>/dev/null)" || continue
                {
                    printf '%s;%s' "$(date +%H:%M:%S)" "$app"
                    printf ';%s' \
                        "$(metric_sum jvm_memory_used_bytes 'area="heap"' <<<"$metrics" | awk '{printf "%.1f", $1/1048576}')" \
                        "$(metric_sum jvm_memory_used_bytes 'Old Gen' <<<"$metrics" | awk '{printf "%.1f", $1/1048576}')" \
                        "$(metric_sum jvm_gc_pause_seconds_sum <<<"$metrics")" \
                        "$(metric_sum jvm_gc_pause_seconds_count <<<"$metrics")" \
                        "$(metric_sum jvm_threads_live_threads <<<"$metrics")" \
                        "$(metric_sum hikaricp_connections_active <<<"$metrics")" \
                        "$(metric_sum hikaricp_connections_pending <<<"$metrics")" \
                        "$(metric_sum hikaricp_connections_max <<<"$metrics")"
                    printf '\n'
                } >>"$file"
            done
            sleep 5
        done
    ) &
    TIMELINE_PID=$!
}

stop_stats() {
    [[ -n "${STATS_PID:-}" ]] && kill "$STATS_PID" 2>/dev/null || true
    [[ -n "${TIMELINE_PID:-}" ]] && kill "$TIMELINE_PID" 2>/dev/null || true
    true
}

find_python() {
    local candidate
    for candidate in python3 python py; do
        if command -v "$candidate" >/dev/null 2>&1 && "$candidate" -c "import sys" >/dev/null 2>&1; then
            echo "$candidate"
            return 0
        fi
    done
    return 1
}

run_variant() {
    local variant="$1"
    [[ "$variant" == base || "$variant" == opt ]] || fail "Variante muss 'base' oder 'opt' sein."
    local results="$SCRIPT_DIR/results/$variant"
    export BACKEND_IMAGE="localhost/isi-loadtest-backend:$variant"
    export REPORTING_IMAGE="localhost/isi-loadtest-reporting:$variant"

    log "Lauf '$variant': Backend $(built_of backend "$variant"), Reporting $(built_of reporting "$variant")"
    rm -rf "$results"
    mkdir -p "$results"
    echo "Backend $(built_of backend "$variant"), Reporting $(built_of reporting "$variant")" >"$results/variante.txt"
    # Laufparameter für den Bericht (Standardwerte wie in k6/loadtest.js und compose.yaml).
    cat >"$results/run-info.json" <<EOF2
{
  "variant": "$variant",
  "backend": "$(built_of backend "$variant")",
  "reporting": "$(built_of reporting "$variant")",
  "suche_vus": ${SUCHE_VUS:-15},
  "bearbeitung_vus": ${BEARBEITUNG_VUS:-6},
  "status_vus": ${STATUS_VUS:-4},
  "infrastruktur_vus": ${INFRASTRUKTUR_VUS:-4},
  "ramp_up": "${RAMP_UP:-1m}",
  "duration": "${DURATION:-10m}",
  "backend_mem": "${BACKEND_MEM:-1536m}",
  "backend_cpus": "${BACKEND_CPUS:-2}",
  "reporting_mem": "${REPORTING_MEM:-768m}",
  "reporting_cpus": "${REPORTING_CPUS:-1.5}",
  "polygon_points": ${POLYGON_POINTS:-1500},
  "engine": "$ENGINE",
  "started": "$(date '+%Y-%m-%d %H:%M')"
}
EOF2

    compose down -v --remove-orphans >/dev/null 2>&1 || compose down -v >/dev/null 2>&1 || true
    compose up -d db-backend db-reporting elasticsearch mailpit pentaho-stub oauth
    wait_for "Postgres (Backend)" 120 "$ENGINE" exec isi-lt-db-backend pg_isready -U isidbuser -d isi || fail "Postgres (Backend) startet nicht."
    wait_for "Postgres (Reporting)" 120 "$ENGINE" exec isi-lt-db-reporting pg_isready -U isidbuser -d isi_reporting || fail "Postgres (Reporting) startet nicht."
    wait_for "Elasticsearch" 240 curl -fsu elastic:changeme "http://localhost:9200/_cluster/health?wait_for_status=yellow&timeout=2s" || fail "Elasticsearch startet nicht."
    wait_for "OAuth2-Mock" 120 curl -fs http://localhost:8090/isi/.well-known/openid-configuration || fail "OAuth2-Mock startet nicht."

    compose up -d reporting
    wait_for "Reporting-EAI" 300 curl -fs http://localhost:8088/actuator/health || {
        "$ENGINE" logs isi-lt-reporting | tail -50
        fail "Reporting-EAI startet nicht."
    }
    compose up -d backend
    wait_for "Backend" 400 curl -fs http://localhost:8080/actuator/health || {
        "$ENGINE" logs isi-lt-backend | tail -80
        fail "Backend startet nicht."
    }
    echo "Spiele zusätzliche Stammdaten ein (sql/backend-stammdaten.sql)"
    "$ENGINE" exec -i isi-lt-db-backend psql -q -v ON_ERROR_STOP=1 -U isidbuser -d isi <sql/backend-stammdaten.sql ||
        fail "Stammdaten konnten nicht eingespielt werden."

    # Podman reicht einen Firmen-Proxy (HTTP(S)_PROXY) auch an k6 weiter. k6 spricht aber nur mit den Containern im
    # Netz isi-loadtest, die der Proxy nicht kennt (HTTP 502). Deshalb werden sie vom Proxy ausgenommen.
    local k6_no_proxy="backend,reporting,oauth,elasticsearch,mailpit,pentaho-stub,localhost,127.0.0.1"
    local k6_env=(-e "VARIANT=$variant" -e "NO_PROXY=$k6_no_proxy" -e "no_proxy=$k6_no_proxy")
    for name in "${K6_VARIABLES[@]}"; do
        [[ -n "${!name:-}" ]] && k6_env+=(-e "$name=${!name}")
    done

    log "Starte Lasttest ($variant)"
    start_stats "$results/container-stats.csv"
    start_jvm_timeline "$results/jvm-timeline.csv"
    trap stop_stats EXIT
    "$ENGINE" rm -f isi-lt-k6 >/dev/null 2>&1 || true
    local exit_code=0
    "$ENGINE" run --name isi-lt-k6 --network isi-loadtest "${k6_env[@]}" localhost/isi-loadtest-k6:latest \
        run --quiet loadtest.js || exit_code=$?
    stop_stats
    # Serverseitige Metriken am Ende des Tests (u. a. Antwortzeiten und Statuscodes pro URI aus Spring).
    curl -fs http://localhost:8080/actuator/metrics >"$results/backend-metrics.txt" 2>/dev/null || true
    curl -fs http://localhost:8088/actuator/metrics >"$results/reporting-metrics.txt" 2>/dev/null || true

    "$ENGINE" cp isi-lt-k6:/results/summary.json "$results/summary.json" || echo "Keine summary.json erzeugt."
    "$ENGINE" logs isi-lt-k6 >"$results/k6.log" 2>&1 || true
    "$ENGINE" logs isi-lt-backend >"$results/backend.log" 2>&1 || true
    "$ENGINE" logs isi-lt-reporting >"$results/reporting.log" 2>&1 || true
    # Zustand des Backends am Testende: Ein Ausfall (z. B. OOM-Kill) macht den Lauf ungültig, siehe tools/report.py.
    "$ENGINE" inspect -f '{{.State.Status}};{{.State.ExitCode}};{{.State.OOMKilled}};{{.RestartCount}}' isi-lt-backend \
        >"$results/backend-state.txt" 2>/dev/null || true
    if ! grep -q '^running;' "$results/backend-state.txt" 2>/dev/null; then
        printf '\n\033[1;31mWarnung: Das Backend lief am Testende nicht mehr (%s). Der Lauf ist ungültig.\033[0m\n' \
            "$(cat "$results/backend-state.txt" 2>/dev/null)"
    fi
    "$ENGINE" rm -f isi-lt-k6 >/dev/null 2>&1 || true

    if [[ "${KEEP_RUNNING:-false}" != true ]]; then
        compose down -v --remove-orphans || compose down -v || true
    fi
    [[ $exit_code -eq 0 || $exit_code -eq 99 ]] || fail "k6 ist mit Code $exit_code beendet worden (siehe $results/k6.log)."
    report "$variant"
    log "Ergebnisse von '$variant' liegen in $results (Bericht: bericht.md)"
}

# Erzeugt den Bericht für einen einzelnen Lauf: Wo hat dieser Stand unter Last Probleme?
report() {
    local variant="${1:-base}" python
    python="$(find_python)" || fail "Python 3 wird für den Bericht benötigt."
    "$python" tools/report.py "results/$variant"
}

compare() {
    local python
    python="$(find_python)" || fail "Python 3 wird für den Vergleich benötigt."
    "$python" tools/compare.py results/base results/opt
}

main() {
    local command="${1:-all}"
    case "$command" in
        all)
            detect_engine
            build
            run_variant base
            run_variant opt
            compare
            ;;
        build) detect_engine && build ;;
        build-config) detect_engine && build_helpers && build_config ;;
        run) detect_engine && run_variant "${2:-}" ;;
        compare) compare ;;
        dev)
            # Nur den aktuellen Stand von dev testen und den Bericht erzeugen, ohne Vergleich.
            BASE_BACKEND_REF=""
            detect_engine
            fetch_latest
            build_helpers
            build_app backend base
            build_app reporting base
            build_config base
            run_variant base
            ;;
        report) report "${2:-base}" ;;
        down) detect_engine && { compose down -v --remove-orphans || compose down -v; } ;;
        *) fail "Unbekannter Befehl '$command'. Erlaubt: all, dev, build, build-config, run <base|opt>, report [base|opt], compare, down" ;;
    esac
}

main "$@"
