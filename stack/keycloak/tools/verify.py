"""Prüft den lokalen Keycloak: Tokens, Claims, UserInfo, Rollen und Authorities je Testbenutzer.

Aufruf: python -I verify.py <sso-authorisation_impl.json>
Die erwarteten Authorities je Rolle werden aus den Resource-Permissions und Rollen-Policies der Datei berechnet.
"""
import base64
import json
import sys
import urllib.error
import urllib.parse
import urllib.request

sys.stdout.reconfigure(encoding="utf-8")
BASE = "http://keycloak:8100/auth/realms/ISI/protocol/openid-connect"
AUTHORIZATION = json.load(open(sys.argv[1], encoding="utf-8"))


def post(url, form):
    req = urllib.request.Request(url, urllib.parse.urlencode(form).encode(), method="POST")
    with urllib.request.urlopen(req) as resp:
        return json.loads(resp.read())


def get(url, token):
    req = urllib.request.Request(url, headers={"Authorization": f"Bearer {token}"})
    with urllib.request.urlopen(req) as resp:
        return json.loads(resp.read())


def payload(jwt):
    part = jwt.split(".")[1]
    return json.loads(base64.urlsafe_b64decode(part + "=" * (-len(part) % 4)))


policy_roles = {}
for policy in AUTHORIZATION["policies"]:
    if policy["type"] == "role":
        policy_roles[policy["name"]] = [r["id"].split("/", 1)[1] for r in json.loads(policy["config"]["roles"])]
expected = {}
for policy in AUTHORIZATION["policies"]:
    if policy["type"] == "resource":
        for resource in json.loads(policy["config"]["resources"]):
            for applied in json.loads(policy["config"]["applyPolicies"]):
                for rolle in policy_roles.get(applied, []):
                    expected.setdefault(rolle, set()).add(resource)

ok = True
for rolle in sorted({r for roles in policy_roles.values() for r in roles}):
    user = rolle.replace("_", "-")
    tokens = post(f"{BASE}/token", {
        "grant_type": "password", "client_id": "isi", "client_secret": "isi-local-secret",
        "username": user, "password": "test", "scope": "openid profile lhm-core",
    })
    access = payload(tokens["access_token"])
    info = get(f"{BASE}/userinfo", tokens["access_token"])
    roles_token = access.get("resource_access", {}).get("isi", {}).get("roles")
    roles_info = info.get("resource_access", {}).get("isi", {}).get("roles")
    authorities = set(info.get("authorities", []))
    checks = {
        "iss": access["iss"] == "http://keycloak:8100/auth/realms/ISI",
        "Rolle im Token": roles_token == [rolle],
        "Rolle in UserInfo": roles_info == [rolle],
        "Authorities": authorities == expected.get(rolle, set()),
        "Claims": all(info.get(c) for c in ("username", "surname", "givenname", "department", "email", "sub")),
        "keine Authorities im Token": "authorities" not in access,
    }
    ok &= all(checks.values())
    failed = [name for name, passed in checks.items() if not passed]
    print(f"{user:36s} Rolle={roles_token} Authorities={len(authorities):2d}/{len(expected.get(rolle, set())):2d} "
          f"{'OK' if not failed else 'FEHLER: ' + ', '.join(failed)}")
    if failed and "Claims" in failed:
        print("   UserInfo:", {k: v for k, v in info.items() if k != "authorities"})

# Server-zu-Server (Client Credentials, z. B. Backend → Reporting-EAI)
sa = post(f"{BASE}/token", {"grant_type": "client_credentials", "client_id": "isi", "client_secret": "isi-local-secret"})
sa_roles = payload(sa["access_token"]).get("resource_access", {}).get("isi", {}).get("roles")
print(f"{'Service-Account (client_credentials)':36s} Rolle={sa_roles} {'OK' if sa_roles == ['admin'] else 'FEHLER'}")
ok &= sa_roles == ["admin"]

# Login-Einstieg wie beim Gateway: Scopes "profile openid lhm-core" und Redirect auf das Gateway
params = urllib.parse.urlencode({
    "client_id": "isi", "response_type": "code", "scope": "profile openid lhm-core", "state": "x", "nonce": "y",
    "redirect_uri": "http://localhost:12345/login/oauth2/code/sso",
})
with urllib.request.urlopen(f"{BASE}/auth?{params}") as resp:
    page = resp.read().decode()
login_ok = 'id="kc-form-login"' in page or "kc-form-login" in page
print(f"{'Login-Seite für das Gateway':36s} {'OK' if login_ok else 'FEHLER'}")
ok &= login_ok
print("\nALLES OK" if ok else "\nES GIBT FEHLER")
sys.exit(0 if ok else 1)
