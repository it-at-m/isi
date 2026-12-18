package de.muenchen.isi.geodataeai.domain.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import de.muenchen.isi.geodataeai.domain.exception.FeatureRequestFailedException;
import de.muenchen.isi.geodataeai.domain.mapper.ResponseDomainMapperImpl;
import de.muenchen.isi.geodataeai.domain.model.type.GrundschulsprengelModel;
import de.muenchen.isi.geodataeai.domain.model.type.KitaplanungsbereichModel;
import de.muenchen.isi.geodataeai.infrastructure.client.ArcgisRestClient;
import de.muenchen.isi.geodataeai.infrastructure.entity.ArcgisError;
import de.muenchen.isi.geodataeai.infrastructure.entity.Feature;
import de.muenchen.isi.geodataeai.infrastructure.entity.LayerResponse;
import de.muenchen.isi.geodataeai.infrastructure.entity.enums.FeatureServerLayer;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Grundschulsprengel;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Kitaplanungsbereich;
import de.muenchen.isi.geodataeai.infrastructure.exception.ClientNonRequestException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FeatureListServiceTest {

    @Mock
    private ArcgisRestClient arcgisRestClient;

    private FeatureListService featureListService;

    @BeforeEach
    void beforeEach() {
        this.featureListService = new FeatureListService(new ResponseDomainMapperImpl(), arcgisRestClient);
    }

    @Test
    void getKitaplanungsbereicheEindeutigUndSortiert() throws Exception {
        when(
                arcgisRestClient.getFeatureAttributes(eq(FeatureServerLayer.KITAPLANUNGSBEREICHE), eq("1=1"), any())).thenReturn(
                        response(
                                kitaplanungsbereich(2215L, "22_15"),
                                kitaplanungsbereich(2145L, "21_45"),
                                kitaplanungsbereich(2215L, "22_15"),
                                kitaplanungsbereich(9999L, null)));

        final var result = featureListService.getKitaplanungsbereiche();

        assertThat(result.stream().map(KitaplanungsbereichModel::getKitaPlbT).toList(), contains("21_45", "22_15"));
    }

    @Test
    void getGrundschulsprengelNurGrundschulenEindeutigUndSortiert() throws Exception {
        when(
                arcgisRestClient.getFeatureAttributes(eq(FeatureServerLayer.GRUNDSCHULSPRENGEL), eq("EBENE=14"), any())).thenReturn(
                        response(
                                grundschulsprengel(302L, 14L),
                                grundschulsprengel(101L, 14L),
                                grundschulsprengel(101L, 14L),
                                grundschulsprengel(555L, 24L),
                                grundschulsprengel(null, 14L)));

        final var result = featureListService.getGrundschulsprengel();

        assertThat(result.stream().map(GrundschulsprengelModel::getSchulnummer).toList(), contains(101L, 302L));
    }

    @Test
    void getKitaplanungsbereicheOhneFeatures() throws Exception {
        when(arcgisRestClient.getFeatureAttributes(any(), any(), any())).thenReturn(new LayerResponse<>());

        assertThat(featureListService.getKitaplanungsbereiche().isEmpty(), is(true));
    }

    @Test
    void getKitaplanungsbereicheFehlerDesFeatureServers() throws Exception {
        final var response = new LayerResponse<Feature<Kitaplanungsbereich>>();
        response.setError(new ArcgisError());
        when(arcgisRestClient.getFeatureAttributes(any(), any(), any())).thenReturn(response);

        assertThrows(FeatureRequestFailedException.class, () -> featureListService.getKitaplanungsbereiche());
    }

    @Test
    void getGrundschulsprengelServerNichtErreichbar() throws Exception {
        when(arcgisRestClient.getFeatureAttributes(any(), any(), any())).thenThrow(
                new ClientNonRequestException("nicht erreichbar", null));

        assertThrows(FeatureRequestFailedException.class, () -> featureListService.getGrundschulsprengel());
    }

    @SafeVarargs
    private static <TYPE> LayerResponse<Feature<TYPE>> response(final TYPE... attributes) {
        final var response = new LayerResponse<Feature<TYPE>>();
        response.setFeatures(
                List.of(attributes)
                        .stream()
                        .map(attribute -> {
                            final var feature = new Feature<TYPE>();
                            feature.setAttributes(attribute);
                            return feature;
                        })
                        .toList());
        return response;
    }

    private static Kitaplanungsbereich kitaplanungsbereich(final Long kitaPlb, final String kitaPlbT) {
        final var kitaplanungsbereich = new Kitaplanungsbereich();
        kitaplanungsbereich.setKitaPlb(kitaPlb);
        kitaplanungsbereich.setKitaPlbT(kitaPlbT);
        return kitaplanungsbereich;
    }

    private static Grundschulsprengel grundschulsprengel(final Long schulnummer, final Long ebene) {
        final var grundschulsprengel = new Grundschulsprengel();
        grundschulsprengel.setSchulnummer(schulnummer);
        grundschulsprengel.setEbene(ebene);
        return grundschulsprengel;
    }
}
