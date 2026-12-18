# Note: For base images an architecture-agnostic SHA is always preferred, see https://refarch.oss.muenchen.de/templates/deploy.html#docker-images for more info.

# For documentation see https://github.com/sclorg/nginx-container
FROM registry.access.redhat.com/ubi10/nginx-126:10.2-1794217665@sha256:903aca1f9fa61c438f3629b35e5e66bbeac25e370608c9875cf996123dfb62e1

# Copy built web application (npm run build -> dist/). In OpenShift the runtime configuration config.js
# is mounted from a ConfigMap to /opt/app-root/src/config.js.
COPY dist .

# Copy custom nginx configurations (health and SBOM endpoints, compression, logging). The router uses hash history,
# so no try_files fallback to index.html is needed.
COPY docker/nginx/*.conf "${NGINX_DEFAULT_CONF_PATH}"

# Start the web server
CMD ["nginx", "-g", "daemon off;"]
