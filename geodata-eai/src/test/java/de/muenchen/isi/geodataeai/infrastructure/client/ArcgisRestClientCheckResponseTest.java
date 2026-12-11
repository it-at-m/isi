package de.muenchen.isi.geodataeai.infrastructure.client;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.muenchen.isi.geodataeai.infrastructure.entity.ArcgisError;
import de.muenchen.isi.geodataeai.infrastructure.entity.Feature;
import de.muenchen.isi.geodataeai.infrastructure.entity.LayerResponse;
import de.muenchen.isi.geodataeai.infrastructure.entity.enums.FeatureServerLayer;
import de.muenchen.isi.geodataeai.infrastructure.exception.ClientRequestException;
import java.util.List;
import org.junit.jupiter.api.Test;

class ArcgisRestClientCheckResponseTest {

    private static final String BASE_URI = "https://gsp.example.invalid/arcgis/rest/services";

    private final ArcgisRestClient arcgisRestClient = new ArcgisRestClient(BASE_URI, null);

    @Test
    void createQueryUri() {
        assertThat(
                arcgisRestClient.createQueryUri(FeatureServerLayer.FLURSTUECKE).toString(),
                is(BASE_URI + "/Stadtgrundkarte/FeatureServer/28/query"));
        assertThat(
                arcgisRestClient.createQueryUri(FeatureServerLayer.BEBAUUNGSPLAN_UMGRIFF).toString(),
                is(BASE_URI + "/Bebauungspl%C3%A4ne/FeatureServer/3/query"));
    }

    @Test
    void createQueryUriMitSchraegstrichAmEnde() {
        final var client = new ArcgisRestClient(BASE_URI + "/", null);
        assertThat(
                client.createQueryUri(FeatureServerLayer.STADTBEZIRKE).toString(),
                is(BASE_URI + "/Administrative_Gliederung/FeatureServer/15/query"));
    }

    @Test
    void checkResponseOk() {
        final var response = new LayerResponse<Feature<Object>>();
        response.setFeatures(List.of(new Feature<>()));
        assertDoesNotThrow(() -> arcgisRestClient.checkResponse(response, FeatureServerLayer.BAUBLOECKE));
    }

    @Test
    void checkResponseOhneTreffer() {
        final var response = new LayerResponse<Feature<Object>>();
        response.setFeatures(List.of());
        assertDoesNotThrow(() -> arcgisRestClient.checkResponse(response, FeatureServerLayer.BAUBLOECKE));
    }

    @Test
    void checkResponseArcgisError() {
        final var error = new ArcgisError();
        error.setCode(400);
        error.setMessage("Invalid URL");
        error.setDetails(List.of("Service not found"));
        final var response = new LayerResponse<Feature<Object>>();
        response.setError(error);

        final var exception = assertThrows(
                ClientRequestException.class,
                () -> arcgisRestClient.checkResponse(response, FeatureServerLayer.BAUBLOECKE));

        assertThat(exception.getMessage(), containsString(BASE_URI + "/Administrative_Gliederung/FeatureServer/18/query"));
        assertThat(exception.getMessage(), containsString("Layer BAUBLOECKE den Fehler 400 gemeldet: Invalid URL."));
        assertThat(exception.getMessage(), containsString("Details: Service not found"));
    }

    @Test
    void checkResponseOhneFeatures() {
        final var exception = assertThrows(
                ClientRequestException.class,
                () -> arcgisRestClient.checkResponse(new LayerResponse<Feature<Object>>(), FeatureServerLayer.FLURSTUECKE));

        assertThat(exception.getMessage(), containsString("Layer FLURSTUECKE keine Features geliefert"));
        assertThat(exception.getMessage(), containsString(".../arcgis/rest/services"));
    }

    @Test
    void checkResponseLeer() {
        final var exception = assertThrows(
                ClientRequestException.class,
                () -> arcgisRestClient.checkResponse(null, FeatureServerLayer.STADTBEZIRKE));

        assertThat(exception.getMessage(), containsString("leere Antwort"));
    }
}
