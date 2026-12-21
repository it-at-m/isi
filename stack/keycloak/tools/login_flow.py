"""Spielt einen Browser-Login über das Refarch-Gateway durch und liest danach /api/sso/userinfo.

Ersetzt den hosts-Eintrag "127.0.0.1 keycloak": Anfragen an keycloak:8100 gehen an localhost:8100,
mit Host-Header keycloak:8100.
"""
import html
import http.client
import json
import re
import sys
import urllib.parse

sys.stdout.reconfigure(encoding="utf-8")
USER = sys.argv[1] if len(sys.argv) > 1 else "admin"
cookies = {}  # Host -> {name: value}


def request(method, url, body=None):
    parts = urllib.parse.urlsplit(url)
    host = parts.netloc
    connect = "localhost:8100" if host == "keycloak:8100" else host
    conn = http.client.HTTPConnection(connect, timeout=30)
    path = parts.path + (f"?{parts.query}" if parts.query else "")
    headers = {"Host": host, "User-Agent": "isi-login-test"}
    jar = cookies.setdefault(host, {})
    if jar:
        headers["Cookie"] = "; ".join(f"{k}={v}" for k, v in jar.items())
    if body is not None:
        body = urllib.parse.urlencode(body)
        headers["Content-Type"] = "application/x-www-form-urlencoded"
    conn.request(method, path, body, headers)
    resp = conn.getresponse()
    for header, value in resp.getheaders():
        if header.lower() == "set-cookie":
            name, _, rest = value.partition("=")
            jar[name.strip()] = rest.split(";", 1)[0]
    data = resp.read().decode(errors="replace")
    location = resp.getheader("Location")
    if location:
        location = urllib.parse.urljoin(url, location)
    return resp.status, location, data


def follow(method, url, body=None, limit=10):
    for _ in range(limit):
        status, location, data = request(method, url, body)
        print(f"  {method} {url[:110]} -> {status}")
        if status in (301, 302, 303, 307) and location:
            method, url, body = "GET", location, None
            continue
        return status, url, data
    raise RuntimeError("Zu viele Weiterleitungen")


print(f"1) Gateway aufrufen, Weiterleitung zum Keycloak-Login ({USER})")
status, url, page = follow("GET", "http://localhost:12345/")
assert "keycloak:8100" in url and "kc-form-login" in page, f"Keine Keycloak-Login-Seite: {url}"
action = html.unescape(re.search(r'id="kc-form-login"[^>]*action="([^"]+)"', page).group(1))

print("2) Anmelden und zurück zum Gateway")
status, url, page = follow("POST", action, {"username": USER, "password": "test", "credentialId": ""})
assert url.startswith("http://localhost:12345"), f"Nicht zum Gateway zurückgekehrt: {url}"

print("3) /api/sso/userinfo über das Gateway")
status, _, body = request("GET", "http://localhost:12345/api/sso/userinfo")
print(f"  -> {status}")
info = json.loads(body)
print(f"  sub={info.get('sub')} username={info.get('username')} givenname={info.get('givenname')} "
      f"surname={info.get('surname')} department={info.get('department')}")
print(f"  resource_access.isi.roles={info.get('resource_access', {}).get('isi', {}).get('roles')}")
print(f"  authorities={len(info.get('authorities', []))}")
assert status == 200 and info.get("resource_access", {}).get("isi", {}).get("roles") and info.get("authorities")
print("\nLOGIN ÜBER DAS GATEWAY OK")
