package de.muenchen.isi.geodataeai.infrastructure.client;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.muenchen.isi.geodataeai.infrastructure.entity.Feature;
import de.muenchen.isi.geodataeai.infrastructure.entity.LayerResponse;
import de.muenchen.isi.geodataeai.infrastructure.entity.enums.FeatureServerLayer;
import de.muenchen.isi.geodataeai.infrastructure.entity.enums.SpatialRelation;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.BebauungsplanUmgriff;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Kitaplanungsbereich;
import de.muenchen.isi.geodataeai.infrastructure.exception.ClientRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@ExtendWith(OutputCaptureExtension.class)
class ArcgisRestClientTest {

    private static final String BASE_URI = "https://geodaten.example.invalid/arcgis/rest/services";

    private ArcgisRestClient arcgisRestClient;

    @BeforeEach
    public void beforeEach() {
        this.arcgisRestClient = new ArcgisRestClient(BASE_URI, WebClient.create());
    }

    @Test
    void createQueryUri() {
        final var result = this.arcgisRestClient.createQueryUri(FeatureServerLayer.STADTBEZIRKE);

        assertThat(result.toString(), is(BASE_URI + "/Administrative_Gliederung/FeatureServer/15/query"));
    }

    @Test
    void createQueryUriEncodesUmlaute() {
        final var result = this.arcgisRestClient.createQueryUri(FeatureServerLayer.BEBAUUNGSPLAN_UMGRIFF);

        assertThat(result.toString(), is(BASE_URI + "/Bebauungspl%C3%A4ne/FeatureServer/3/query"));
    }

    @Test
    void createQueryUriWithTrailingSlashInBaseUri() {
        final var client = new ArcgisRestClient(BASE_URI + "/", WebClient.create());

        final var result = client.createQueryUri(FeatureServerLayer.GEMARKUNG);

        assertThat(result.toString(), is(BASE_URI + "/Gemarkungen/FeatureServer/96/query"));
    }

    @Test
    void createRequestBodyForLayerQuery() throws Exception {
        final var point = new GeometryFactory().createPoint(new Coordinate(11.57, 48.14));

        final var result = this.arcgisRestClient.createRequestBody(
                FeatureServerLayer.BEBAUUNGSPLAN_UMGRIFF,
                SpatialRelation.INTERSECTS,
                point);

        assertThat(result.containsKey("layerDefs"), is(false));
        assertThat(result.getFirst("outFields"), is("*"));
        assertThat(result.getFirst("geometryType"), is("esriGeometryPoint"));
        assertThat(result.getFirst("spatialRel"), is("esriSpatialRelIntersects"));
        assertThat(result.getFirst("f"), is("json"));
    }

    @Test
    void createRequestBodyWithoutGeometry() {
        final var result = this.arcgisRestClient.createRequestBodyWithoutGeometry("EBENE=14");

        assertThat(result.getFirst("where"), is("EBENE=14"));
        assertThat(result.getFirst("outFields"), is("*"));
        assertThat(result.getFirst("returnGeometry"), is("false"));
        assertThat(result.getFirst("f"), is("json"));
        assertThat(result.containsKey("geometry"), is(false));
    }

    @Test
    void getFeatureAttributesReadsResponseWithoutGeometry() throws Exception {
        final var responseBody = """
                {
                  "objectIdFieldName": "OBJECTID",
                  "exceededTransferLimit": true,
                  "features": [
                    { "attributes": { "OBJECTID": 1, "KITA_PLB": 2145, "KITA_PLB_T": "21_45" } }
                  ]
                }
                """;
        final var webClient = WebClient.builder()
                .exchangeFunction(request -> Mono.just(
                        ClientResponse.create(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(responseBody)
                                .build()))
                .build();
        final var client = new ArcgisRestClient(BASE_URI, webClient);

        final var result = client.getFeatureAttributes(
                FeatureServerLayer.KITAPLANUNGSBEREICHE,
                "1=1",
                new ParameterizedTypeReference<LayerResponse<Feature<Kitaplanungsbereich>>>() {
                });

        assertThat(result.getExceededTransferLimit(), is(true));
        assertThat(result.getFeatures().size(), is(1));
        assertThat(result.getFeatures().get(0).getAttributes().getKitaPlbT(), is("21_45"));
        assertThat(result.getFeatures().get(0).getGeometry(), is(nullValue()));
    }

    @Test
    void getFeatureDataReadsLayerQueryResponse() throws Exception {
        final var responseBody = """
                {
                  "objectIdFieldName": "OBJECTID",
                  "geometryType": "esriGeometryPolygon",
                  "spatialReference": { "wkid": 4326, "latestWkid": 4326 },
                  "features": [
                    {
                      "attributes": { "OBJECTID": 6438, "NR": "1752(8484)", "ART": "BEBPLAN" },
                      "geometry": { "rings": [[[11.5, 48.1], [11.6, 48.1], [11.6, 48.2], [11.5, 48.1]]] }
                    }
                  ]
                }
                """;
        final var webClient = WebClient.builder()
                .exchangeFunction(request -> Mono.just(
                        ClientResponse.create(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(responseBody)
                                .build()))
                .build();
        final var client = new ArcgisRestClient(BASE_URI, webClient);
        final var point = new GeometryFactory().createPoint(new Coordinate(11.57, 48.14));

        final var result = client.getFeatureData(
                FeatureServerLayer.BEBAUUNGSPLAN_UMGRIFF,
                SpatialRelation.INTERSECTS,
                point,
                new ParameterizedTypeReference<LayerResponse<Feature<BebauungsplanUmgriff>>>() {
                });

        assertThat(result.getError(), is(nullValue()));
        assertThat(result.getFeatures().size(), is(1));
        assertThat(result.getFeatures().get(0).getAttributes().getObjectId(), is(6438L));
        assertThat(result.getFeatures().get(0).getAttributes().getNr(), is("1752(8484)"));
        assertThat(result.getFeatures().get(0).getGeometry(), is(notNullValue()));
    }

    @Test
    void getFeatureDataLogsResponseBodyOnErrorStatus(final CapturedOutput output) {
        final var responseBody = "{\"error\":{\"code\":403,\"message\":\"You do not have permissions to access this resource\"}}";
        final var webClient = WebClient.builder()
                .exchangeFunction(request -> Mono.just(
                        ClientResponse.create(HttpStatus.FORBIDDEN)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(responseBody)
                                .build()))
                .build();
        final var client = new ArcgisRestClient(BASE_URI, webClient);
        final var point = new GeometryFactory().createPoint(new Coordinate(11.57, 48.14));

        assertThrows(ClientRequestException.class, () -> client.getFeatureData(
                FeatureServerLayer.BEBAUUNGSPLAN_UMGRIFF,
                SpatialRelation.INTERSECTS,
                point,
                new ParameterizedTypeReference<String>() {
                }));

        assertThat(output.getAll(), containsString("403 FORBIDDEN"));
        assertThat(output.getAll(), containsString("Antwort des FeatureServers: " + responseBody));
    }

    @Test
    void truncateResponseBodyKeepsShortBody() {
        assertThat(ArcgisRestClient.truncateResponseBody("kurz"), is("kurz"));
    }

    @Test
    void truncateResponseBodyCutsLongBody() {
        final var longBody = "x".repeat(ArcgisRestClient.MAX_LOGGED_RESPONSE_BODY_LENGTH + 500);

        final var result = ArcgisRestClient.truncateResponseBody(longBody);

        assertThat(result.length(), is(ArcgisRestClient.MAX_LOGGED_RESPONSE_BODY_LENGTH + " … (gekürzt)".length()));
        assertThat(result, endsWith(" … (gekürzt)"));
    }

    @Test
    void truncateResponseBodyHandlesEmptyBody() {
        assertThat(ArcgisRestClient.truncateResponseBody(null), is("<leer>"));
        assertThat(ArcgisRestClient.truncateResponseBody("  "), is("<leer>"));
    }
}
