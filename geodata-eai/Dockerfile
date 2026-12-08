# Laufzeit-Image wie bisher im OpenShift-S2I-Build (BuildConfig imageSource registry.redhat.io/ubi9/openjdk-21).
# Vor dem Livegang auf Tag + Digest pinnen (Renovate aktualisiert ihn dann), siehe
# https://refarch.oss.muenchen.de/templates/deploy.html#docker-images
FROM registry.access.redhat.com/ubi9/openjdk-21-runtime:latest

# Das Jar baut der Maven-Schritt im Workflow (action-maven-build) vor dem Image-Build.
COPY target/*.jar /deployments/application.jar
