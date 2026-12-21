/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2026
 */
package de.muenchen.isi.geodataeai.api.controller;

import de.muenchen.isi.geodataeai.api.dto.error.InformationResponseDto;
import de.muenchen.isi.geodataeai.api.dto.type.GrundschulsprengelDto;
import de.muenchen.isi.geodataeai.api.dto.type.KitaplanungsbereichDto;
import de.muenchen.isi.geodataeai.api.mapper.ResponseApiMapper;
import de.muenchen.isi.geodataeai.domain.exception.FeatureRequestFailedException;
import de.muenchen.isi.geodataeai.domain.service.FeatureListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/liste")
@Tag(
        name = "Controller für Listen aller Gebiete eines Layers",
        description = "API zum Abfragen aller Gebiete eines Layers ohne Geometrie, z. B. für Auswahllisten."
)
public class FeatureListController {

    private final FeatureListService featureListService;

    private final ResponseApiMapper responseApiMapper;

    @GetMapping("kitaplanungsbereiche")
    @Operation(summary = "Holt alle Kitaplanungsbereiche ohne Geometrie, sortiert nach Nummer.")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Kitaplanungsbereiche erfolgreich abgefragt."),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Bei der Erstellung oder Durchführung des Requests ist ein Fehler aufgetreten.",
                            content = @Content(schema = @Schema(implementation = InformationResponseDto.class))
                    ),
            }
    )
    public ResponseEntity<List<KitaplanungsbereichDto>> getAlleKitaplanungsbereiche()
            throws FeatureRequestFailedException {
        return ResponseEntity.ok(
                responseApiMapper.kitaplanungsbereicheModel2Dto(featureListService.getKitaplanungsbereiche()));
    }

    @GetMapping("grundschulsprengel")
    @Operation(summary = "Holt alle Grundschulsprengel ohne Geometrie, sortiert nach Schulnummer.")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Grundschulsprengel erfolgreich abgefragt."),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Bei der Erstellung oder Durchführung des Requests ist ein Fehler aufgetreten.",
                            content = @Content(schema = @Schema(implementation = InformationResponseDto.class))
                    ),
            }
    )
    public ResponseEntity<List<GrundschulsprengelDto>> getAlleGrundschulsprengel()
            throws FeatureRequestFailedException {
        return ResponseEntity.ok(
                responseApiMapper.grundschulsprengelModel2Dto(featureListService.getGrundschulsprengel()));
    }
}
