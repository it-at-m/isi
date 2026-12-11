#!/usr/bin/env python3
"""Vergleicht die Ergebnisse zweier Lasttest-Läufe und schreibt results/vergleich.md.

Aufruf: python tools/compare.py results/base results/opt
Benötigt nur die Python-Standardbibliothek.
"""
import csv
import json
import re
import sys
from pathlib import Path

from report import OBJEKTE, backend_outage, describe_outage, objekt_stats


def load_summary(directory: Path) -> dict:
    with open(directory / "summary.json", encoding="utf-8") as file:
        data = json.load(file)
    metrics = data["metrics"]
    metrics["_test_duration_s"] = {"values": {"value": data.get("state", {}).get("testRunDurationMs", 0) / 1000}}
    add_normalized(metrics, check_counts(data["root_group"]))
    return metrics


def check_counts(group: dict, counts=None) -> dict:
    """Zählt die Aufrufe je Endpunkt aus den k6-Checks (Name vor dem Pfeil, z. B. 'abfrage_create')."""
    counts = {} if counts is None else counts
    for check in group.get("checks", []):
        name = check["name"].split(" ")[0]
        counts[name] = counts.get(name, 0) + check["passes"] + check["fails"]
    for subgroup in group.get("groups", []):
        check_counts(subgroup, counts)
    return counts


def add_normalized(metrics: dict, calls: dict):
    """Ergänzt Kennzahlen pro erledigter Arbeit.

    Der Test arbeitet mit festen Nutzerzahlen: Ist eine Variante schneller, erledigt sie in derselben Zeit mehr
    Requests und allokiert dadurch insgesamt mehr. Fair vergleichbar sind deshalb die Werte pro Arbeitseinheit.
    """
    def get(name, stat):
        return metrics.get(name, {}).get("values", {}).get(stat)

    requests = get("http_reqs", "count")
    # Die Arbeit der Reporting-EAI hängt an den Speichervorgängen der Sachbearbeitung: Nur dort berechnet das
    # Backend Wohneinheiten und Bedarfe und überträgt sie (ab dem zweiten Mal als Aktualisierung).
    saves = get("http_reqs{name:abfrage_patch_sachbearbeitung}", "count") or calls.get("abfrage_patch_sachbearbeitung", 0)
    derived = {}
    if requests:
        for source, target, factor in (
            ("backend_allocated_gb", "backend_allocated_mb_per_1000_requests", 1024 * 1000),
            ("backend_gc_pause_seconds", "backend_gc_pause_ms_per_1000_requests", 1000 * 1000),
            ("backend_gc_count", "backend_gc_count_per_1000_requests", 1000),
        ):
            total = get(source, "value")
            if total is not None:
                derived[target] = total * factor / requests
    duration = get("_test_duration_s", "value")
    pause = get("backend_gc_pause_seconds", "value")
    if duration and pause is not None:
        derived["backend_gc_share"] = pause / duration
    # Die Arbeit der Reporting-EAI hängt an den Speichervorgängen der Sachbearbeitung: Nur dort berechnet das
    # Backend Wohneinheiten und Bedarfe und überträgt sie (ab dem zweiten Mal als Aktualisierung).
    saves = get("http_reqs{name:abfrage_patch_sachbearbeitung}", "count") or calls.get("abfrage_patch_sachbearbeitung", 0)
    if saves:
        for source, target, factor in (
            ("reporting_allocated_gb", "reporting_allocated_mb_per_sachbearbeitung", 1024),
            ("reporting_gc_pause_seconds", "reporting_gc_pause_ms_per_sachbearbeitung", 1000),
            ("reporting_gc_count", "reporting_gc_count_per_sachbearbeitung", 1),
        ):
            total = get(source, "value")
            if total is not None:
                derived[target] = total * factor / saves
    for name, number in derived.items():
        metrics[name] = {"values": {"value": number}}


def value(metrics: dict, name: str, stat: str):
    metric = metrics.get(name)
    if not metric:
        return None
    return metric.get("values", {}).get(stat)


def parse_mib(text: str):
    """Wandelt z. B. '812.3MiB' oder '1.2GiB' aus docker/podman stats in MiB um."""
    match = re.match(r"\s*([\d.]+)\s*([KMG]i?B|B|kB|MB|GB)", text)
    if not match:
        return None
    number, unit = float(match.group(1)), match.group(2).upper().replace("I", "")
    return number * {"B": 1 / 1024 / 1024, "KB": 1 / 1024, "MB": 1, "GB": 1024}[unit]


def container_stats(directory: Path) -> dict:
    stats = {}
    path = directory / "container-stats.csv"
    if not path.exists():
        return stats
    with open(path, encoding="utf-8") as file:
        for row in csv.DictReader(file, delimiter=";"):
            mib = parse_mib(row["mem"].split("/")[0])
            if mib is not None:
                stats.setdefault(row["name"], []).append(mib)
    return {name: (max(values), sum(values) / len(values)) for name, values in stats.items()}


ROWS = [
    # (Bereich, Beschreibung, Metrik, Statistik, Einheit, kleiner ist besser)
    ("Backend JVM", "Heap belegt – Maximum", "backend_heap_used_mb", "max", "MB", True),
    ("Backend JVM", "Heap belegt – Durchschnitt", "backend_heap_used_mb", "avg", "MB", True),
    ("Backend JVM", "Old Gen – Maximum", "backend_old_gen_used_mb", "max", "MB", True),
    ("Backend JVM", "Old Gen – Durchschnitt", "backend_old_gen_used_mb", "avg", "MB", True),
    ("Backend JVM", "Allokiert pro 1.000 Requests", "backend_allocated_mb_per_1000_requests", "value", "MB", True),
    ("Backend JVM", "GC-Anteil an der Testzeit", "backend_gc_share", "value", "%", True),
    ("Backend JVM", "GC-Pausen pro 1.000 Requests", "backend_gc_pause_ms_per_1000_requests", "value", "ms", True),
    ("Backend JVM", "GC-Läufe pro 1.000 Requests", "backend_gc_count_per_1000_requests", "value", "", True),
    ("Backend JVM", "CPU – Durchschnitt", "backend_cpu_percent", "avg", "%", True),
    ("Reporting JVM", "Heap belegt – Maximum", "reporting_heap_used_mb", "max", "MB", True),
    ("Reporting JVM", "Heap belegt – Durchschnitt", "reporting_heap_used_mb", "avg", "MB", True),
    ("Reporting JVM", "Allokiert pro Speichern durch Sachbearbeitung", "reporting_allocated_mb_per_sachbearbeitung", "value", "MB", True),
    ("Reporting JVM", "GC-Pausen pro Speichern durch Sachbearbeitung", "reporting_gc_pause_ms_per_sachbearbeitung", "value", "ms", True),
    ("Reporting JVM", "GC-Läufe pro Speichern durch Sachbearbeitung", "reporting_gc_count_per_sachbearbeitung", "value", "", True),
    ("Reporting JVM", "CPU – Durchschnitt", "reporting_cpu_percent", "avg", "%", True),
    ("HTTP gesamt", "Requests", "http_reqs", "count", "", False),
    ("HTTP gesamt", "Fehlerquote", "http_req_failed", "rate", "%", True),
    ("HTTP gesamt", "Antwortzeit Median", "http_req_duration", "med", "ms", True),
    ("HTTP gesamt", "Antwortzeit p95", "http_req_duration", "p(95)", "ms", True),
    ("HTTP gesamt", "Antwortzeit p99", "http_req_duration", "p(99)", "ms", True),
]

for scenario in ("suche", "bearbeitung", "statuswechsel", "infrastruktur"):
    ROWS += [
        (f"Szenario {scenario}", "Durchläufe", f"iterations{{scenario:{scenario}}}", "count", "", False),
        (f"Szenario {scenario}", "Antwortzeit p95", f"http_req_duration{{scenario:{scenario}}}", "p(95)", "ms", True),
        (f"Szenario {scenario}", "Fehlerquote", f"http_req_failed{{scenario:{scenario}}}", "rate", "%", True),
    ]


# Erklärung je Kennzahl: (Was wird gemessen, Was sagt das aus, Besser ist)
EXPLANATIONS = [
    ("Heap belegt – Maximum / Durchschnitt",
     "Belegter Java-Heap (alle Generationen), alle 5 Sekunden aus den Prometheus-Metriken der Anwendung gelesen.",
     "Wie viel Arbeitsspeicher die JVM tatsächlich für Objekte nutzt. Das Maximum bestimmt, wie knapp das "
     "Container-Limit ist. Liegt es bei beiden Varianten nahe am Heap-Maximum, ist der Heap voll ausgenutzt; "
     "dann zeigt sich der Unterschied eher bei GC-Pausen und Antwortzeiten.",
     "niedriger"),
    ("Old Gen – Maximum / Durchschnitt",
     "Belegung des Bereichs für langlebige Objekte (G1 Old Gen).",
     "Objekte landen hier, wenn sie mehrere GC-Läufe überleben, z. B. große Entitäten mit Verortungen in einem lange "
     "offenen Persistence Context. Ein niedrigerer Durchschnitt heißt: Die Anwendung hält weniger Speicher dauerhaft fest.",
     "niedriger"),
    ("Allokiert pro 1.000 Requests",
     "Allokierter Speicher geteilt durch die Zahl der Requests.",
     "**Die wichtigste Kennzahl für den Speicherverbrauch.** Zeigt, wie viel Speicher dieselbe Arbeit kostet. Die "
     "Summe aller Allokationen wird bewusst nicht ausgewiesen: Eine schnellere Variante erledigt bei fester "
     "Nutzerzahl mehr Requests und allokiert dadurch insgesamt mehr, obwohl sie pro Request sparsamer ist. Die "
     "Optimierungen vermeiden vor allem unnötige Objekte (keine EAGER-Ladevorgänge, Projektionen statt ganzer "
     "Entitäten, wiederverwendete Mapper, keine Kopien großer Bodies). Das sieht man genau hier.",
     "niedriger"),
    ("GC-Anteil an der Testzeit",
     "Summe der GC-Pausen (jvm_gc_pause_seconds_sum) geteilt durch die Dauer des Tests.",
     "Wie viel Zeit die Anwendung mit Aufräumen statt mit Arbeit verbracht hat. Ab etwa 10 % ist der Heap stark "
     "ausgelastet, und die Antwortzeiten leiden. Da der Wert auf die Zeit bezogen ist, hängt er nicht vom Durchsatz ab.",
     "niedriger"),
    ("GC-Pausen pro 1.000 Requests / pro Speichern durch Sachbearbeitung",
     "Pausenzeit des Garbage Collectors je 1.000 Requests (Backend) bzw. je Speichervorgang der Sachbearbeitung (Reporting-EAI).",
     "Während einer GC-Pause steht die Anwendung (teilweise) still. Weniger Allokationen bedeuten weniger GC-Arbeit "
     "für dieselbe Arbeit und damit mehr Zeit für Requests.",
     "niedriger"),
    ("GC-Läufe pro 1.000 Requests / pro Speichern durch Sachbearbeitung",
     "Anzahl der GC-Läufe je 1.000 Requests bzw. je Speichervorgang der Sachbearbeitung.",
     "Je mehr Speicher für dieselbe Arbeit angefordert wird, desto öfter muss aufgeräumt werden.",
     "niedriger"),
    ("CPU – Durchschnitt",
     "CPU-Auslastung des Prozesses (process_cpu_usage) in Prozent der zugeteilten CPUs.",
     "Zeigt, ob die Anwendung durch Rechenzeit (auch für GC) begrenzt ist. Bei mehr Durchsatz ist eine höhere CPU normal.",
     "niedriger bei gleicher Arbeit"),
    ("Allokiert pro Speichern durch Sachbearbeitung",
     "Allokierter Speicher der Reporting-EAI geteilt durch die Zahl der Speichervorgänge der Sachbearbeitung.",
     "Nur beim Speichern durch die Sachbearbeitung werden Wohneinheiten und Bedarfe an die Reporting-EAI übertragen, "
     "ab dem zweiten Mal als Aktualisierung. Das ist die fair vergleichbare Speicherkennzahl der Reporting-EAI.",
     "niedriger"),
    ("Requests / Durchläufe",
     "Anzahl der HTTP-Requests bzw. vollständig durchlaufener Szenarien.",
     "Die Nutzerzahl ist fest, und jeder virtuelle Nutzer wartet auf die Antwort, bevor er weitermacht. Mehr Requests "
     "heißt also: Das System hat in derselben Zeit mehr Arbeit geschafft.",
     "höher"),
    ("Objektvergleich",
     "Requests, Antwortzeiten und Fehler je fachlichem Objekt (Abfragen samt Statusübergängen, Bauvorhaben, "
     "Infrastruktureinrichtungen aller Typen), gemessen über den objekt-Tag der Requests. „Angelegt“ zählt die "
     "neu angelegten Objekte einschließlich Grundbestand.",
     "Zeigt, welches Objekt von der Optimierung am meisten profitiert und wo noch Last entsteht. Wie bei den "
     "Durchläufen gilt: Bei fester Nutzerzahl heißen mehr Requests mehr geschaffte Arbeit.",
     "mehr Requests, kürzere Antwortzeiten"),
    ("Fehlerquote",
     "Anteil der Requests mit HTTP-Fehler oder Zeitüberschreitung.",
     "Fehler unter Last deuten auf Überlastung hin (Timeouts, OutOfMemoryError, Sperrkonflikte).",
     "niedriger (ideal 0 %)"),
    ("Antwortzeit Median / p95 / p99",
     "Antwortzeit, die 50 %, 95 % bzw. 99 % der Requests unterschreiten.",
     "Der Median zeigt den Normalfall, p95 und p99 die langsamen Ausreißer, die Nutzer als „hängt“ erleben. Lange "
     "GC-Pausen treiben vor allem p95 und p99 hoch.",
     "niedriger"),
    ("Container-Speicher Maximum / Durchschnitt",
     "Speicherbelegung des Containers laut docker/podman stats (Heap plus Metaspace, Threads, Puffer usw.).",
     "So sieht OpenShift den Speicherbedarf. Bei der JVM bleibt der Wert nach dem Hochlaufen oft nahe am Limit, weil "
     "die JVM einmal reservierten Heap selten zurückgibt. Die JVM-Kennzahlen oben sind daher genauer.",
     "niedriger"),
]


def percent_change(base, opt):
    if base in (None, 0) or opt is None:
        return None
    return (opt - base) / base * 100


def validity_or_assessment(base: dict, opt: dict, base_dir: Path, opt_dir: Path) -> list:
    """Ist in einem Lauf das Backend ausgefallen, ist der Vergleich ungültig und es gibt keine Schlussfolgerungen."""
    problems = []
    for label, directory in (("Basis", base_dir), ("Optimierung", opt_dir)):
        outage = backend_outage(directory)
        if outage:
            problems.append(f"- **{label}:** {describe_outage(outage)}")
    if problems:
        return [
            "⚠️ **Dieser Vergleich ist nicht gültig.** Ein Backend ist während des Tests ausgefallen. Die Tabellen unten "
            "stammen zum Teil aus einer Zeit ohne laufendes Backend und taugen nicht als Beleg für oder gegen die "
            "Optimierung. Den Lauf wiederholen, bei wiederholtem Ausfall `BACKEND_MEM` erhöhen.",
            "",
            *problems,
        ]
    return [f"- {point}" for point in assessment(base, opt)]


def assessment(base: dict, opt: dict) -> list:
    """Erzeugt eine kurze, automatische Einordnung der Ergebnisse."""
    points = []
    requests_b, requests_o = value(base, "http_reqs", "count"), value(opt, "http_reqs", "count")
    change = percent_change(requests_b, requests_o)
    if change is not None:
        if abs(change) >= 5:
            points.append(
                f"**Durchsatz:** Die Optimierung hat bei gleicher Nutzerzahl {abs(change):.0f} % "
                f"{'mehr' if change > 0 else 'weniger'} Requests geschafft ({fmt(requests_b, '')} gegen "
                f"{fmt(requests_o, '')}). Absolute Summen wären deshalb nicht vergleichbar, die "
                "Speicher- und GC-Kennzahlen sind daher pro 1.000 Requests bzw. pro Speichervorgang angegeben."
            )
        else:
            points.append("**Durchsatz:** Beide Varianten haben etwa gleich viele Requests geschafft.")

    for label, metrics in (("Basis", base), ("Optimierung", opt)):
        share = value(metrics, "backend_gc_share", "value")
        if share is not None and share >= 0.10:
            points.append(
                f"**GC-Druck ({label}):** Das Backend war {share * 100:.0f} % der Testzeit in GC-Pausen. Der Heap "
                "war also voll ausgelastet, und die Last ist für das Speicherlimit hoch. Unter diesen "
                "Bedingungen zeigen sich Optimierungen vor allem bei Antwortzeiten und Durchsatz."
            )

    alloc = percent_change(value(base, "backend_allocated_mb_per_1000_requests", "value"),
                           value(opt, "backend_allocated_mb_per_1000_requests", "value"))
    if alloc is not None:
        if alloc <= -2:
            points.append(f"**Speicher Backend:** Für dieselbe Arbeit allokiert die Optimierung {abs(alloc):.0f} % "
                          "weniger Speicher. Die Optimierungen wirken.")
        elif alloc >= 2:
            points.append(f"**Speicher Backend:** Für dieselbe Arbeit allokiert die Optimierung {alloc:.0f} % mehr "
                          "Speicher. Das sollte genauer untersucht werden.")
        else:
            points.append("**Speicher Backend:** Kein messbarer Unterschied im Speicher pro Request.")

    reporting = percent_change(value(base, "reporting_allocated_mb_per_sachbearbeitung", "value"),
                               value(opt, "reporting_allocated_mb_per_sachbearbeitung", "value"))
    if reporting is not None:
        if abs(reporting) < 5:
            points.append(
                "**Speicher Reporting-EAI:** Pro Speichervorgang der Sachbearbeitung praktisch gleich "
                f"({reporting:+.0f} %). Die Optimierung der Reporting-EAI (Abgleich statt Löschen und Neuanlegen) "
                "spart vor allem Datenbankarbeit, nicht JVM-Speicher."
            )
        else:
            points.append(f"**Speicher Reporting-EAI:** Pro Speichervorgang der Sachbearbeitung {reporting:+.0f} %.")

    p95 = percent_change(value(base, "http_req_duration", "p(95)"), value(opt, "http_req_duration", "p(95)"))
    if p95 is not None and abs(p95) >= 5:
        points.append(f"**Antwortzeiten:** p95 ist bei der Optimierung {abs(p95):.0f} % "
                      f"{'kürzer' if p95 < 0 else 'länger'}.")
    return points


def fmt(number, unit):
    if number is None:
        return "–"
    if unit == "%" and number <= 1:
        number *= 100
    if unit == "" and float(number).is_integer():
        return f"{int(number):,}".replace(",", ".")
    return f"{number:,.2f}".replace(",", "X").replace(".", ",").replace("X", ".") + (f" {unit}" if unit else "")


def delta(base, opt, lower_is_better):
    if base in (None, 0) or opt is None:
        return "–"
    change = (opt - base) / base * 100
    better = change < 0 if lower_is_better else change > 0
    marker = "✅" if better and abs(change) >= 2 else ("⚠️" if not better and abs(change) >= 2 else "≈")
    return f"{change:+.1f} % {marker}"


def main():
    # Die Windows-Konsole verwendet sonst cp1252 und kann Zeichen wie Δ oder ✅ nicht ausgeben.
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    if len(sys.argv) != 3:
        print(__doc__)
        sys.exit(1)
    base_dir, opt_dir = Path(sys.argv[1]), Path(sys.argv[2])
    base, opt = load_summary(base_dir), load_summary(opt_dir)
    with open(base_dir / "summary.json", encoding="utf-8") as file:
        base_objekte = objekt_stats(json.load(file))
    with open(opt_dir / "summary.json", encoding="utf-8") as file:
        opt_objekte = objekt_stats(json.load(file))

    lines = [
        "# Lasttest-Vergleich",
        "",
        f"- **Basis:** `{base_dir.name}` – {(base_dir / 'variante.txt').read_text(encoding='utf-8').strip() if (base_dir / 'variante.txt').exists() else ''}",
        f"- **Optimierung:** `{opt_dir.name}` – {(opt_dir / 'variante.txt').read_text(encoding='utf-8').strip() if (opt_dir / 'variante.txt').exists() else ''}",
        "",
        "## Einordnung",
        "",
        "Automatisch aus den Messwerten abgeleitet. Die Bedeutung der einzelnen Kennzahlen steht weiter unten.",
        "",
        *validity_or_assessment(base, opt, base_dir, opt_dir),
        "",
        "## Messwerte",
        "",
        "Δ = Veränderung der Optimierung gegenüber der Basis. ✅ besser, ⚠️ schlechter, ≈ unter 2 % Unterschied.",
        "",
        "| Bereich | Kennzahl | Basis | Optimierung | Δ |",
        "| --- | --- | ---: | ---: | ---: |",
    ]
    for area, label, name, stat, unit, lower in ROWS:
        b, o = value(base, name, stat), value(opt, name, stat)
        lines.append(f"| {area} | {label} | {fmt(b, unit)} | {fmt(o, unit)} | {delta(b, o, lower)} |")

    lines += [
        "",
        "## Objektvergleich",
        "",
        "Alle Requests je fachlichem Objekt über alle Szenarien. Statusübergänge zählen zur Abfrage, die Suche zu "
        "keinem Objekt. Die Infrastruktureinrichtungen sind über alle Typen zusammengefasst.",
        "",
        "| Objekt | Kennzahl | Basis | Optimierung | Δ |",
        "| --- | --- | ---: | ---: | ---: |",
    ]
    for objekt, label in OBJEKTE.items():
        b, o = base_objekte[objekt], opt_objekte[objekt]
        for key, text, unit, lower in (
            ("angelegt", "Angelegt", "", False),
            ("requests", "Requests", "", False),
            ("avg", "Antwortzeit Durchschnitt", "ms", True),
            ("med", "Antwortzeit Median", "ms", True),
            ("p95", "Antwortzeit p95", "ms", True),
            ("failed", "Fehlerquote", "%", True),
        ):
            lines.append(f"| {label} | {text} | {fmt(b[key], unit)} | {fmt(o[key], unit)} | {delta(b[key], o[key], lower)} |")
    if any(base_objekte[x]["p95"] is None or opt_objekte[x]["p95"] is None for x in OBJEKTE):
        lines += ["", "Median und p95 je Objekt gibt es erst ab Läufen mit dem `objekt`-Tag (ältere Skriptversion). "
                      "Requests, Fehlerquote und Durchschnitt sind aus den Werten je Endpunkt zusammengerechnet."]

    base_stats, opt_stats = container_stats(base_dir), container_stats(opt_dir)
    if base_stats or opt_stats:
        lines += ["", "## Container-Speicher (docker/podman stats)", "", "| Container | Kennzahl | Basis | Optimierung | Δ |", "| --- | --- | ---: | ---: | ---: |"]
        for container in sorted(set(base_stats) | set(opt_stats)):
            b, o = base_stats.get(container), opt_stats.get(container)
            for index, label in ((0, "Maximum"), (1, "Durchschnitt")):
                bv, ov = (b[index] if b else None), (o[index] if o else None)
                lines.append(f"| {container} | {label} | {fmt(bv, 'MiB')} | {fmt(ov, 'MiB')} | {delta(bv, ov, True)} |")

    lines += [
        "",
        "## Was bedeuten die Kennzahlen?",
        "",
        "| Kennzahl | Was wird gemessen? | Was sagt das aus? | Besser ist |",
        "| --- | --- | --- | --- |",
        *[f"| {name} | {measured} | {meaning} | {better} |" for name, measured, meaning, better in EXPLANATIONS],
        "",
        "## Hinweise zur Interpretation",
        "",
        "- **Feste Nutzerzahl:** Jeder virtuelle Nutzer schickt den nächsten Request erst nach der Antwort auf den "
        "vorigen. Eine schnellere Variante erledigt deshalb mehr Arbeit. Für den Speicher zählen die Werte pro "
        "1.000 Requests bzw. pro Speichervorgang, nicht die Summen. Die Summe aller Allokationen wird deshalb gar "
        "nicht ausgewiesen.",
        "- **Heap am Limit:** Ist „Heap belegt – Maximum“ bei beiden Varianten nahe am Heap-Maximum (60 % von `BACKEND_MEM`), nutzt "
        "die JVM den Heap voll aus. Das ist bei Java normal und kein Zeichen für ein Speicherleck. Den Unterschied "
        "zeigen dann GC-Pausen, Antwortzeiten und Durchsatz. Mit weniger Nutzern (z. B. `SUCHE_VUS=8 "
        "BEARBEITUNG_VUS=3 STATUS_VUS=2`) bleibt der Heap unter dem Limit, und die Unterschiede im Speicherbedarf "
        "werden direkt sichtbar.",
        "- **Schwankungen:** Unterschiede unter etwa 5 % liegen im Bereich normaler Messschwankungen. Für belastbare "
        "Aussagen beide Läufe zweimal durchführen oder `DURATION` erhöhen.",
        "- **Testdaten:** Beide Varianten arbeiten mit denselben, reproduzierbar erzeugten Daten und identischen "
        "Container-Limits. Unterschiede kommen also aus dem Code.",
    ]

    output = base_dir.parent / "vergleich.md"
    output.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print("\n".join(lines))
    print(f"\nGespeichert in {output}")


if __name__ == "__main__":
    main()
