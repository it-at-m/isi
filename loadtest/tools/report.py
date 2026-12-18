#!/usr/bin/env python3
"""Erzeugt den Bericht für einen einzelnen Lasttest-Lauf: Wo hat dieser Stand unter Last Probleme?

Aufruf: python tools/report.py results/base
Schreibt results/<variante>/bericht.md. Benötigt nur die Python-Standardbibliothek.
"""
import csv
import json
import re
import sys
from collections import Counter, OrderedDict
from pathlib import Path

# Bewertungsschwellen (werden im Bericht erklärt)
P95_YELLOW_MS, P95_RED_MS = 1000, 3000
ERROR_RED = 0.01
GC_YELLOW, GC_RED = 0.05, 0.10
HEAP_YELLOW, HEAP_RED = 0.75, 0.90
CONTAINER_YELLOW = 0.95
OLD_GEN_GROWTH_YELLOW = 0.25
DB_PENDING_RED_SHARE = 0.10

RED, YELLOW, GREEN = "🔴", "🟡", "🟢"
SEVERITY_ORDER = {RED: 0, YELLOW: 1, GREEN: 2}

ENDPOINT_LABELS = OrderedDict([
    ("suche_vorschlag", "Suche: Suchvorschläge"),
    ("suche_entitaeten", "Suche: Ergebnisliste"),
    ("bauvorhaben_create", "Bauvorhaben anlegen"),
    ("bauvorhaben_get", "Bauvorhaben laden"),
    ("bauvorhaben_update", "Bauvorhaben ändern"),
    ("bauvorhaben_abfragen", "Bauvorhaben: verknüpfte Abfragen"),
    ("bauvorhaben_infrastruktur", "Bauvorhaben: verknüpfte Einrichtungen"),
    ("abfrage_create", "Abfrage anlegen"),
    ("abfrage_get", "Abfrage laden"),
    ("abfrage_patch_angelegt", "Abfrage ändern (Status angelegt)"),
    ("abfrage_patch_sachbearbeitung", "Abfrage speichern (Sachbearbeitung, mit Bedarfsberechnung)"),
    ("abfrage_transitions", "Abfrage: mögliche Statusübergänge"),
    ("status_freigabe", "Status: Freigabe"),
    ("status_in-bearbeitung-setzen", "Status: in Bearbeitung setzen"),
    ("status_verschicken-der-stellungnahme", "Status: Stellungnahme verschicken"),
    ("status_zurueck-an-sachbearbeitung", "Status: zurück an Sachbearbeitung"),
    ("status_erledigt-ohne-fachreferat", "Status: erledigt ohne Fachreferat"),
    ("status_erneute-bearbeitung-sachbearbeitung", "Status: erneute Bearbeitung"),
    ("infrastruktur_create", "Einrichtung anlegen"),
    ("infrastruktur_get", "Einrichtung laden"),
    ("infrastruktur_update", "Einrichtung ändern"),
    ("infrastruktur_delete", "Einrichtung löschen"),
])

# Objektvergleich: fachliche Objekte und die Endpunkte, die zu ihnen gehören (wie objektOf in k6/lib/api.js).
OBJEKTE = OrderedDict([
    ("abfrage", "Abfragen"),
    ("bauvorhaben", "Bauvorhaben"),
    ("infrastruktur", "Infrastruktureinrichtungen"),
])


def objekt_of(endpoint):
    if endpoint.startswith("status_"):
        return "abfrage"
    prefix = endpoint.split("_")[0]
    return prefix if prefix in OBJEKTE else None


# ---------------------------------------------------------------------------------------------------------------------
# Einlesen
# ---------------------------------------------------------------------------------------------------------------------

def read_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8")) if path.exists() else None


def metric(summary, name, stat):
    return summary["metrics"].get(name, {}).get("values", {}).get(stat) if summary else None


def check_counts(group, counts=None):
    counts = {} if counts is None else counts
    for check in group.get("checks", []):
        name = check["name"].split(" ")[0]
        passes, fails = counts.get(name, (0, 0))
        counts[name] = (passes + check["passes"], fails + check["fails"])
    for subgroup in group.get("groups", []):
        check_counts(subgroup, counts)
    return counts


def objekt_stats(summary):
    """Kennzahlen je fachlichem Objekt für den Objektvergleich.

    Seit dem objekt-Tag weist k6 Requests, Antwortzeiten und Fehler je Objekt direkt aus. Bei älteren Läufen werden
    Requests, Fehler und die mittlere Antwortzeit aus den Werten je Endpunkt zusammengerechnet; Median und p95 lassen
    sich daraus nicht bilden und bleiben leer.
    """
    calls = check_counts(summary["root_group"])
    stats = OrderedDict()
    for objekt in OBJEKTE:
        endpoints = {name: passes + fails for name, (passes, fails) in calls.items() if objekt_of(name) == objekt}
        count = sum(endpoints.values())
        fails = sum(calls[name][1] for name in endpoints)
        weighted = [(metric(summary, f"http_req_duration{{name:{name}}}", "avg"), n) for name, n in endpoints.items()]
        weighted = [(avg, n) for avg, n in weighted if avg is not None]
        tagged = f"http_req_duration{{objekt:{objekt}}}"
        requests = metric(summary, f"http_reqs{{objekt:{objekt}}}", "count")
        failed = metric(summary, f"http_req_failed{{objekt:{objekt}}}", "rate")
        stats[objekt] = {
            "requests": requests if requests is not None else count,
            "angelegt": endpoints.get(f"{objekt}_create", 0),
            "avg": metric(summary, tagged, "avg")
                   or (sum(a * n for a, n in weighted) / sum(n for _, n in weighted) if weighted else None),
            "med": metric(summary, tagged, "med"),
            "p95": metric(summary, tagged, "p(95)"),
            "max": metric(summary, tagged, "max"),
            "failed": failed if failed is not None else (fails / count if count else None),
        }
    return stats


def read_timeline(path: Path):
    rows = {"backend": [], "reporting": []}
    if not path.exists():
        return rows
    with open(path, encoding="utf-8") as file:
        for row in csv.DictReader(file, delimiter=";"):
            parsed = {"time": row["time"]}
            for key, value in row.items():
                if key not in ("time", "app"):
                    try:
                        parsed[key] = float(value) if value not in ("", None) else None
                    except ValueError:
                        parsed[key] = None
            rows.setdefault(row["app"], []).append(parsed)
    return rows


def read_prometheus(path: Path):
    """Liefert [(name, labels, value)] aus einer Prometheus-Textausgabe."""
    entries = []
    if not path.exists():
        return entries
    pattern = re.compile(r'^([a-zA-Z_:][a-zA-Z0-9_:]*)(\{(.*)\})?\s+(\S+)')
    label_pattern = re.compile(r'(\w+)="((?:[^"\\]|\\.)*)"')
    for line in path.read_text(encoding="utf-8", errors="replace").splitlines():
        if line.startswith("#"):
            continue
        match = pattern.match(line)
        if not match:
            continue
        try:
            value = float(match.group(4))
        except ValueError:
            continue
        labels = dict(label_pattern.findall(match.group(3) or ""))
        entries.append((match.group(1), labels, value))
    return entries


def backend_outage(directory: Path):
    """Erkennt, ob das Backend vor dem Testende ausgefallen ist. Liefert None oder Angaben zum Ausfall.

    Grundlage ist der Container-Zustand am Testende und, auch für ältere Läufe, der Zeitverlauf: Liefert das Backend
    deutlich früher keine Metriken mehr als die Reporting-EAI, war es nicht mehr erreichbar.
    """
    state = {}
    path = directory / "backend-state.txt"
    if path.exists():
        parts = path.read_text(encoding="utf-8").strip().split(";")
        if len(parts) == 4:
            state = dict(zip(("status", "exit_code", "oom", "restarts"), parts))
    seconds = lambda text: sum(int(part) * factor for part, factor in zip(text.split(":"), (3600, 60, 1)))
    timeline = read_timeline(directory / "jvm-timeline.csv")
    backend, reporting = timeline.get("backend", []), timeline.get("reporting", [])
    last_seen = None
    if backend and reporting and seconds(reporting[-1]["time"]) - seconds(backend[-1]["time"]) > 60:
        last_seen = backend[-1]["time"]
    stopped = bool(state) and (state["status"] != "running" or state["oom"] == "true" or state["restarts"] != "0")
    if not stopped and last_seen is None:
        return None
    return {"last_seen": last_seen, **state}


def describe_outage(outage):
    since = f" (keine Metriken mehr seit {outage['last_seen']})" if outage.get("last_seen") else ""
    if outage.get("oom") == "true" or outage.get("exit_code") == "137":
        return f"Das Backend wurde während des Tests beendet, weil der Container sein Speicherlimit erreicht hat (OOM-Kill){since}."
    if outage.get("status"):
        return f"Das Backend lief am Testende nicht mehr (Status {outage['status']}, Exit-Code {outage.get('exit_code')}){since}."
    return f"Das Backend war während des Tests nicht mehr erreichbar{since}, vermutlich ein Absturz oder OOM-Kill."


def parse_mem(text):
    match = re.match(r"\s*([\d.]+)\s*([KMGT]i?B|B|kB)", text or "")
    if not match:
        return None
    number, unit = float(match.group(1)), match.group(2).upper().replace("I", "")
    return number * {"B": 1 / 1048576, "KB": 1 / 1024, "MB": 1, "GB": 1024, "TB": 1048576}[unit]


def container_max(path: Path, name: str):
    if not path.exists():
        return None, None
    values, limit = [], None
    with open(path, encoding="utf-8") as file:
        for row in csv.DictReader(file, delimiter=";"):
            if row["name"] != name:
                continue
            used, _, total = row["mem"].partition("/")
            if parse_mem(used) is not None:
                values.append(parse_mem(used))
            limit = parse_mem(total) or limit
    return (max(values) if values else None), limit


def log_findings(path: Path):
    """Zählt Exceptions und Fehlerzeilen im Log einer Anwendung."""
    if not path.exists():
        return None
    text = path.read_text(encoding="utf-8", errors="replace")
    exceptions = Counter(re.findall(r"\b((?:[a-z][a-z0-9_]*\.)+[A-Z][A-Za-z0-9_]*(?:Exception|Error))\b", text))
    return {
        "errors": len(re.findall(r"^\S*\s*\S*\s*ERROR\b|\bERROR\s+\[", text, re.M)),
        "warnings": len(re.findall(r"^\S*\s*\S*\s*WARN\b|\bWARN\s+\[", text, re.M)),
        "oom": "OutOfMemoryError" in text,
        "exceptions": exceptions,
    }


# ---------------------------------------------------------------------------------------------------------------------
# Formatierung
# ---------------------------------------------------------------------------------------------------------------------

def num(value, digits=0, unit=""):
    if value is None:
        return "–"
    text = f"{value:,.{digits}f}".replace(",", "X").replace(".", ",").replace("X", ".")
    return f"{text} {unit}".strip()


def pct(value, digits=1):
    return "–" if value is None else num(value * 100, digits, "%")


def p95_status(value):
    if value is None:
        return GREEN
    return RED if value >= P95_RED_MS else YELLOW if value >= P95_YELLOW_MS else GREEN


def error_status(rate):
    if not rate:
        return GREEN
    return RED if rate > ERROR_RED else YELLOW


def minutes(rows):
    """Fasst die 5-Sekunden-Werte pro Minute zusammen."""
    grouped = OrderedDict()
    previous = None
    for row in rows:
        minute = row["time"][:5]
        bucket = grouped.setdefault(minute, {"heap": [], "old": [], "gc": 0.0, "pending": [], "active": [], "threads": []})
        for key, target in (("heap_mb", "heap"), ("old_gen_mb", "old"), ("db_pending", "pending"),
                            ("db_active", "active"), ("threads", "threads")):
            if row.get(key) is not None:
                bucket[target].append(row[key])
        if previous and row.get("gc_pause_s") is not None and previous.get("gc_pause_s") is not None:
            bucket["gc"] += max(0.0, row["gc_pause_s"] - previous["gc_pause_s"])
        previous = row
    return grouped


# ---------------------------------------------------------------------------------------------------------------------
# Bericht
# ---------------------------------------------------------------------------------------------------------------------

def main():
    sys.stdout.reconfigure(encoding="utf-8", errors="replace") if hasattr(sys.stdout, "reconfigure") else None
    if len(sys.argv) != 2:
        print(__doc__)
        sys.exit(1)
    directory = Path(sys.argv[1])
    summary = read_json(directory / "summary.json")
    if not summary:
        sys.exit(f"Keine summary.json in {directory}")
    info = read_json(directory / "run-info.json") or {}
    stand = (directory / "variante.txt").read_text(encoding="utf-8").strip() if (directory / "variante.txt").exists() else ""
    timeline = read_timeline(directory / "jvm-timeline.csv")
    prometheus = read_prometheus(directory / "backend-metrics.txt")
    backend_log = log_findings(directory / "backend.log")
    reporting_log = log_findings(directory / "reporting.log")
    calls = check_counts(summary["root_group"])
    duration_s = summary.get("state", {}).get("testRunDurationMs", 0) / 1000

    findings = []  # (Ampel, Bereich, Text)
    missing = []

    # --- Last und Durchsatz ----------------------------------------------------------------------------------------
    requests = metric(summary, "http_reqs", "count") or 0
    failed_rate = metric(summary, "http_req_failed", "rate") or 0
    p95_all = metric(summary, "http_req_duration", "p(95)")
    findings.append((error_status(failed_rate), "Fehler",
                     f"Fehlerquote insgesamt {pct(failed_rate, 2)} ({num(failed_rate * requests)} von {num(requests)} Requests)."))

    # --- Endpunkte -------------------------------------------------------------------------------------------------
    endpoint_rows = []
    have_endpoint_metrics = any(f"http_req_duration{{name:{n}}}" in summary["metrics"] for n in ENDPOINT_LABELS)
    if not have_endpoint_metrics:
        missing.append("Antwortzeiten pro Endpunkt (k6-Teilmetriken)")
    for name, label in ENDPOINT_LABELS.items():
        passes, fails = calls.get(name, (0, 0))
        count = passes + fails
        if not count:
            continue
        p95 = metric(summary, f"http_req_duration{{name:{name}}}", "p(95)")
        med = metric(summary, f"http_req_duration{{name:{name}}}", "med")
        worst = metric(summary, f"http_req_duration{{name:{name}}}", "max")
        rate = fails / count
        status = min(p95_status(p95), error_status(rate), key=SEVERITY_ORDER.get)
        endpoint_rows.append((status, label, count, med, p95, worst, rate))
    endpoint_rows.sort(key=lambda r: (SEVERITY_ORDER[r[0]], -(r[4] or 0)))

    # Ein Befund je Ampelfarbe statt einer Zeile pro Endpunkt; die Details stehen in der Endpunkt-Tabelle.
    def describe(row):
        _, label, count, _, p95, _, rate = row
        parts = []
        if p95 is not None and p95 >= P95_YELLOW_MS:
            parts.append(f"p95 {num(p95 / 1000, 1, 's')}")
        if rate:
            parts.append(f"{pct(rate, 2)} Fehler")
        return f"{label} ({', '.join(parts)})"

    for severity, threshold in ((RED, f"p95 ab {P95_RED_MS / 1000:.0f} s oder über {pct(ERROR_RED, 0)} Fehler"),
                                (YELLOW, f"p95 ab {P95_YELLOW_MS / 1000:.0f} s oder einzelne Fehler")):
        affected = [row for row in endpoint_rows if row[0] == severity]
        if affected:
            shown = "; ".join(describe(row) for row in affected[:3])
            more = f" und {len(affected) - 3} weitere" if len(affected) > 3 else ""
            findings.append((severity, "Antwortzeiten",
                             f"{len(affected)} von {len(endpoint_rows)} Endpunkten mit {threshold}. "
                             f"Am stärksten betroffen: {shown}{more}."))
    if endpoint_rows and all(row[0] == GREEN for row in endpoint_rows):
        findings.append((GREEN, "Antwortzeiten", f"Alle {len(endpoint_rows)} Endpunkte unter {P95_YELLOW_MS / 1000:.0f} s (p95) und ohne Fehler."))

    # --- Serverseitige Sicht (Spring http_server_requests) -----------------------------------------------------------
    server = {}
    for name, labels, value in prometheus:
        if not name.startswith("http_server_requests_seconds") or labels.get("uri", "").startswith("/actuator"):
            continue
        key = (labels.get("method", ""), labels.get("uri", ""))
        entry = server.setdefault(key, {"count": 0, "sum": 0.0, "max": 0.0, "5xx": 0, "4xx": 0})
        if name.endswith("_count"):
            entry["count"] += value
            status = labels.get("status", "")
            if status.startswith("5"):
                entry["5xx"] += value
            elif status.startswith("4"):
                entry["4xx"] += value
        elif name.endswith("_sum"):
            entry["sum"] += value
        elif name.endswith("_max"):
            entry["max"] = max(entry["max"], value)
    if not prometheus:
        missing.append("serverseitige Metriken (backend-metrics.txt)")
    server_5xx = sum(e["5xx"] for e in server.values())
    if server_5xx:
        findings.append((RED, "Server", f"Das Backend hat {num(server_5xx)} Requests mit HTTP 5xx beantwortet."))

    # --- Speicher und GC (Backend) -----------------------------------------------------------------------------------
    heap_max_used = metric(summary, "backend_heap_used_mb", "max")
    heap_limit = next((v / 1048576 for n, l, v in prometheus
                       if n == "jvm_memory_max_bytes" and "Old Gen" in l.get("id", "")), None)
    if heap_limit is None and info.get("backend_mem", "").lower().endswith("m"):
        heap_limit = int(info["backend_mem"][:-1]) * 0.75
    if heap_max_used and heap_limit:
        share = heap_max_used / heap_limit
        status = RED if share >= HEAP_RED else YELLOW if share >= HEAP_YELLOW else GREEN
        findings.append((status, "Speicher",
                         f"Heap-Spitze {num(heap_max_used, 0, 'MB')} von {num(heap_limit, 0, 'MB')} ({pct(share, 0)})"
                         + (" – der Heap ist voll ausgeschöpft." if status == RED else ".")))

    gc_pause = metric(summary, "backend_gc_pause_seconds", "value")
    gc_share = gc_pause / duration_s if gc_pause is not None and duration_s else None
    if gc_share is not None:
        status = RED if gc_share >= GC_RED else YELLOW if gc_share >= GC_YELLOW else GREEN
        findings.append((status, "Garbage Collection",
                         f"Das Backend war {pct(gc_share, 0)} der Testzeit in GC-Pausen"
                         + (" – es ist durch Speicherdruck ausgebremst." if status == RED else ".")))

    backend_minutes = minutes(timeline.get("backend", []))
    if not backend_minutes:
        missing.append("JVM-Zeitverlauf (jvm-timeline.csv)")
    else:
        old_minimums = [min(b["old"]) for b in backend_minutes.values() if b["old"]]
        if len(old_minimums) >= 6:
            third = len(old_minimums) // 3
            start = sum(old_minimums[:third]) / third
            end = sum(old_minimums[-third:]) / third
            growth = (end - start) / start if start else 0
            if growth >= OLD_GEN_GROWTH_YELLOW:
                findings.append((YELLOW, "Speicher",
                                 f"Der dauerhaft belegte Speicher (Old Gen nach GC) wächst während des Tests von "
                                 f"{num(start, 0, 'MB')} auf {num(end, 0, 'MB')} ({pct(growth, 0)}). Hinweis auf "
                                 "zurückgehaltene Objekte (Cache, Persistence Context, Leck)."))
            else:
                findings.append((GREEN, "Speicher",
                                 f"Kein Wachstum des dauerhaft belegten Speichers erkennbar ({pct(growth, 0)})."))
        pending_samples = [row["db_pending"] for row in timeline["backend"] if row.get("db_pending") is not None]
        if pending_samples:
            waiting = sum(1 for v in pending_samples if v > 0)
            share = waiting / len(pending_samples)
            pool_max = max((row["db_max"] or 0) for row in timeline["backend"])
            if waiting:
                findings.append((RED if share >= DB_PENDING_RED_SHARE else YELLOW, "Datenbank",
                                 f"In {pct(share, 0)} der Messpunkte warteten Requests auf eine freie DB-Verbindung "
                                 f"(höchstens {num(max(pending_samples))} gleichzeitig, Pool-Größe {num(pool_max)})."))
            else:
                findings.append((GREEN, "Datenbank", f"Der DB-Connection-Pool ({num(pool_max)} Verbindungen) hat gereicht."))

    container_peak, container_limit = container_max(directory / "container-stats.csv", "isi-lt-backend")
    if container_peak and container_limit and container_peak / container_limit >= CONTAINER_YELLOW:
        findings.append((YELLOW, "Container",
                         f"Der Backend-Container lag mit {num(container_peak, 0, 'MiB')} bei {pct(container_peak / container_limit, 0)} "
                         "seines Limits. In OpenShift droht dann ein OOM-Kill."))

    # --- Logs --------------------------------------------------------------------------------------------------------
    if backend_log:
        if backend_log["oom"]:
            findings.append((RED, "Fehler", "Im Backend-Log steht ein **OutOfMemoryError**."))
        if backend_log["exceptions"]:
            top = ", ".join(f"`{n.rsplit('.', 1)[-1]}` ({c})" for n, c in backend_log["exceptions"].most_common(3))
            findings.append((YELLOW, "Fehler", f"Im Backend-Log stehen {num(sum(backend_log['exceptions'].values()))} "
                                               f"Exception-Einträge, am häufigsten: {top}."))

    # --- Reporting-EAI -----------------------------------------------------------------------------------------------
    rep_pause = metric(summary, "reporting_gc_pause_seconds", "value")
    rep_gc_share = rep_pause / duration_s if rep_pause is not None and duration_s else None
    if rep_gc_share is not None and rep_gc_share >= GC_YELLOW:
        findings.append((RED if rep_gc_share >= GC_RED else YELLOW, "Reporting-EAI",
                         f"Die Reporting-EAI war {pct(rep_gc_share, 0)} der Testzeit in GC-Pausen."))
    if reporting_log and reporting_log["oom"]:
        findings.append((RED, "Reporting-EAI", "Im Log der Reporting-EAI steht ein **OutOfMemoryError**."))

    # --- Einordnung: Ist das Problem systemweit oder auf einzelne Endpunkte begrenzt? ---------------------------------
    hints = []
    slow = [row for row in endpoint_rows if row[0] != GREEN]
    fast_median_slow_p95 = [row for row in slow if row[3] is not None and row[3] < 100 and row[4] and row[4] >= P95_YELLOW_MS]
    gc_red = gc_share is not None and gc_share >= GC_RED
    db_waiting = any(f[1] == "Datenbank" and f[0] != GREEN for f in findings)
    if endpoint_rows and len(slow) >= len(endpoint_rows) * 0.6:
        causes = []
        if gc_red:
            causes.append(f"Garbage Collection ({pct(gc_share, 0)} der Zeit)")
        if db_waiting:
            causes.append("Warten auf freie DB-Verbindungen")
        hints.append(
            f"**Das Problem ist systemweit:** {len(slow)} von {len(endpoint_rows)} Endpunkten sind langsam, auch einfache. "
            + (f"Beispiel: „{fast_median_slow_p95[0][1]}“ braucht im Median nur {num(fast_median_slow_p95[0][3], 0, 'ms')}, "
               f"im p95 aber {num(fast_median_slow_p95[0][4] / 1000, 1, 's')}. " if fast_median_slow_p95 else "")
            + ("Die langen Wartezeiten entstehen also nicht im jeweiligen Endpunkt, sondern durch "
               + " und ".join(causes) + ", die alle Requests gleichermaßen ausbremsen." if causes else
               "Die Ursache liegt eher in einer gemeinsamen Ressource als in einzelnen Endpunkten.")
        )
    elif slow:
        hints.append("**Das Problem ist auf einzelne Endpunkte begrenzt:** Nur "
                     f"{len(slow)} von {len(endpoint_rows)} Endpunkten sind auffällig. Dort lohnt sich ein Blick in den Code.")
    if gc_red and heap_max_used and heap_limit and heap_max_used / heap_limit >= HEAP_RED:
        hints.append("**Speicher ist der Engpass:** Der Heap ist bis zum Limit gefüllt, und die JVM verbringt einen großen Teil "
                     "der Zeit mit Aufräumen. Weniger Speicher pro Request oder ein höheres Speicherlimit würden direkt helfen.")
    if db_waiting:
        hints.append("**DB-Verbindungen sind knapp:** Requests warten auf eine freie Verbindung. Ursache können lange "
                     "Transaktionen sein (z. B. weil GC-Pausen Requests mit offener Verbindung anhalten) oder ein für die "
                     "Last zu kleiner Pool (Standard: 10 Verbindungen).")
    server_top = sorted(server.items(), key=lambda kv: -kv[1]["sum"])[:3] if server else []
    if server_top:
        total = sum(e["sum"] for e in server.values()) or 1
        top_text = ", ".join(f"`{m} {u}` ({pct(e['sum'] / total, 0)})" for (m, u), e in server_top)
        hints.append(f"**Größte Last im Backend:** {top_text} der gesamten Bearbeitungszeit. Optimierungen dort wirken am stärksten.")

    # Nach einem Ausfall gelten Speicher- und Antwortzeitwerte nur für die Zeit davor. Entwarnungen und abgeleitete
    # Einordnungen wären dann irreführend und entfallen.
    outage = backend_outage(directory)
    if outage:
        findings = [f for f in findings if f[0] != GREEN]
        findings.insert(0, (RED, "Ausfall", f"**{describe_outage(outage)}** Dieser Lauf ist nur bis zum Ausfall aussagekräftig, "
                                            "Fehlerquote und Durchsatz danach zeigen nur das fehlende Backend."))
        hints = [
            "**Das Speicherlimit des Containers war zu knapp:** Der Container umfasst neben dem Heap auch Metaspace, Threads, "
            "Puffer und GC-Strukturen. Der Heap kann dabei weit unter seinem Maximum liegen. Auch in OpenShift würde der Pod "
            "in diesem Fall beendet. Die Speicherwerte dieses Berichts gelten nur bis zum Ausfall."
        ]

    # -----------------------------------------------------------------------------------------------------------------
    findings.sort(key=lambda f: SEVERITY_ORDER[f[0]])
    problems = [f for f in findings if f[0] != GREEN]
    title = "dev" if "origin/dev" in info.get("backend", "") else info.get("variant", directory.name)
    lines = [
        f"# Lasttest-Bericht: {title}",
        "",
        f"**Stand:** {stand or '–'}  ",
        f"**Lauf:** {info.get('started', '–')}, {num(duration_s / 60, 1)} Minuten, "
        f"{info.get('suche_vus', '?')} + {info.get('bearbeitung_vus', '?')} + {info.get('status_vus', '?')} + "
        f"{info.get('infrastruktur_vus', 0)} gleichzeitige Nutzer (Suche + Bearbeitung + Statuswechsel + Infrastruktur)  ",
        f"**Umgebung:** Backend {info.get('backend_mem', '?')} / {info.get('backend_cpus', '?')} CPUs, "
        f"Reporting-EAI {info.get('reporting_mem', '?')} / {info.get('reporting_cpus', '?')} CPUs, "
        f"Container-Engine {info.get('engine', '?')}",
        "",
        "Dieser Bericht bewertet nur diesen einen Lauf. Er zeigt, wo der Stand unter Last an Grenzen stößt.",
        "",
        "## Ergebnis auf einen Blick",
        "",
    ]
    if not problems:
        lines.append(f"{GREEN} Keine Auffälligkeiten nach den unten genannten Schwellen.")
    else:
        reds = sum(1 for f in problems if f[0] == RED)
        lines.append(f"**{reds} Problem(e) {RED}, {len(problems) - reds} Auffälligkeit(en) {YELLOW}**")
    lines += ["", "| | Bereich | Befund |", "| --- | --- | --- |"]
    lines += [f"| {s} | {area} | {text} |" for s, area, text in findings]
    if hints:
        lines += ["", "## Einordnung", "", "Automatisch aus den Messwerten abgeleitet.", ""]
        lines += [f"- {hint}" for hint in hints]

    lines += [
        "",
        "## Last und Durchsatz",
        "",
        "| Kennzahl | Wert |",
        "| --- | ---: |",
        f"| Requests gesamt | {num(requests)} |",
        f"| Requests pro Sekunde | {num(requests / duration_s if duration_s else None, 1)} |",
        f"| Fehlerquote | {pct(failed_rate, 2)} |",
        f"| Antwortzeit Median | {num(metric(summary, 'http_req_duration', 'med'), 0, 'ms')} |",
        f"| Antwortzeit p95 | {num(p95_all, 0, 'ms')} |",
        f"| Antwortzeit p99 | {num(metric(summary, 'http_req_duration', 'p(99)'), 0, 'ms')} |",
    ]
    for scenario in ("suche", "bearbeitung", "statuswechsel", "infrastruktur"):
        lines.append(f"| Durchläufe {scenario} | {num(metric(summary, f'iterations{{scenario:{scenario}}}', 'count'))} |")

    lines += ["", "## Antwortzeiten pro Endpunkt", ""]
    if have_endpoint_metrics:
        lines += [
            f"Sortiert nach Bewertung und p95. {RED} p95 ab {P95_RED_MS / 1000:.0f} s oder mehr als {pct(ERROR_RED, 0)} Fehler, "
            f"{YELLOW} p95 ab {P95_YELLOW_MS / 1000:.0f} s oder einzelne Fehler.",
            "",
            "| | Endpunkt | Aufrufe | Median | p95 | Maximum | Fehler |",
            "| --- | --- | ---: | ---: | ---: | ---: | ---: |",
        ]
        lines += [f"| {s} | {label} | {num(count)} | {num(med, 0, 'ms')} | {num(p95, 0, 'ms')} | {num(worst, 0, 'ms')} | {pct(rate, 2)} |"
                  for s, label, count, med, p95, worst, rate in endpoint_rows]
    else:
        lines.append("Dieser Lauf enthält noch keine Antwortzeiten pro Endpunkt (mit älterer Skriptversion erzeugt). "
                     "Ab dem nächsten Lauf stehen sie hier. Fehler pro Endpunkt:")
        lines += ["", "| Endpunkt | Aufrufe | Fehler |", "| --- | ---: | ---: |"]
        lines += [f"| {label} | {num(count)} | {pct(rate, 2)} |" for _, label, count, _, _, _, rate in endpoint_rows]

    objekte = objekt_stats(summary)
    if any(o["requests"] for o in objekte.values()):
        lines += [
            "",
            "## Objektvergleich",
            "",
            "Alle Requests je fachlichem Objekt über alle Szenarien, einschließlich Grundbestand und der aus der Suche "
            "geöffneten Objekte. Statusübergänge zählen zur Abfrage, die Suche zu keinem Objekt. Die "
            "Infrastruktureinrichtungen sind über alle Typen zusammengefasst.",
            "",
            "| | Objekt | Angelegt | Requests | Ø Antwortzeit | Median | p95 | Maximum | Fehler |",
            "| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |",
        ]
        for objekt, label in OBJEKTE.items():
            o = objekte[objekt]
            status = min(p95_status(o["p95"]), error_status(o["failed"]), key=SEVERITY_ORDER.get)
            lines.append(f"| {status} | {label} | {num(o['angelegt'])} | {num(o['requests'])} | {num(o['avg'], 0, 'ms')} "
                         f"| {num(o['med'], 0, 'ms')} | {num(o['p95'], 0, 'ms')} | {num(o['max'], 0, 'ms')} | {pct(o['failed'], 2)} |")
        if all(o["p95"] is None for o in objekte.values()):
            lines += ["", "Median, p95 und Maximum je Objekt gibt es erst ab Läufen mit dem `objekt`-Tag (ältere Skriptversion)."]

    if server:
        lines += [
            "",
            "## Serverseitige Sicht des Backends",
            "",
            "Aus den Spring-Metriken (`http_server_requests`) am Ende des Tests, ohne Netzwerk und k6. Sortiert nach der "
            "gesamten Bearbeitungszeit: Oben stehen die Endpunkte, die das Backend insgesamt am meisten beschäftigt haben.",
            "",
            "| Methode | URI | Aufrufe | Ø Dauer | Maximum (letzte Minuten) | Anteil an der Gesamtzeit | 4xx | 5xx |",
            "| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |",
        ]
        total = sum(e["sum"] for e in server.values()) or 1
        for (method, uri), e in sorted(server.items(), key=lambda kv: -kv[1]["sum"])[:15]:
            avg = e["sum"] / e["count"] * 1000 if e["count"] else None
            lines.append(f"| {method} | `{uri}` | {num(e['count'])} | {num(avg, 0, 'ms')} | {num(e['max'] * 1000, 0, 'ms')} "
                         f"| {pct(e['sum'] / total, 0)} | {num(e['4xx'])} | {num(e['5xx'])} |")

    lines += ["", "## Speicher und Garbage Collection (Backend)", ""]
    lines += [
        "| Kennzahl | Wert |",
        "| --- | ---: |",
        f"| Maximaler Heap | {num(heap_limit, 0, 'MB')} |",
        f"| Heap belegt – Spitze | {num(heap_max_used, 0, 'MB')} |",
        f"| Heap belegt – Durchschnitt | {num(metric(summary, 'backend_heap_used_mb', 'avg'), 0, 'MB')} |",
        f"| Old Gen – Durchschnitt | {num(metric(summary, 'backend_old_gen_used_mb', 'avg'), 0, 'MB')} |",
        f"| GC-Anteil an der Testzeit | {pct(gc_share, 1)} |",
        f"| Allokiert pro 1.000 Requests | {num((metric(summary, 'backend_allocated_gb', 'value') or 0) * 1024 * 1000 / requests if requests else None, 0, 'MB')} |",
        f"| Container-Speicher – Spitze | {num(container_peak, 0, 'MiB')} von {num(container_limit, 0, 'MiB')} |",
    ]
    if backend_minutes:
        lines += [
            "",
            "### Zeitverlauf",
            "",
            "Pro Minute. „Old Gen min“ ist der niedrigste Wert der Minute, also ungefähr der dauerhaft belegte Speicher "
            "nach dem Aufräumen. Steigt er über die Zeit, hält die Anwendung Objekte fest.",
            "",
            "| Minute | Heap Ø | Heap max | Old Gen min | GC-Pausen | GC-Anteil | DB-Verbindungen aktiv (max) | warten auf DB (max) | Threads |",
            "| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |",
        ]
        for minute, b in backend_minutes.items():
            gc_status = RED if b["gc"] / 60 >= GC_RED else YELLOW if b["gc"] / 60 >= GC_YELLOW else ""
            lines.append(
                f"| {minute} | {num(sum(b['heap']) / len(b['heap']) if b['heap'] else None, 0, 'MB')} "
                f"| {num(max(b['heap']) if b['heap'] else None, 0, 'MB')} | {num(min(b['old']) if b['old'] else None, 0, 'MB')} "
                f"| {num(b['gc'], 1, 's')} | {gc_status} {pct(b['gc'] / 60, 0)} "
                f"| {num(max(b['active']) if b['active'] else None)} | {num(max(b['pending']) if b['pending'] else None)} "
                f"| {num(max(b['threads']) if b['threads'] else None)} |")

    lines += ["", "## Fehler und Exceptions", ""]
    failed_endpoints = [(label, count, rate) for s, label, count, _, _, _, rate in endpoint_rows if rate]
    if failed_endpoints:
        lines += ["| Endpunkt | Aufrufe | Fehlerquote |", "| --- | ---: | ---: |"]
        lines += [f"| {label} | {num(count)} | {pct(rate, 2)} |" for label, count, rate in failed_endpoints]
    else:
        lines.append(f"{GREEN} Kein fachlicher Request ist fehlgeschlagen.")
    for app, data in (("Backend", backend_log), ("Reporting-EAI", reporting_log)):
        if not data:
            continue
        lines += ["", f"**Log {app}:** {num(data['errors'])} ERROR-Zeilen, {num(data['warnings'])} WARN-Zeilen"
                      + (", **OutOfMemoryError**" if data["oom"] else "")]
        if data["exceptions"]:
            lines += ["", "| Exception | Anzahl |", "| --- | ---: |"]
            lines += [f"| `{name}` | {num(count)} |" for name, count in data["exceptions"].most_common(10)]

    lines += [
        "",
        "## Reporting-EAI",
        "",
        "| Kennzahl | Wert |",
        "| --- | ---: |",
        f"| Heap belegt – Spitze | {num(metric(summary, 'reporting_heap_used_mb', 'max'), 0, 'MB')} |",
        f"| Heap belegt – Durchschnitt | {num(metric(summary, 'reporting_heap_used_mb', 'avg'), 0, 'MB')} |",
        f"| GC-Anteil an der Testzeit | {pct(rep_gc_share, 1)} |",
        f"| CPU – Durchschnitt | {num(metric(summary, 'reporting_cpu_percent', 'avg'), 0, '%')} |",
    ]

    lines += [
        "",
        "## Bewertungsmaßstab",
        "",
        "| Bereich | 🟡 Auffällig | 🔴 Problem | Warum |",
        "| --- | --- | --- | --- |",
        f"| Antwortzeit (p95) je Endpunkt | ab {P95_YELLOW_MS / 1000:.0f} s | ab {P95_RED_MS / 1000:.0f} s | 95 % der Aufrufe sind schneller. Ab einigen Sekunden empfinden Nutzer die Anwendung als hängend. |",
        f"| Fehlerquote | über 0 % | über {pct(ERROR_RED, 0)} | Fehler unter Last deuten auf Timeouts, Sperrkonflikte oder Speichermangel hin. |",
        f"| GC-Anteil an der Testzeit | ab {pct(GC_YELLOW, 0)} | ab {pct(GC_RED, 0)} | In GC-Pausen steht die Anwendung (teilweise) still. Hohe Anteile bedeuten, dass der Speicher nicht reicht. |",
        f"| Heap-Spitze | ab {pct(HEAP_YELLOW, 0)} des Maximums | ab {pct(HEAP_RED, 0)} | Kaum Reserve: Lastspitzen führen zu langen GC-Pausen oder OutOfMemoryError. |",
        f"| Old Gen nach GC | Anstieg ab {pct(OLD_GEN_GROWTH_YELLOW, 0)} | – | Wächst der dauerhaft belegte Speicher, hält die Anwendung Objekte fest. |",
        f"| Warten auf DB-Verbindung | einzelne Messpunkte | ab {pct(DB_PENDING_RED_SHARE, 0)} der Messpunkte | Der Connection-Pool ist zu klein oder Verbindungen werden zu lange gehalten. |",
        f"| Container-Speicher | ab {pct(CONTAINER_YELLOW, 0)} des Limits | – | Darüber beendet OpenShift den Container (OOM-Kill). |",
        "| HTTP 5xx / OutOfMemoryError | – | jedes Auftreten | Serverfehler bzw. Speicher erschöpft. |",
        "",
        "Hinweis: Die Last ist bewusst hoch gewählt, damit Grenzen sichtbar werden. Die Werte gelten für die Container-Limits dieses "
        "Laufs und die synthetischen Testdaten; in Produktion können Hardware, Datenmenge und Nutzerverhalten abweichen.",
    ]
    if missing:
        lines += ["", f"Nicht erfasst in diesem Lauf (ältere Skriptversion): {', '.join(missing)}."]

    output = directory / "bericht.md"
    output.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(f"Bericht gespeichert in {output}")
    print("\n".join(lines[:lines.index('## Last und Durchsatz')]))


if __name__ == "__main__":
    main()
