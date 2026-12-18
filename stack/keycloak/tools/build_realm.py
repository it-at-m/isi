"""Konfiguriert auf einem frischen Keycloak den Realm ISI per Admin-REST-API und exportiert ihn.

Aufruf: python -I build_realm.py <keycloak-url> <sso-authorisation_impl.json> <ausgabe.json>

Der Keycloak muss das Plugin aus ../plugins geladen haben (Mapper "oidc-authorities-mapper").
Rollen und Rechte kommen ausschließlich aus dem Autorisierungs-Export des Keycloaks der Stadt:
- jede Rollen-Policy "isi/<rolle>" wird eine Client-Rolle von "isi" (und ein Testbenutzer <rolle>)
- Resources, Policies und Permissions landen unverändert im Reiter Authorization des Clients "isi"
- das Plugin schreibt die erlaubten Resources als Claim "authorities" in die UserInfo, wie im Keycloak der Stadt
"""
import json
import sys
import urllib.parse
import urllib.request

BASE, AUTHZ_FILE, OUT = sys.argv[1], sys.argv[2], sys.argv[3]
REALM = "ISI"
CLIENT_SECRET = "isi-local-secret"
PASSWORD = "test"

# Reihenfolge und Namen der Testbenutzer. Rollen aus dem Export, die hier fehlen, kommen hinten dazu.
USER_NAMES = {
    "admin": ("Ada", "Admin"),
    "anwender": ("Anna", "Anwenderin"),
    "abfrageerstellung": ("Erik", "Erstellung"),
    "sachbearbeitung": ("Sabine", "Sachbearbeitung"),
    "bedarfsmeldung": ("Bernd", "Bedarfsmeldung"),
    "bedarfsmeldung_kita": ("Katrin", "Kita"),
    "bedarfsmeldung_schule": ("Stefan", "Schule"),
    "flaechenbedarfsmeldung": ("Flora", "Flaeche"),
    "bedarfsmeldung_sozialplanung": ("Sonja", "Sozialplanung"),
}


def request(method, path, body=None, token=None, form=None, expect_json=True):
    url = f"{BASE}{path}"
    headers = {}
    data = None
    if form is not None:
        data = urllib.parse.urlencode(form).encode()
        headers["Content-Type"] = "application/x-www-form-urlencoded"
    elif body is not None:
        data = json.dumps(body).encode()
        headers["Content-Type"] = "application/json"
    if token:
        headers["Authorization"] = f"Bearer {token}"
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    with urllib.request.urlopen(req) as resp:
        text = resp.read().decode()
        return json.loads(text) if expect_json and text else None


admin_token = request(
    "POST", "/realms/master/protocol/openid-connect/token",
    form={"grant_type": "password", "client_id": "admin-cli", "username": "admin", "password": "admin"},
)["access_token"]


def api(method, path, body=None, expect_json=True):
    return request(method, f"/admin/realms{path}", body, admin_token, expect_json=expect_json)


authorization = json.load(open(AUTHZ_FILE, encoding="utf-8"))
export_roles = set()
for policy in authorization["policies"]:
    if policy["type"] == "role":
        for role in json.loads(policy["config"]["roles"]):
            client, _, name = role["id"].partition("/")
            if client == "isi":
                export_roles.add(name)
role_names = [r for r in USER_NAMES if r in export_roles] + sorted(export_roles - set(USER_NAMES))
print(f"{len(role_names)} Rollen, {len(authorization['resources'])} Resources (Authorities)")

# Realm
api("POST", "", {
    "realm": REALM, "enabled": True, "displayName": "ISI (lokal)",
    "sslRequired": "none", "accessTokenLifespan": 1800, "ssoSessionIdleTimeout": 3600,
    "loginWithEmailAllowed": True, "duplicateEmailsAllowed": False,
}, expect_json=False)

# Client "isi": Login über das Gateway, Rollen im Token, Service-Account für Server-zu-Server-Aufrufe,
# Authorization wie im Keycloak der Stadt (Reiter "Authorization", Quelle der Authorities)
api("POST", f"/{REALM}/clients", {
    "clientId": "isi", "name": "ISI", "enabled": True, "protocol": "openid-connect",
    "publicClient": False, "secret": CLIENT_SECRET, "clientAuthenticatorType": "client-secret",
    "standardFlowEnabled": True, "directAccessGrantsEnabled": True, "serviceAccountsEnabled": True,
    "authorizationServicesEnabled": True,
    "redirectUris": ["http://localhost:12345/*", "http://127.0.0.1:12345/*", "http://localhost:8081/*"],
    "webOrigins": ["+"], "attributes": {"post.logout.redirect.uris": "+"},
}, expect_json=False)
isi = api("GET", f"/{REALM}/clients?clientId=isi")[0]["id"]

# ISI-Rollen als Client-Rollen. Die Rollen-Policies im Export verweisen per Name darauf ("isi/<rolle>").
for rolle in role_names:
    api("POST", f"/{REALM}/clients/{isi}/roles", {"name": rolle, "description": f"ISI-Rolle {rolle}"}, expect_json=False)

# Keycloak legt beim Einschalten von Authorization Beispiel-Resource, -Policy und -Permission an: entfernen,
# danach den Export aus dem Keycloak der Stadt importieren
authz = f"/{REALM}/clients/{isi}/authz/resource-server"
for policy in api("GET", f"{authz}/policy?max=500"):
    if policy["type"] in ("resource", "scope"):
        api("DELETE", f"{authz}/policy/{policy['id']}", expect_json=False)
for policy in api("GET", f"{authz}/policy?max=500"):
    api("DELETE", f"{authz}/policy/{policy['id']}", expect_json=False)
for resource in api("GET", f"{authz}/resource?max=500"):
    api("DELETE", f"{authz}/resource/{resource['_id']}", expect_json=False)
api("POST", f"{authz}/import", authorization, expect_json=False)


def mapper(name, mapper_type, config):
    return {"name": name, "protocol": "openid-connect", "protocolMapper": mapper_type, "config": config}


def claims(claim, json_type="String", userinfo=True, access=True, id_token=True, multivalued=False):
    config = {
        "claim.name": claim, "jsonType.label": json_type,
        "userinfo.token.claim": str(userinfo).lower(), "access.token.claim": str(access).lower(),
        "id.token.claim": str(id_token).lower(), "introspection.token.claim": "true",
    }
    if multivalued:
        config["multivalued"] = "true"
    return config


# Client-Scope "lhm-core": bildet die Claims des LHM-Keycloaks nach, die ISI auswertet
api("POST", f"/{REALM}/client-scopes", {
    "name": "lhm-core", "protocol": "openid-connect", "description": "Claims wie im LHM-Keycloak (lokal nachgebildet)",
    "attributes": {"include.in.token.scope": "true", "display.on.consent.screen": "false"},
    "protocolMappers": [
        mapper("username", "oidc-usermodel-property-mapper", {**claims("username"), "user.attribute": "username"}),
        mapper("surname", "oidc-usermodel-property-mapper", {**claims("surname"), "user.attribute": "lastName"}),
        mapper("givenname", "oidc-usermodel-property-mapper", {**claims("givenname"), "user.attribute": "firstName"}),
        mapper("department", "oidc-hardcoded-claim-mapper", {**claims("department"), "claim.value": "LHM-LOKAL"}),
        # Rollen unter resource_access.isi.roles auch in der UserInfo (liest das Frontend).
        # Im Access-Token stehen sie bereits über den Standard-Scope "roles".
        mapper("isi roles userinfo", "oidc-usermodel-client-role-mapper", {
            **claims("resource_access.isi.roles", access=False, id_token=False, multivalued=True),
            "usermodel.clientRoleMapping.clientId": "isi",
        }),
        # Authorities nur in der UserInfo (liest der UserInfoDataService des Backends). Das Plugin
        # authority-mapper wertet dafür die Permissions im Reiter Authorization des Clients aus.
        mapper("authorities", "oidc-authorities-mapper", {"authorities": "authorities", "userinfo.token.claim": "true"}),
    ],
}, expect_json=False)
scopes = {s["name"]: s["id"] for s in api("GET", f"/{REALM}/client-scopes")}
api("PUT", f"/{REALM}/clients/{isi}/default-client-scopes/{scopes['lhm-core']}", expect_json=False)

# Service-Account von "isi" (Server-zu-Server, z. B. Backend → Reporting-EAI) bekommt die Rolle admin
sa = api("GET", f"/{REALM}/clients/{isi}/service-account-user")
admin_role = api("GET", f"/{REALM}/clients/{isi}/roles/admin")
api("POST", f"/{REALM}/users/{sa['id']}/role-mappings/clients/{isi}", [admin_role], expect_json=False)

export = request(
    "POST", f"/admin/realms/{REALM}/partial-export?exportClients=true&exportGroupsAndRoles=true",
    token=admin_token,
)

# Partial-Export maskiert Secrets und enthält keine Benutzer: beides ergänzen
for client in export["clients"]:
    if client["clientId"] == "isi":
        client["secret"] = CLIENT_SECRET

users = []
for rolle in role_names:
    username = rolle.replace("_", "-")
    first, last = USER_NAMES.get(rolle, ("Test", rolle))
    users.append({
        "username": username, "enabled": True, "emailVerified": True,
        "firstName": first, "lastName": last, "email": f"{username}@example.org",
        "credentials": [{"type": "password", "value": PASSWORD, "temporary": False}],
        "clientRoles": {"isi": [rolle]},
    })
users.append({
    "username": "service-account-isi", "enabled": True, "serviceAccountClientId": "isi",
    "clientRoles": {"isi": ["admin"]},
})
export["users"] = users

with open(OUT, "w", encoding="utf-8") as file:
    json.dump(export, file, indent=2, ensure_ascii=False)
print(f"Realm exportiert nach {OUT}: {len(export['clients'])} Clients, {len(export['clientScopes'])} Client-Scopes, {len(users)} Benutzer")
