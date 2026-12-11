// Liest während des Tests periodisch die Prometheus-Metriken von Backend und Reporting-EAI
// und legt sie als eigene k6-Metriken ab (Heap, Old Gen, Allokationen, GC, CPU).
import http from 'k6/http';
import { Gauge, Trend } from 'k6/metrics';

const TARGETS = {
    backend: __ENV.BACKEND_URL || 'http://backend:8080',
    reporting: __ENV.REPORTING_URL || 'http://reporting:8088',
};

const metrics = {};
const baselines = {};
for (const app of Object.keys(TARGETS)) {
    metrics[app] = {
        heap: new Trend(`${app}_heap_used_mb`),
        oldGen: new Trend(`${app}_old_gen_used_mb`),
        cpu: new Trend(`${app}_cpu_percent`),
        threads: new Trend(`${app}_threads_live`),
        allocated: new Gauge(`${app}_allocated_gb`),
        gcPause: new Gauge(`${app}_gc_pause_seconds`),
        gcCount: new Gauge(`${app}_gc_count`),
    };
}

// Summiert alle Werte einer Metrik, deren Labels die angegebenen Teilstrings enthalten.
function sum(text, name, labelFilter) {
    let total = 0;
    let found = false;
    for (const line of text.split('\n')) {
        if (!line.startsWith(name)) continue;
        const rest = line.substring(name.length);
        if (rest[0] !== '{' && rest[0] !== ' ') continue;
        if (labelFilter && !labelFilter.every((label) => line.includes(label))) continue;
        const value = parseFloat(line.substring(line.lastIndexOf(' ') + 1));
        if (!isNaN(value)) {
            total += value;
            found = true;
        }
    }
    return found ? total : null;
}

export function scrape() {
    for (const [app, url] of Object.entries(TARGETS)) {
        const response = http.get(`${url}/actuator/metrics`, { tags: { name: 'monitor' }, responseCallback: http.expectedStatuses(200) });
        if (response.status !== 200) continue;
        const text = response.body;
        const m = metrics[app];
        const heap = sum(text, 'jvm_memory_used_bytes', ['area="heap"']);
        const oldGen = sum(text, 'jvm_memory_used_bytes', ['Old Gen']);
        const cpu = sum(text, 'process_cpu_usage');
        const threads = sum(text, 'jvm_threads_live_threads');
        const allocated = sum(text, 'jvm_gc_memory_allocated_bytes_total');
        const gcPause = sum(text, 'jvm_gc_pause_seconds_sum');
        const gcCount = sum(text, 'jvm_gc_pause_seconds_count');
        if (heap !== null) m.heap.add(heap / 1024 / 1024);
        if (oldGen !== null) m.oldGen.add(oldGen / 1024 / 1024);
        if (cpu !== null) m.cpu.add(cpu * 100);
        if (threads !== null) m.threads.add(threads);
        // Zähler werden relativ zum ersten Messwert erfasst, damit nur die Last des Tests zählt.
        if (!baselines[app] && allocated !== null) {
            baselines[app] = { allocated, gcPause: gcPause || 0, gcCount: gcCount || 0 };
        }
        if (baselines[app]) {
            m.allocated.add((allocated - baselines[app].allocated) / 1024 / 1024 / 1024);
            m.gcPause.add((gcPause || 0) - baselines[app].gcPause);
            m.gcCount.add((gcCount || 0) - baselines[app].gcCount);
        }
    }
}
