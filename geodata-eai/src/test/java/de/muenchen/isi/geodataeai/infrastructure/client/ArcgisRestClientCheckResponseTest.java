package de.muenchen.isi.geodataeai.infrastructure.client;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.muenchen.isi.geodataeai.infrastructure.entity.ArcgisError;
import de.muenchen.isi.geodataeai.infrastructure.entity.Layer;
import de.muenchen.isi.geodataeai.infrastructure.entity.LayerResponse;
import de.muenchen.isi.geodataeai.infrastructure.entity.enums.FeatureServerLayer;
import de.muenchen.isi.geodataeai.infrastructure.exception.ClientRequestException;
import java.util.List;
import org.junit.jupiter.api.Test;

class ArcgisRestClientCheckResponseTest {

    private static final String URI = "https://gsp.example.invalid/arcgis/rest/services/basis/FeatureServer/query";

    private final ArcgisRestClient arcgisRestClient = new ArcgisRestClient(URI, null);

    @Test
    void checkResponseOk() {
        final var response = new LayerResponse<Layer>();
        response.setLayers(List.of(new Layer()));
        assertDoesNotThrow(() -> arcgisRestClient.checkResponse(response, FeatureServerLayer.BAUBLOECKE));
    }

    @Test
    void checkResponseArcgisError() {
        final var error = new ArcgisError();
        error.setCode(400);
        error.setMessage("Invalid URL");
        error.setDetails(List.of("Service basis not found"));
        final var response = new LayerResponse<Layer>();
        response.setError(error);

        final var exception = assertThrows(
                ClientRequestException.class,
                () -> arcgisRestClient.checkResponse(response, FeatureServerLayer.BAUBLOECKE));

        assertThat(exception.getMessage(), containsString(URI));
        assertThat(exception.getMessage(), containsString("BAUBLOECKE (ID 11)"));
        assertThat(exception.getMessage(), containsString("den Fehler 400 gemeldet: Invalid URL."));
        assertThat(exception.getMessage(), containsString("Details: Service basis not found"));
    }

    @Test
    void checkResponseOhneLayer() {
        final var exception = assertThrows(
                ClientRequestException.class,
                () -> arcgisRestClient.checkResponse(new LayerResponse<Layer>(), FeatureServerLayer.FLURSTUECKE));

        assertThat(exception.getMessage(), containsString("FLURSTUECKE (ID 189) keine Layer geliefert"));
        assertThat(exception.getMessage(), containsString(".../FeatureServer/query"));
    }

    @Test
    void checkResponseLeer() {
        final var exception = assertThrows(
                ClientRequestException.class,
                () -> arcgisRestClient.checkResponse(null, FeatureServerLayer.STADTBEZIRKE));

        assertThat(exception.getMessage(), containsString("leere Antwort"));
    }
}
