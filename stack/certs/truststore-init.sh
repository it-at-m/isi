#!/bin/sh
# Builds the Java truststore for the applications in the stack: the CA certificates of the JDK plus all certificates from /certs
# (./certs in the stack, files *.crt, *.cer or *.pem, PEM also with several certificates in one file).
# Runs in the container truststore-init (see ../docker-compose.yml) and writes to /truststore/cacerts.
# The applications read it via JAVA_TOOL_OPTIONS (-Djavax.net.ssl.trustStore=/truststore/cacerts).
set -e
ziel=/truststore/cacerts
passwort=changeit
jdk_cacerts="$(dirname "$(dirname "$(readlink -f "$(command -v java)")")")/lib/security/cacerts"

rm -f "$ziel"
cp -L "$jdk_cacerts" "$ziel"
chmod 644 "$ziel"

arbeit="$(mktemp -d /tmp/zertifikate.XXXXXX)"
for datei in /certs/*.crt /certs/*.cer /certs/*.pem; do
    [ -f "$datei" ] || continue
    name="$(basename "$datei")"
    name="$(echo "${name%.*}" | tr 'A-Z ' 'a-z_')"
    if grep -q "BEGIN CERTIFICATE" "$datei"; then
        # PEM, possibly several certificates in one file: store them separately, keytool only reads the first one.
        # Shell built-ins only, the image (ubi9-minimal) has no awk.
        n=0
        while IFS= read -r zeile || [ -n "$zeile" ]; do
            zeile="$(printf '%s' "$zeile" | tr -d '\r')"
            case "$zeile" in *"BEGIN CERTIFICATE"*) n=$((n + 1)) ;; esac
            [ "$n" -gt 0 ] && printf '%s\n' "$zeile" >> "$arbeit/$name-$n.pem"
        done < "$datei"
    else
        # DER (binary)
        cp "$datei" "$arbeit/$name-1.der"
    fi
done

anzahl=0
for einzel in "$arbeit"/*; do
    [ -f "$einzel" ] || continue
    alias="$(basename "$einzel")"
    alias="isi-stack-${alias%.*}"
    keytool -importcert -noprompt -keystore "$ziel" -storepass "$passwort" -alias "$alias" -file "$einzel" >/dev/null
    echo "Zertifikat übernommen: $alias ($(keytool -printcert -file "$einzel" 2>/dev/null | grep -m1 -E '^(Owner|Eigentümer):'))"
    anzahl=$((anzahl + 1))
done

if [ "$anzahl" = "0" ]; then
    echo "Keine Zertifikate in ./certs, der Truststore enthält nur die CA-Zertifikate des JDK."
    echo "Für Dienste der Stadt (z. B. gsp-test.muenchen.de) Root- und Zwischenzertifikat der Stadt nach stack/certs legen."
else
    echo "Truststore mit $anzahl zusätzlichen Zertifikaten erstellt: $ziel"
fi
