package de.muenchen.isi.geodataeai.infrastructure.client;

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
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Service
public class ArcgisRestClient {

    private static final String SPATIAL_REFERENCE_WGS_84 = "{ \"wkid\": 4326 }";

    private static final String GEOMETRY_PRECISION = "25";

    /**
     * Maximale Anzahl an Zeichen, die von der Fehlerantwort des FeatureServers geloggt werden.
     */
    static final int MAX_LOGGED_RESPONSE_BODY_LENGTH = 2000;

    private final String featureServerBaseUri;

    private final WebClient webClient;

    public ArcgisRestClient(
            @Value("${feature.server.base-uri}") final String featureServerBaseUri,
            final WebClient webClient) {
        this.featureServerBaseUri = featureServerBaseUri;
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
        return this.query(layer, this.createRequestBody(layer, operation, geometry), typeRef);
    }

    /**
     * Liest die Attribute aller Feature eines Layers ohne Geometrie, z. B. für Auswahllisten.
     *
     * @param layer der Layer im FeatureServer
     * @param where SQL-Bedingung für die Attribute der Feature, z. B. {@code 1=1} für alle
     * @param typeRef definiert die Datenstruktur welche von Arcgis erwartet und von dieser Methode
     *            zurückgegeben wird
     * @param <RESPONSE> als Type definiert in Parameter typeRef
     * @return die gefundenen Feature ohne Geometrie
     * @throws ClientRequestException
     * @throws ClientNonRequestException
     */
    public <RESPONSE> RESPONSE getFeatureAttributes(
            final FeatureServerLayer layer,
            final String where,
            final ParameterizedTypeReference<RESPONSE> typeRef) throws ClientRequestException, ClientNonRequestException {
        return this.query(layer, this.createRequestBodyWithoutGeometry(where), typeRef);
    }

    private <RESPONSE> RESPONSE query(
            final FeatureServerLayer layer,
            final MultiValueMap<String, String> requestBody,
            final ParameterizedTypeReference<RESPONSE> typeRef) throws ClientRequestException, ClientNonRequestException {
        final RESPONSE response;
        try {
            response = this.webClient
                    .post()
                    .uri(this.createQueryUri(layer))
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
                                    log.error(
                                            "Antwort des FeatureServers: {}",
                                            truncateResponseBody(webClientResponseException.getResponseBodyAsString()));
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
     * Prüft die Antwort des FeatureServers. ArcGIS meldet fehlerhafte Anfragen meist mit HTTP-Status
     * 200 und einem
     * Feld "error" statt der Layer. Ohne diese Prüfung würde der Aufrufer an den fehlenden Layern
     * scheitern.
     *
     * @param response die Antwort des FeatureServers
     * @param layer der angefragte Layer
     * @throws ClientRequestException wenn der FeatureServer einen Fehler meldet oder keine Layer
     *             liefert
     */
    protected void checkResponse(final Object response, final FeatureServerLayer layer) throws ClientRequestException {
        if (response == null) {
            final var message = String.format(
                    "Der FeatureServer %s hat für den Layer %s eine leere Antwort geliefert.",
                    this.createQueryUri(layer),
                    layer);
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
                        "Der FeatureServer %s hat für den Layer %s den Fehler %s gemeldet: %s.%s",
                        this.createQueryUri(layer),
                        layer,
                        error.getCode(),
                        error.getMessage(),
                        details);
                log.error(message);
                throw new ClientRequestException(message);
            }
            if (layerResponse.getFeatures() == null) {
                final var message = String.format(
                        "Der FeatureServer %s hat für den Layer %s keine Features geliefert. "
                                + "Die Basis-URL muss auf die ArcGIS-REST-Dienste zeigen (.../arcgis/rest/services).",
                        this.createQueryUri(layer),
                        layer);
                log.error(message);
                throw new ClientRequestException(message);
            }
        }
    }

    /**
     * Erstellt die URI für die Abfrage des Layers im FeatureServer-Dienst.
     * <p>
     * Abgefragt wird der einzelne Layer und nicht der gesamte Dienst
     * ({@code /FeatureServer/query?layerDefs=...}),
     * da die Abfrage auf Dienstebene nicht bei jedem Dienst anonym erlaubt ist (z. B. Bebauungspläne
     * auf gsp-test).
     *
     * @param layer der Layer im FeatureServer in dem sich das Feature befindet
     * @return die URI im Format {@code <base-uri>/<Dienst>/FeatureServer/<Layer-ID>/query}
     */
    protected URI createQueryUri(final FeatureServerLayer layer) {
        return UriComponentsBuilder.fromUriString(this.featureServerBaseUri)
                .pathSegment(layer.getService(), "FeatureServer", String.valueOf(layer.getId()), "query")
                .build()
                .encode()
                .toUri();
    }

    /**
     * Kürzt die Fehlerantwort des FeatureServers für das Logging, damit z. B. lange HTML-Fehlerseiten
     * das Log nicht fluten.
     *
     * @param responseBody die Fehlerantwort des FeatureServers
     * @return die Fehlerantwort, gekürzt auf {@link #MAX_LOGGED_RESPONSE_BODY_LENGTH} Zeichen, oder ein
     *         Hinweis bei leerer Antwort
     */
    static String truncateResponseBody(final String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return "<leer>";
        }
        if (responseBody.length() <= MAX_LOGGED_RESPONSE_BODY_LENGTH) {
            return responseBody;
        }
        return responseBody.substring(0, MAX_LOGGED_RESPONSE_BODY_LENGTH) + " … (gekürzt)";
    }

    /**
     * Erstellt den Request-Body für eine Abfrage der Attribute ohne Geometrie.
     *
     * @param where SQL-Bedingung für die Attribute der Feature
     * @return den Body für den Request an den Arcgis-FeatureServer
     */
    protected MultiValueMap<String, String> createRequestBodyWithoutGeometry(final String where) {
        final MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
        requestBody.add("where", where);
        requestBody.add("outFields", "*");
        requestBody.add("returnGeometry", "false");
        requestBody.add("f", "json");
        return requestBody;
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
            requestBody.add("outFields", "*");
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
        } catch (final JacksonException exception) {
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
     * @throws JacksonException falls keine JSON-Representation erstellt werden konnte.
     */
    protected String createGeometryJson(final Geometry geometry) throws GeometryNotFoundException {
        final String geometryJson;
        if (Polygon.class.equals(geometry.getClass())) {
            final var arcgisPolygon = this.createArcgisRings((Polygon) geometry);
            geometryJson = new JsonMapper().writeValueAsString(arcgisPolygon);
        } else if (Point.class.equals(geometry.getClass())) {
            final var arcgisPoint = this.createPoint((Point) geometry);
            geometryJson = new JsonMapper().writeValueAsString(arcgisPoint);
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
