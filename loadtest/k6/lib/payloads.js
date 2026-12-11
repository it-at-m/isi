// Erzeugt Bauvorhaben und Abfragen (Weiteres Verfahren) mit realistisch großen Verortungen.
// Die Verortung enthält wie in Produktion die vollständigen Polygone aller betroffenen Stadtbezirke,
// Bezirksteile, Viertel, Gemarkungen, Flurstücke, Kitaplanungsbereiche und Sprengel.

// Anzahl der Punkte pro großem Polygon (Stadtbezirk, Sprengel, ...). Bestimmt die Payload-Größe.
const POLYGON_POINTS = parseInt(__ENV.POLYGON_POINTS || '1500', 10);
const FLURSTUECK_POINTS = 40;
const CENTER = [11.5755, 48.1374];

export const STADTBEZIRKE = [
    ['01', 'Altstadt-Lehel'],
    ['02', 'Ludwigsvorstadt-Isarvorstadt'],
    ['05', 'Au-Haidhausen'],
    ['09', 'Neuhausen-Nymphenburg'],
    ['12', 'Schwabing-Freimann'],
    ['13', 'Bogenhausen'],
    ['16', 'Ramersdorf-Perlach'],
    ['21', 'Pasing-Obermenzing'],
];

export const SUCHWOERTER = [
    'Lasttest',
    'Wohnen',
    'Quartier',
    'Schule',
    'Kita',
    'Neubau',
    'Siedlung',
    'Ost',
    'West',
    'Kinderkrippe',
    'Kindergarten',
    'Hort',
    'Grundschule',
    'Mittelschule',
    'Nachbarschaftstreff',
];

// Alle Typen von Infrastruktureinrichtungen mit dem Namensteil, über den die Suche sie findet.
export const INFRASTRUKTUR_TYPEN = {
    KINDERKRIPPE: 'Kinderkrippe',
    KINDERGARTEN: 'Kindergarten',
    HAUS_FUER_KINDER: 'Haus für Kinder',
    GS_NACHMITTAG_BETREUUNG: 'Hort',
    GRUNDSCHULE: 'Grundschule',
    MITTELSCHULE: 'Mittelschule',
    NACHBARSCHAFTSTREFF: 'Nachbarschaftstreff',
};

const round = (value) => Number(value.toFixed(13));

// Sternförmiges Polygon: der Winkel steigt monoton, dadurch ist der Ring immer überschneidungsfrei.
function ring(random, centerX, centerY, radius, points) {
    const coordinates = [];
    for (let i = 0; i < points; i++) {
        const angle = (2 * Math.PI * i) / points;
        const r = radius * (0.85 + 0.15 * random.next());
        coordinates.push([round(centerX + r * Math.cos(angle) * 1.5), round(centerY + r * Math.sin(angle))]);
    }
    coordinates.push(coordinates[0]);
    return coordinates;
}

function multiPolygon(random, centerX, centerY, radius, points) {
    return { type: 'MultiPolygon', coordinates: [[ring(random, centerX, centerY, radius, points)]] };
}

export function verortung(random) {
    const x = CENTER[0] + (random.next() - 0.5) * 0.2;
    const y = CENTER[1] + (random.next() - 0.5) * 0.1;
    const big = () => multiPolygon(random, x, y, 0.01 + random.next() * 0.02, POLYGON_POINTS);
    const stadtbezirk = random.pick(STADTBEZIRKE);
    const gemarkung = (nummer) => ({
        nummer,
        name: `Gemarkung ${nummer}`,
        multiPolygon: big(),
        flurstuecke: [1, 2, 3].map((i) => ({
            nummer: `${nummer}/${i}`,
            flaecheQm: 1000 + i,
            zaehler: nummer,
            nenner: i,
            eigentumsart: 1,
            eigentumsartBedeutung: 'Privat',
            gemarkungNummer: nummer,
            multiPolygon: multiPolygon(random, x, y, 0.002, FLURSTUECK_POINTS),
        })),
    });
    return {
        multiPolygon: multiPolygon(random, x, y, 0.003, 60),
        stadtbezirke: [{ nummer: stadtbezirk[0], name: stadtbezirk[1], multiPolygon: big() }],
        bezirksteile: [1, 2].map((i) => ({ nummer: `${stadtbezirk[0]}.${i}`, multiPolygon: big() })),
        viertel: [1, 2, 3].map((i) => ({
            nummer: `${stadtbezirk[0]}.${i}.${i}`,
            flaecheQm: 100000 + i,
            multiPolygon: big(),
        })),
        gemarkungen: [random.int(1900, 1950), random.int(1951, 1999)].map(gemarkung),
        kitaplanungsbereiche: [1, 2].map((i) => ({
            kitaPlb: random.int(100, 999),
            kitaPlbT: `${stadtbezirk[0]}_${i}`,
            multiPolygon: big(),
        })),
        grundschulsprengel: [1, 2].map(() => ({ nummer: random.int(100, 999), multiPolygon: big() })),
        mittelschulsprengel: [{ nummer: random.int(100, 999), multiPolygon: big() }],
    };
}

export function bauvorhaben(random, name, verortungData) {
    return {
        nameVorhaben: name,
        grundstuecksgroesse: 12000,
        verfahrensstand: 'VORABFRAGE_OHNE_KONKRETEN_STAND',
        bauvorhabenNummer: `LT-${random.int(10000, 99999)}`,
        bebauungsplannummer: `BP-${random.int(1000, 9999)}`,
        anmerkung: 'Erstellt durch den Lasttest',
        sobonRelevant: 'FALSE',
        wesentlicheRechtsgrundlage: ['INNENBEREICH'],
        artFnp: ['WA'],
        verortung: verortungData,
        dokumente: [],
    };
}

const FOERDERMIX = {
    bezeichnungJahr: '2021',
    bezeichnung: 'Lasttest',
    foerderarten: [
        { bezeichnung: 'GW-freifinanziert', anteilProzent: 60 },
        { bezeichnung: 'GW-gefördert', anteilProzent: 40 },
    ],
};

// Sechs Bauraten je Variante erzeugen pro Abfrage viele Wohneinheiten- und Bedarfszeilen im Reporting.
function abfragevariante(nr) {
    const jahre = [2027, 2028, 2029, 2030, 2031, 2032];
    return {
        artAbfragevariante: 'WEITERES_VERFAHREN',
        abfragevariantenNr: nr,
        name: `Variante ${nr}`,
        wesentlicheRechtsgrundlage: ['INNENBEREICH'],
        realisierungVon: 2027,
        weGesamt: 120,
        gfWohnenSonderwohnformen: false,
        weSonderwohnformen: false,
        bauabschnitte: [
            {
                bezeichnung: 'Bauabschnitt 1',
                technical: false,
                baugebiete: [
                    {
                        bezeichnung: 'Baugebiet 1',
                        artBaulicheNutzung: 'WA',
                        realisierungVon: 2027,
                        weGeplant: 120,
                        technical: false,
                        bauraten: jahre.map((jahr) => ({ jahr, weGeplant: 20, foerdermix: FOERDERMIX })),
                    },
                ],
            },
        ],
    };
}

export function weiteresVerfahren(name, bauvorhabenId, verortungData) {
    return {
        artAbfrage: 'WEITERES_VERFAHREN',
        name,
        anmerkung: 'Erstellt durch den Lasttest',
        bauvorhaben: bauvorhabenId,
        sobonRelevant: 'FALSE',
        verfahrensstand: 'VORABFRAGE_OHNE_KONKRETEN_STAND',
        fristBearbeitung: '2027-06-30',
        mitzeichnungBeschlussentwurf: 'FALSE',
        verortung: verortungData,
        dokumente: [],
        abfragevariantenWeiteresVerfahren: [abfragevariante(1), abfragevariante(2)],
    };
}

// Einrichtungen haben nur eine Punktkoordinate, sind also klein. Im Stand vor der Optimierung lädt aber jede
// Einrichtung ihr Bauvorhaben samt großer Verortung mit (EAGER).
export function infrastruktureinrichtung(random, typ, name, bauvorhabenId) {
    const traeger = 'STAEDTISCHE_EINRICHTUNG';
    const schule = { anzahlKlassen: 12, anzahlPlaetze: 300, einrichtungstraeger: traeger };
    const felder = {
        KINDERKRIPPE: { anzahlKinderkrippePlaetze: 36, anzahlKinderkrippeGruppen: 3, einrichtungstraeger: traeger },
        KINDERGARTEN: { anzahlKindergartenPlaetze: 75, anzahlKindergartenGruppen: 3, einrichtungstraeger: traeger },
        HAUS_FUER_KINDER: {
            anzahlKinderkrippePlaetze: 24,
            anzahlKindergartenPlaetze: 50,
            anzahlHortPlaetze: 25,
            anzahlKinderkrippeGruppen: 2,
            anzahlKindergartenGruppen: 2,
            anzahlHortGruppen: 1,
            einrichtungstraeger: traeger,
        },
        GS_NACHMITTAG_BETREUUNG: {
            artGsNachmittagBetreuung: 'HORT',
            anzahlHortPlaetze: 50,
            anzahlHortGruppen: 2,
            einrichtungstraeger: traeger,
        },
        GRUNDSCHULE: { schule },
        MITTELSCHULE: { schule },
        NACHBARSCHAFTSTREFF: { kooperation: 'SOZ', sobonRelevant: 'FALSE' },
    };
    return {
        infrastruktureinrichtungTyp: typ,
        nameEinrichtung: name,
        bauvorhaben: bauvorhabenId,
        status: random.pick(['UNGESICHERTE_PLANUNG', 'GESICHERTE_PLANUNG', 'BESTAND']),
        anlassPlanung: 'NEUBAU_BEBAUUNGSPLAN',
        fertigstellungsjahr: random.int(2026, 2035),
        flaecheGesamtgrundstueck: 5000,
        flaecheTeilgrundstueck: 2500,
        verortung: {
            point: {
                type: 'Point',
                coordinates: [round(CENTER[0] + (random.next() - 0.5) * 0.2), round(CENTER[1] + (random.next() - 0.5) * 0.1)],
            },
        },
        ...felder[typ],
    };
}

// Ergänzt eine geladene Abfrage um die Angaben der Sachbearbeitung. Erst damit berechnet das Backend
// Wohneinheiten und Bedarfe und überträgt sie an die Reporting-EAI.
export function sachbearbeitung(abfrage, durchlauf) {
    for (const variante of abfrage.abfragevariantenWeiteresVerfahren || []) {
        variante.sobonOrientierungswertJahrPlanungsursaechlich = 'JAHR_2022';
        variante.stammdatenGueltigAb = '2024-01-01';
        variante.anmerkung = `Sachbearbeitung ${durchlauf}`;
    }
    abfrage.abfragevariantenSachbearbeitungWeiteresVerfahren = abfrage.abfragevariantenSachbearbeitungWeiteresVerfahren || [];
    return abfrage;
}

export function searchQuery(random, searchword) {
    const select = (value) => ({
        selectBauleitplanverfahren: value,
        selectBaugenehmigungsverfahren: value,
        selectWeiteresVerfahren: true,
        selectBauvorhaben: true,
        selectGrundschule: value,
        selectGsNachmittagBetreuung: value,
        selectHausFuerKinder: value,
        selectKindergarten: value,
        selectKinderkrippe: value,
        selectMittelschule: value,
        selectNachbarschaftstreff: value,
    });
    const query = {
        searchQuery: searchword,
        ...select(true),
        page: 1,
        pageSize: random.pick([20, 50]),
        sortBy: random.pick(['NAME', 'CREATED_DATE_TIME', 'LAST_MODIFIED_DATE_TIME']),
        sortOrder: random.pick(['ASC', 'DESC']),
    };
    if (random.next() < 0.3) {
        query.filterStadtbezirkNummer = [random.pick(STADTBEZIRKE)[0]];
    }
    return query;
}
