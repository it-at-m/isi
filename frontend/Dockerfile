# Laufzeit-Image wie bisher im OpenShift-S2I-Build (helm: build.imageSource registry.redhat.io/ubi10/nginx-126).
# Vor dem Livegang auf Tag + Digest pinnen (Renovate aktualisiert ihn dann).
# Doku zum Basis-Image: https://github.com/sclorg/nginx-container
FROM registry.access.redhat.com/ubi10/nginx-126:latest

# Gebautes Frontend (npm run build -> dist/). Die Laufzeit-Konfiguration config.js wird in OpenShift
# per ConfigMap nach /opt/app-root/src/config.js gemountet.
COPY dist .

# Zusätzliche nginx-Konfiguration (Health-Endpoint). Der Router nutzt Hash-History,
# deshalb ist kein try_files-Fallback auf index.html nötig.
COPY docker/nginx/*.conf "${NGINX_DEFAULT_CONF_PATH}"

CMD ["nginx", "-g", "daemon off;"]
