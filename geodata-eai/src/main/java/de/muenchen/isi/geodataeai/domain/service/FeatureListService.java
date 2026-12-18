/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2026
 */
package de.muenchen.isi.geodataeai.domain.service;

import de.muenchen.isi.geodataeai.domain.exception.FeatureRequestFailedException;
import de.muenchen.isi.geodataeai.domain.mapper.ResponseDomainMapper;
import de.muenchen.isi.geodataeai.domain.model.type.GrundschulsprengelModel;
import de.muenchen.isi.geodataeai.domain.model.type.KitaplanungsbereichModel;
import de.muenchen.isi.geodataeai.infrastructure.client.ArcgisRestClient;
import de.muenchen.isi.geodataeai.infrastructure.entity.Feature;
import de.muenchen.isi.geodataeai.infrastructure.entity.LayerResponse;
import de.muenchen.isi.geodataeai.infrastructure.entity.enums.FeatureServerLayer;
import de.muenchen.isi.geodataeai.infrastructure.entity.enums.SchoolType;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Grundschulsprengel;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Kitaplanungsbereich;
import de.muenchen.isi.geodataeai.infrastructure.exception.ClientNonRequestException;
import de.muenchen.isi.geodataeai.infrastructure.exception.ClientRequestException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

/**
 * Liefert alle Gebiete eines Layers ohne Geometrie, z. B. für Auswahllisten im Frontend (ISI2-876).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FeatureListService {

    private final ResponseDomainMapper responseDomainMapper;

    private final ArcgisRestClient arcgisRestClient;

    /**
     * @return alle Kitaplanungsbereiche, je Bereich einmal und sortiert nach Nummer.
     * @throws FeatureRequestFailedException wenn der FeatureServer nicht oder fehlerhaft antwortet.
     */
    public List<KitaplanungsbereichModel> getKitaplanungsbereiche() throws FeatureRequestFailedException {
        final var attributes = this.readAttributes(
                FeatureServerLayer.KITAPLANUNGSBEREICHE,
                "1=1",
                new ParameterizedTypeReference<LayerResponse<Feature<Kitaplanungsbereich>>>() {
                });
        return eindeutigSortiert(
                attributes.stream().map(responseDomainMapper::kitaplanungsbereichAttributes2Model).toList(),
                KitaplanungsbereichModel::getKitaPlbT,
                Comparator.comparing(KitaplanungsbereichModel::getKitaPlb, Comparator.nullsLast(Comparator.naturalOrder())));
    }

    /**
     * @return alle Grundschulsprengel, je Schulnummer einmal und sortiert nach Schulnummer.
     * @throws FeatureRequestFailedException wenn der FeatureServer nicht oder fehlerhaft antwortet.
     */
    public List<GrundschulsprengelModel> getGrundschulsprengel() throws FeatureRequestFailedException {
        final var attributes = this.readAttributes(
                FeatureServerLayer.GRUNDSCHULSPRENGEL,
                "EBENE=" + SchoolType.GRUNDSCHULSPRENGEL.getLevel(),
                new ParameterizedTypeReference<LayerResponse<Feature<Grundschulsprengel>>>() {
                });
        return eindeutigSortiert(
                attributes
                        .stream()
                        .map(responseDomainMapper::grundschulsprengelAttributes2Model)
                        // Der Server filtert schon nach EBENE, die Prüfung schützt vor abweichenden Diensten.
                        .filter(sprengel -> Objects.equals(sprengel.getEbene(), (long) SchoolType.GRUNDSCHULSPRENGEL.getLevel()))
                        .toList(),
                sprengel -> sprengel.getSchulnummer() == null ? null : String.valueOf(sprengel.getSchulnummer()),
                Comparator.comparing(
                        GrundschulsprengelModel::getSchulnummer,
                        Comparator.nullsLast(Comparator.naturalOrder())));
    }

    /**
     * Entfernt Einträge ohne Schlüssel und doppelte Schlüssel (ein Gebiet kann aus mehreren Feature
     * bestehen).
     */
    private static <MODEL> List<MODEL> eindeutigSortiert(
            final List<MODEL> models,
            final Function<MODEL, String> key,
            final Comparator<MODEL> order) {
        return models
                .stream()
                .filter(model -> key.apply(model) != null)
                .collect(Collectors.toMap(key, Function.identity(), (first, second) -> first, LinkedHashMap::new))
                .values()
                .stream()
                .sorted(order)
                .toList();
    }

    private <TYPE_WITH_ATTRIBUTES> List<TYPE_WITH_ATTRIBUTES> readAttributes(
            final FeatureServerLayer layer,
            final String where,
            final ParameterizedTypeReference<LayerResponse<Feature<TYPE_WITH_ATTRIBUTES>>> typeRef) throws FeatureRequestFailedException {
        try {
            final var response = arcgisRestClient.getFeatureAttributes(layer, where, typeRef);
            if (response == null || response.getError() != null) {
                throw new ClientRequestException(
                        String.format(
                                "Der FeatureServer hat einen Fehler gemeldet: %s",
                                response == null ? "keine Antwort" : response.getError()));
            }
            if (Boolean.TRUE.equals(response.getExceededTransferLimit())) {
                log.warn("Der FeatureServer hat für Layer {} nicht alle Feature geliefert (Transfer-Limit).", layer);
            }
            return Objects.requireNonNullElse(response.getFeatures(), List.<Feature<TYPE_WITH_ATTRIBUTES>>of())
                    .stream()
                    .map(Feature::getAttributes)
                    .filter(Objects::nonNull)
                    .toList();
        } catch (ClientRequestException | ClientNonRequestException exception) {
            final var message = "Die Ermittlung aller Feature eines Layers ist fehlgeschlagen.";
            final var exceptionToThrow = new FeatureRequestFailedException(message, exception);
            log.error(message, exceptionToThrow);
            throw exceptionToThrow;
        }
    }
}
