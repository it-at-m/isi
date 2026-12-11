// Lasttest ISI: mehrere Nutzergruppen arbeiten gleichzeitig.
//   suche          – Suchvorschläge, Suche mit Filtern, Details von Treffern öffnen
//   bearbeitung    – Bauvorhaben und Abfragen anlegen, laden und ändern
//   statuswechsel  – Abfragen durch den Bearbeitungsprozess schicken (mehrere Statusübergänge)
//   infrastruktur  – Infrastruktureinrichtungen aller Typen anlegen, laden, ändern und löschen
//   monitor        – liest alle paar Sekunden die JVM-Metriken von Backend und Reporting-EAI
//
// Parameter (Umgebungsvariablen): SUCHE_VUS, BEARBEITUNG_VUS, STATUS_VUS, INFRASTRUKTUR_VUS, RAMP_UP, DURATION,
// SEED_BAUVORHABEN, POLYGON_POINTS, VARIANT, LOG_ERRORS.
import { sleep } from 'k6';
import exec from 'k6/execution';
import { api } from './lib/api.js';
import { scrape } from './lib/monitor.js';
import { createRandom } from './lib/random.js';
import {
    bauvorhaben,
    infrastruktureinrichtung,
    INFRASTRUKTUR_TYPEN,
    sachbearbeitung,
    searchQuery,
    SUCHWOERTER,
    verortung,
    weiteresVerfahren,
} from './lib/payloads.js';

const RAMP_UP = __ENV.RAMP_UP || '1m';
const DURATION = __ENV.DURATION || '10m';
const SEED_BAUVORHABEN = parseInt(__ENV.SEED_BAUVORHABEN || '20', 10);
const VARIANT = __ENV.VARIANT || 'unbekannt';

const vus = (name, fallback) => parseInt(__ENV[name] || fallback, 10);

const userScenario = (exec, target) => ({
    executor: 'ramping-vus',
    exec,
    startVUs: 0,
    stages: [
        { duration: RAMP_UP, target },
        { duration: DURATION, target },
        { duration: '30s', target: 0 },
    ],
    gracefulRampDown: '60s',
});

// Schwellwerte sind bewusst großzügig: sie dienen nur dazu, dass k6 die Werte pro Szenario ausweist.
// Alle fachlichen Endpunkte (name-Tag aus lib/api.js). Für jeden weist k6 dadurch eigene Antwortzeiten und
// Fehlerquoten aus, die der Bericht pro Endpunkt auswertet.
const ENDPOINTS = [
    'suche_vorschlag',
    'suche_entitaeten',
    'bauvorhaben_create',
    'bauvorhaben_get',
    'bauvorhaben_update',
    'bauvorhaben_abfragen',
    'bauvorhaben_infrastruktur',
    'abfrage_create',
    'abfrage_get',
    'abfrage_patch_angelegt',
    'abfrage_patch_sachbearbeitung',
    'abfrage_transitions',
    'status_freigabe',
    'status_in-bearbeitung-setzen',
    'status_verschicken-der-stellungnahme',
    'status_zurueck-an-sachbearbeitung',
    'status_erledigt-ohne-fachreferat',
    'status_erneute-bearbeitung-sachbearbeitung',
    'infrastruktur_create',
    'infrastruktur_get',
    'infrastruktur_update',
    'infrastruktur_delete',
];
const perEndpoint = (metric, rule) => Object.fromEntries(ENDPOINTS.map((e) => [`${metric}{name:${e}}`, [rule]]));

const perScenario = (metric, rule) =>
    Object.fromEntries(
        ['suche', 'bearbeitung', 'statuswechsel', 'infrastruktur'].map((s) => [`${metric}{scenario:${s}}`, [rule]]),
    );

// Objektvergleich: Requests, Antwortzeiten und Fehler je fachlichem Objekt (objekt-Tag aus lib/api.js).
const perObjekt = (metric, rule) =>
    Object.fromEntries(['abfrage', 'bauvorhaben', 'infrastruktur'].map((o) => [`${metric}{objekt:${o}}`, [rule]]));

const INFRASTRUKTUR_VUS = vus('INFRASTRUKTUR_VUS', '4');

export const options = {
    setupTimeout: '20m',
    summaryTrendStats: ['avg', 'min', 'med', 'max', 'p(90)', 'p(95)', 'p(99)'],
    scenarios: {
        suche: userScenario('suche', vus('SUCHE_VUS', '15')),
        bearbeitung: userScenario('bearbeitung', vus('BEARBEITUNG_VUS', '6')),
        statuswechsel: userScenario('statuswechsel', vus('STATUS_VUS', '4')),
        // k6 lehnt ein Szenario ohne Nutzer ab, mit INFRASTRUKTUR_VUS=0 entfällt es daher ganz.
        ...(INFRASTRUKTUR_VUS > 0 ? { infrastruktur: userScenario('infrastruktur', INFRASTRUKTUR_VUS) } : {}),
        monitor: {
            executor: 'constant-arrival-rate',
            exec: 'monitor',
            rate: 1,
            timeUnit: '5s',
            duration: totalDuration(),
            preAllocatedVUs: 1,
        },
    },
    thresholds: {
        ...perScenario('http_req_duration', 'p(95)<600000'),
        ...perScenario('http_req_failed', 'rate<=1'),
        ...perScenario('iterations', 'count>=0'),
        ...perEndpoint('http_req_duration', 'p(95)<600000'),
        ...perEndpoint('http_req_failed', 'rate<=1'),
        ...perObjekt('http_req_duration', 'p(95)<600000'),
        ...perObjekt('http_req_failed', 'rate<=1'),
        ...perObjekt('http_reqs', 'count>=0'),
        // Speichervorgänge der Sachbearbeitung (Bedarfe → Reporting-EAI), für normierte Kennzahlen im Vergleich.
        'http_reqs{name:abfrage_patch_sachbearbeitung}': ['count>=0'],
        checks: ['rate>=0'],
    },
};

function totalDuration() {
    const seconds = (value) => {
        const match = /^(\d+)(s|m|h)$/.exec(value);
        if (!match) throw new Error(`Ungültige Dauer: ${value}`);
        return parseInt(match[1], 10) * { s: 1, m: 60, h: 3600 }[match[2]];
    };
    return `${seconds(RAMP_UP) + seconds(DURATION) + 30}s`;
}

const think = (random, min = 1, max = 3) => sleep(min + random.next() * (max - min));

// Pro VU ein eigener, reproduzierbarer Zufallsgenerator.
let random;
const rnd = () => {
    if (!random) random = createRandom(1000 + exec.vu.idInTest);
    return random;
};

// Verortungen sind groß; jede VU erzeugt nur wenige und verwendet sie wieder.
const verortungCache = [];
function anyVerortung() {
    if (verortungCache.length < 3) verortungCache.push(verortung(rnd()));
    return rnd().pick(verortungCache);
}

const uniqueName = (prefix) => `${prefix} ${VARIANT} ${exec.vu.idInTest}-${exec.vu.iterationInScenario}-${rnd().int(0, 99999)}`.substring(0, 70);

// Legt vor dem Test einen Grundbestand an, damit die Suche von Anfang an Treffer liefert.
export function setup() {
    const seedRandom = createRandom(42);
    const data = { bauvorhaben: [], abfragen: [], einrichtungen: 0 };
    for (let i = 0; i < SEED_BAUVORHABEN; i++) {
        const bv = api.createBauvorhaben(bauvorhaben(seedRandom, `Lasttest Bauvorhaben ${i}`, verortung(seedRandom)));
        if (!bv) continue;
        data.bauvorhaben.push(bv.id);
        for (const [typ, bezeichnung] of Object.entries(INFRASTRUKTUR_TYPEN)) {
            const einrichtung = infrastruktureinrichtung(seedRandom, typ, `Lasttest ${bezeichnung} ${i}`, bv.id);
            if (api.createInfrastruktur(einrichtung)) data.einrichtungen++;
        }
        for (let j = 0; j < 2; j++) {
            const abfrage = api.createAbfrage(
                weiteresVerfahren(`Lasttest Abfrage ${i}-${j}`, bv.id, verortung(seedRandom)),
            );
            if (!abfrage) continue;
            data.abfragen.push(abfrage.id);
            if (j === 1) {
                api.status(abfrage.id, 'freigabe');
                api.status(abfrage.id, 'in-bearbeitung-setzen');
                const geladen = api.getAbfrage(abfrage.id);
                if (geladen) api.patchSachbearbeitung(sachbearbeitung(geladen, 0));
            }
        }
    }
    if (data.bauvorhaben.length === 0) {
        throw new Error('Es konnten keine Testdaten angelegt werden. Läuft das Backend? (LOG_ERRORS=true zeigt Details)');
    }
    console.log(
        `Testdaten angelegt: ${data.bauvorhaben.length} Bauvorhaben, ${data.abfragen.length} Abfragen, ${data.einrichtungen} Infrastruktureinrichtungen`,
    );
    return data;
}

export function suche() {
    const r = rnd();
    const wort = r.pick(SUCHWOERTER);
    api.suggestion({ ...searchQuery(r, wort.substring(0, r.int(2, wort.length))), page: undefined, pageSize: undefined });
    think(r, 0.5, 1.5);
    const result = api.search(searchQuery(r, r.next() < 0.3 ? '' : wort));
    think(r);
    const treffer = result && result.searchResults ? result.searchResults : [];
    for (let i = 0; i < Math.min(2, treffer.length); i++) {
        const hit = r.pick(treffer);
        if (hit.type === 'BAUVORHABEN') {
            api.getBauvorhaben(hit.id);
            api.referencedAbfragen(hit.id);
            api.referencedInfrastruktur(hit.id);
        } else if (hit.type === 'ABFRAGE') {
            api.getAbfrage(hit.id);
            api.transitions(hit.id);
        } else if (hit.type === 'INFRASTRUKTUREINRICHTUNG') {
            api.openInfrastruktur(hit.id);
        }
        think(r);
    }
}

export function bearbeitung() {
    const r = rnd();
    const created = api.createBauvorhaben(bauvorhaben(r, uniqueName('Lasttest BV'), anyVerortung()));
    if (!created) return think(r);
    think(r);
    const bv = api.getBauvorhaben(created.id);
    if (bv) {
        bv.anmerkung = `Geändert durch den Lasttest (${exec.vu.iterationInScenario})`;
        api.updateBauvorhaben(bv);
    }
    think(r);
    const abfrage = api.createAbfrage(weiteresVerfahren(uniqueName('Lasttest Abfrage'), created.id, anyVerortung()));
    if (!abfrage) return think(r);
    think(r);
    const geladen = api.getAbfrage(abfrage.id);
    if (geladen) {
        geladen.anmerkung = 'Geändert durch den Lasttest';
        api.patchAngelegt(geladen);
    }
    think(r);
    api.referencedAbfragen(created.id);
    think(r);
}

// Statusübergänge wie im echten Prozess, jeweils mit Neuladen der Abfrage wie im Frontend.
// "sachbearbeitung" ist kein Statuswechsel, sondern das Speichern durch die Sachbearbeitung: Das Backend
// berechnet dabei die Bedarfe und überträgt sie an die Reporting-EAI (ab dem zweiten Mal als Aktualisierung).
const ABLAUF = [
    'freigabe',
    'in-bearbeitung-setzen',
    'sachbearbeitung',
    'verschicken-der-stellungnahme',
    'zurueck-an-sachbearbeitung',
    'sachbearbeitung',
    'erledigt-ohne-fachreferat',
    'erneute-bearbeitung-sachbearbeitung',
    'sachbearbeitung',
    'erledigt-ohne-fachreferat',
];

export function statuswechsel(data) {
    const r = rnd();
    const bauvorhabenId = data.bauvorhaben.length > 0 ? r.pick(data.bauvorhaben) : null;
    const abfrage = api.createAbfrage(weiteresVerfahren(uniqueName('Lasttest Status'), bauvorhabenId, anyVerortung()));
    if (!abfrage) return think(r);
    think(r);
    let geladen = api.getAbfrage(abfrage.id);
    if (geladen) {
        geladen.anmerkung = 'Vor Freigabe geändert';
        api.patchAngelegt(geladen);
    }
    let durchlauf = 0;
    for (const schritt of ABLAUF) {
        think(r, 0.5, 2);
        if (schritt === 'sachbearbeitung') {
            geladen = api.getAbfrage(abfrage.id);
            if (!geladen || !api.patchSachbearbeitung(sachbearbeitung(geladen, ++durchlauf))) return;
            continue;
        }
        if (!api.status(abfrage.id, schritt)) return;
        api.getAbfrage(abfrage.id);
        api.transitions(abfrage.id);
    }
    think(r);
}

// Reihum alle Typen. Der Service löscht nur Einrichtungen ohne Bauvorhaben: Diese werden am Ende wieder entfernt,
// die übrigen bleiben als wachsender Bestand für Suche und Bauvorhaben erhalten.
const TYPEN = Object.keys(INFRASTRUKTUR_TYPEN);

export function infrastruktur(data) {
    const r = rnd();
    const typ = TYPEN[(exec.vu.idInTest + exec.vu.iterationInScenario) % TYPEN.length];
    const bauvorhabenId = data.bauvorhaben.length > 0 && r.next() < 0.5 ? r.pick(data.bauvorhaben) : null;
    const name = uniqueName(`Lasttest ${INFRASTRUKTUR_TYPEN[typ]}`);
    const created = api.createInfrastruktur(infrastruktureinrichtung(r, typ, name, bauvorhabenId));
    if (!created) return think(r);
    think(r);
    const geladen = api.getInfrastruktur(created.id);
    if (geladen) {
        geladen.flaecheTeilgrundstueck = r.int(1000, 4000);
        api.updateInfrastruktur(geladen);
    }
    think(r);
    if (bauvorhabenId) {
        api.referencedInfrastruktur(bauvorhabenId);
    } else {
        api.deleteInfrastruktur(created.id);
    }
    think(r);
}

export function monitor() {
    scrape();
}

export function handleSummary(data) {
    const metric = (name, stat) => {
        const m = data.metrics[name];
        return m && m.values[stat] !== undefined ? m.values[stat] : NaN;
    };
    const lines = [
        `Variante: ${VARIANT}`,
        `Requests: ${metric('http_reqs', 'count')}, fehlgeschlagen: ${(metric('http_req_failed', 'rate') * 100).toFixed(2)} %`,
        `Antwortzeit p95: ${metric('http_req_duration', 'p(95)').toFixed(0)} ms`,
        `Backend Heap max: ${metric('backend_heap_used_mb', 'max').toFixed(0)} MB, ` +
            `Allokiert pro 1.000 Requests: ${((metric('backend_allocated_gb', 'value') * 1024 * 1000) / metric('http_reqs', 'count')).toFixed(0)} MB`,
        `Reporting Heap max: ${metric('reporting_heap_used_mb', 'max').toFixed(0)} MB`,
        '',
    ];
    return {
        stdout: lines.join('\n'),
        '/results/summary.json': JSON.stringify(data, null, 2),
    };
}
