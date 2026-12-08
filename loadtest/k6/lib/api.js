// Dünne Hülle um die Backend-API. Jeder Aufruf bekommt einen festen "name"-Tag, damit die Auswertung
// pro Endpunkt gruppiert und nicht pro konkreter ID aufgeteilt wird.
import http from 'k6/http';
import { check } from 'k6';
import exec from 'k6/execution';

export const BACKEND_URL = __ENV.BACKEND_URL || 'http://backend:8080';
const OAUTH_URL = __ENV.OAUTH_URL || 'http://oauth:8080/isi';

// Jede VU ist ein eigener Nutzer mit eigenem Token (sub = client_id), wie mehrere Personen im Frontend.
let token;
function authorization() {
    if (!token) {
        const user = exec.vu.idInTest > 0 ? `lasttest-vu-${exec.vu.idInTest}` : 'lasttest-setup';
        const response = http.post(
            `${OAUTH_URL}/token`,
            { grant_type: 'client_credentials', client_id: user, client_secret: 'loadtest', scope: 'openid' },
            { tags: { name: 'oauth_token' } },
        );
        if (response.status !== 200) {
            throw new Error(`Kein Token vom OAuth2-Mock erhalten: HTTP ${response.status}`);
        }
        token = response.json('access_token');
    }
    return `Bearer ${token}`;
}

// label unterscheidet die Checks eines Endpunkts, z. B. nach Einrichtungstyp. Der name-Tag bleibt dadurch gleich.
function call(method, path, body, name, expected, label) {
    const response = http.request(method, `${BACKEND_URL}${path}`, body === null ? null : JSON.stringify(body), {
        headers: { 'Content-Type': 'application/json', Authorization: authorization() },
        tags: { name },
        timeout: '120s',
        // Für http_req_failed zählen dieselben Statuscodes als Erfolg wie für den Check.
        responseCallback: http.expectedStatuses(...expected),
    });
    const checkName = `${name} → ${expected.join('/')}${label ? ` (${label})` : ''}`;
    const ok = check(response, { [checkName]: (r) => expected.includes(r.status) });
    if (!ok && __ENV.LOG_ERRORS === 'true') {
        console.warn(`${name}${label ? ` (${label})` : ''}: HTTP ${response.status} ${String(response.body).substring(0, 300)}`);
    }
    return ok ? response : null;
}

const json = (response) => (response ? response.json() : null);

export const api = {
    createBauvorhaben: (body) => json(call('POST', '/bauvorhaben', body, 'bauvorhaben_create', [201, 200])),
    getBauvorhaben: (id) => json(call('GET', `/bauvorhaben/${id}`, null, 'bauvorhaben_get', [200])),
    updateBauvorhaben: (body) => json(call('PUT', '/bauvorhaben', body, 'bauvorhaben_update', [200])),
    referencedAbfragen: (id) => call('GET', `/bauvorhaben/referenced/abfragen/${id}`, null, 'bauvorhaben_abfragen', [200]),
    referencedInfrastruktur: (id) =>
        call('GET', `/bauvorhaben/referenced/infrastruktureinrichtung/${id}`, null, 'bauvorhaben_infrastruktur', [200]),

    createInfrastruktur: (body) =>
        json(call('POST', '/infrastruktureinrichtung', body, 'infrastruktur_create', [201, 200], body.infrastruktureinrichtungTyp)),
    getInfrastruktur: (id, typ) => json(call('GET', `/infrastruktureinrichtung/${id}`, null, 'infrastruktur_get', [200], typ)),
    // Aus der Suche geöffnet: Ein anderer Nutzer kann die Einrichtung inzwischen gelöscht haben, 404 ist dann korrekt.
    openInfrastruktur: (id, typ) => call('GET', `/infrastruktureinrichtung/${id}`, null, 'infrastruktur_get', [200, 404], typ),
    updateInfrastruktur: (body) =>
        json(call('PUT', '/infrastruktureinrichtung', body, 'infrastruktur_update', [200], body.infrastruktureinrichtungTyp)),
    deleteInfrastruktur: (id, typ) =>
        call('DELETE', `/infrastruktureinrichtung/${id}`, null, 'infrastruktur_delete', [204, 200], typ),

    createAbfrage: (body) => json(call('POST', '/abfrage', body, 'abfrage_create', [201, 200])),
    getAbfrage: (id) => json(call('GET', `/abfrage/${id}`, null, 'abfrage_get', [200])),
    patchAngelegt: (body) => json(call('PATCH', `/abfrage/angelegt/${body.id}`, body, 'abfrage_patch_angelegt', [200])),
    patchSachbearbeitung: (body) =>
        json(call('PATCH', `/abfrage/in-bearbeitung-sachbearbeitung/${body.id}`, body, 'abfrage_patch_sachbearbeitung', [200])),
    transitions: (id) => call('GET', `/abfrage-status/${id}/transitions`, null, 'abfrage_transitions', [200]),
    status: (id, transition) =>
        call('PUT', `/abfrage-status/${id}/${transition}?anmerkung=Lasttest`, null, `status_${transition}`, [200]),

    suggestion: (body) => call('POST', '/search/searchword-suggestion', body, 'suche_vorschlag', [200]),
    search: (body) => json(call('POST', '/search/entities', body, 'suche_entitaeten', [200])),
};
