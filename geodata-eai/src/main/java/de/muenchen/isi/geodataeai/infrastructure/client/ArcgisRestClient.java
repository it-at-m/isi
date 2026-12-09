package de.muenchen.isi.geodataeai.infrastructure.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.muenchen.isi.geodataeai.infrastructure.entity.LayerResponse;
import de.muenchen.isi.geodataeai.infrastructure.entity.enums.FeatureServerLayer;
import de.muenchen.isi.geodataeai.infrastructure.entity.enums.GeometryType;
import de.muenchen.isi.geodataeai.infrastructure.entity.enums.SpatialRelation;
import de.muenchen.isi.geodataeai.infrastructure.entity.geometry.ArcgisPoint;
import de.muenchen.isi.geodataeai.infrastructure.entity.geometry.ArcgisRings;
import de.muenchen.isi.geodataeai.infrastructure.exception.ArcgisNonRequestException;
import de.muenchen.isi.geodataeai.infrastructure.exception.ClientNonRequestException;
import de.muenchen.isi.geodataeai.infrastructure.exception.ClientRequestException;
import de.muenchen.isi.geodataeai.infrastructure.exception.GeometryNotFoundException;
import java.math.BigDecimal;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class ArcgisRestClient {

    private static final String SPATIAL_REFERENCE_WGS_84 = "{ \"wkid\": 4326 }";

    private static final String GEOMETRY_PRECISION = "25";

    private final String featureServerUri;

    private final WebClient webClient;

    public ArcgisRestClient(@Value("${feature.server.uri}") final String featureServerUri, final WebClient webClient) {
        this.featureServerUri = featureServerUri;
        this.webClient = webClient;
    }

    /**
     * Die Methode führt den Request an den Arcgis-FeatureServer aus.
     *
     * @param layer der Layer im FeatureServer in dem sich das Feature befindet
     * @param operation welche auf die Geometry und die gewünschten Feature angewendet wird
     * @param geometry mit welcher die in Parameter typeRef gegebenen Feature geschnitten werden sollen
     * @param typeRef definiert die Datenstruktur welche von Arcgis erwartet und von dieser Methode
     *            zurückgegeben wird
     * @param <RESPONSE> als Type definiert in Parameter typeRef
     * @return die gefundenen Feature
     * @throws ArcgisNonRequestException
     * @throws ClientRequestException
     * @throws ClientNonRequestException
     */
    public <RESPONSE> RESPONSE getFeatureData(
            final FeatureServerLayer layer,
            final SpatialRelation operation,
            final Geometry geometry,
            final ParameterizedTypeReference<RESPONSE> typeRef) throws ArcgisNonRequestException, ClientRequestException, ClientNonRequestException {
        final var requestBody = this.createRequestBody(layer, operation, geometry);
        final RESPONSE response;
        try {
            response = this.webClient
                    .post()
                    .uri(URI.create(this.featureServerUri))
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData(requestBody))
                    .retrieve()
                    .onStatus(
                            httpStatusCode -> httpStatusCode.is4xxClientError() || httpStatusCode.is5xxServerError(),
                            clientResponse -> {
                                final var message = String.format(
                                        "Der FeatureServer hat mit Fehlerstatus %s geantwortet.",
                                        clientResponse.statusCode());
                                log.error(message);
                                return clientResponse.createException().flatMap(webClientResponseException -> {
                                    log.error(webClientResponseException.getMessage());
                                    return Mono.error(new ClientRequestException(message, webClientResponseException));
                                });
                            })
                    .bodyToMono(typeRef)
                    .onErrorMap(Predicate.not(ClientRequestException.class::isInstance), throwable -> {
                        final var message = "Es ist ein Fehler bei der Durchführung des Requests aufgetreten.";
                        log.error(message);
                        log.error(throwable.getMessage());
                        return new ClientNonRequestException(message, throwable);
                    })
                    .block();
        } catch (final Exception exception) {
            final var cause = exception.getCause();
            if (cause.getClass().equals(ClientRequestException.class)) {
                throw (ClientRequestException) cause;
            } else if (cause.getClass().equals(ClientNonRequestException.class)) {
                throw (ClientNonRequestException) cause;
            } else {
                final var message = "Im ArcgisClient ist ein allgemeiner Fehler aufgetreten.";
                log.error(message);
                throw new ClientNonRequestException(message, cause);
            }
        }
        this.checkResponse(response, layer);
        return response;
    }

    /**
     * Prüft die Antwort des FeatureServers. ArcGIS meldet fehlerhafte Anfragen meist mit HTTP-Status 200 und einem
     * Feld "error" statt der Layer. Ohne diese Prüfung würde der Aufrufer an den fehlenden Layern scheitern.
     *
     * @param response die Antwort des FeatureServers
     * @param layer der angefragte Layer
     * @throws ClientRequestException wenn der FeatureServer einen Fehler meldet oder keine Layer liefert
     */
    protected void checkResponse(final Object response, final FeatureServerLayer layer) throws ClientRequestException {
        if (response == null) {
            final var message = String.format(
                    "Der FeatureServer %s hat für den Layer %s (ID %d) eine leere Antwort geliefert.",
                    this.featureServerUri,
                    layer,
                    layer.getId());
            log.error(message);
            throw new ClientRequestException(message);
        }
        if (response instanceof LayerResponse<?> layerResponse) {
            final var error = layerResponse.getError();
            if (error != null) {
                final var details = error.getDetails() == null || error.getDetails().isEmpty()
                        ? ""
                        : " Details: " + String.join("; ", error.getDetails());
                final var message = String.format(
                        "Der FeatureServer %s hat für den Layer %s (ID %d) den Fehler %s gemeldet: %s.%s",
                        this.featureServerUri,
                        layer,
                        layer.getId(),
                        error.getCode(),
                        error.getMessage(),
                        details);
                log.error(message);
                throw new ClientRequestException(message);
            }
            if (layerResponse.getLayers() == null) {
                final var message = String.format(
                        "Der FeatureServer %s hat für den Layer %s (ID %d) keine Layer geliefert. "
                                + "Die URL muss auf den Query-Endpunkt eines FeatureServers zeigen (.../FeatureServer/query).",
                        this.featureServerUri,
                        layer,
                        layer.getId());
                log.error(message);
                throw new ClientRequestException(message);
            }
        }
    }

    /**
     * Erstellt den Request-Body für den Request an den Arcgis-FeatureServer.
     *
     * @param layer der Layer im FeatureServer in dem sich das Feature befindet
     * @param operation welche auf die Geometry und die gewünschten Feature angewendet wird
     * @param geometry mit welcher die in Parameter typeRef gegebenen Feature geschnitten werden sollen
     * @return den Body für den Request an den Arcgis-FeatureServer
     * @throws ArcgisNonRequestException
     */
    protected MultiValueMap<String, String> createRequestBody(
            final FeatureServerLayer layer,
            final SpatialRelation operation,
            final Geometry geometry) throws ArcgisNonRequestException {
        try {
            final MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
            requestBody.add("layerDefs", String.valueOf(layer.getId()));
            requestBody.add("geometry", this.createGeometryJson(geometry));
            requestBody.add("spatialRel", operation.getSpatialRel());
            requestBody.add(
                    "geometryType",
                    GeometryType.getGeometryTypeForGeometry(geometry).getGeometryTypeDescription());
            requestBody.add("inSR", SPATIAL_REFERENCE_WGS_84);
            requestBody.add("outSR", SPATIAL_REFERENCE_WGS_84);
            requestBody.add("geometryPrecision", GEOMETRY_PRECISION);
            requestBody.add("f", "json");
            return requestBody;
        } catch (final JsonProcessingException exception) {
            final var message = "Bei der Erstellung des Request-Body ist ein Fehler aufgetreten.";
            log.error(message);
            throw new ArcgisNonRequestException(message, exception);
        } catch (final GeometryNotFoundException exception) {
            log.error(exception.getMessage());
            throw new ArcgisNonRequestException(exception.getMessage(), exception);
        }
    }

    /**
     * Erstellt eine JSON-Representation der im Parameter gegebenen Geomtry für den Request an den
     * Arcgis-FeatureServer.
     *
     * @param geometry
     * @return die JSON-Representation der Geometry.
     * @throws GeometryNotFoundException falls die Geometry nicht unterstüzt wird.
     * @throws JsonProcessingException falls keine JSON-Representation erstellt werden konnte.
     */
    protected String createGeometryJson(final Geometry geometry)
            throws GeometryNotFoundException, JsonProcessingException {
        final String geometryJson;
        if (Polygon.class.equals(geometry.getClass())) {
            final var arcgisPolygon = this.createArcgisRings((Polygon) geometry);
            geometryJson = new ObjectMapper().writeValueAsString(arcgisPolygon);
        } else if (Point.class.equals(geometry.getClass())) {
            final var arcgisPoint = this.createPoint((Point) geometry);
            geometryJson = new ObjectMapper().writeValueAsString(arcgisPoint);
        } else {
            throw new GeometryNotFoundException(
                    "Für die im Request angedachte Geometry konnte kein JSON-Objekt erzeugt werden.");
        }
        return geometryJson;
    }

    protected ArcgisRings createArcgisRings(final Polygon polygon) {
        final List<List<List<BigDecimal>>> rings = new ArrayList<>();
        final var outerLinearRing = Arrays.stream(polygon.getExteriorRing().getCoordinates())
                .map(this::createRingCoordinate)
                .collect(Collectors.toList());
        rings.add(outerLinearRing);
        for (int index = 0; index < polygon.getNumInteriorRing(); index++) {
            final var hole = polygon.getInteriorRingN(index);
            final var linearRingHole = Arrays.stream(hole.getCoordinates())
                    .map(this::createRingCoordinate)
                    .collect(Collectors.toList());
            rings.add(linearRingHole);
        }
        final var arcgisPolygon = new ArcgisRings();
        arcgisPolygon.setRings(rings);
        return arcgisPolygon;
    }

    protected ArcgisPoint createPoint(final Point point) {
        final var arcisPoint = new ArcgisPoint();
        arcisPoint.setX(BigDecimal.valueOf(point.getX()));
        arcisPoint.setY(BigDecimal.valueOf(point.getY()));
        return arcisPoint;
    }

    protected List<BigDecimal> createRingCoordinate(final Coordinate coordinate) {
        return List.of(BigDecimal.valueOf(coordinate.getX()), BigDecimal.valueOf(coordinate.getY()));
    }
}
