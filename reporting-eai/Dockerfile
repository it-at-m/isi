# Note: For base images an architecture-agnostic SHA is always preferred, see https://refarch.oss.muenchen.de/templates/deploy.html#docker-images for more info.

# For documentation see https://rh-openjdk.github.io/redhat-openjdk-containers/
FROM registry.access.redhat.com/ubi9/openjdk-21-runtime:1.24@sha256:1b6aaa0c6a87d0edf75abdb4f57f52d49b3cd2a82bc23578323bec3c51aac1fe

# Copy runnable jar to deployments (built by the Maven step of the workflow before the image build)
COPY target/*.jar /deployments/application.jar
