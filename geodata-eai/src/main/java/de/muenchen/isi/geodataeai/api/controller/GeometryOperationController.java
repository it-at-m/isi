package de.muenchen.isi.geodataeai.api.controller;

import de.muenchen.isi.geodataeai.api.dto.error.InformationResponseDto;
import de.muenchen.isi.geodataeai.api.dto.geometry.MultiPolygonGeometryDto;
import de.muenchen.isi.geodataeai.api.mapper.RequestApiMapper;
import de.muenchen.isi.geodataeai.api.mapper.ResponseApiMapper;
import de.muenchen.isi.geodataeai.domain.exception.GeometryOperationFailedException;
import de.muenchen.isi.geodataeai.domain.service.GeometryOperationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/geometry/operation")
@Tag(
        name = "Controller für geometriespezifische Operationen im Standard EPSG:4326 (WGS84)",
        description = "API für geometriespezifische Operationen."
)
@Validated
public class GeometryOperationController {

    private final GeometryOperationService geometryOperationService;

    private final RequestApiMapper requestApiMapper;

    private final ResponseApiMapper responseApiMapper;

    @PostMapping("union")
    @Operation(summary = "Ermittelt die Vereinigung der Polygone für Multipolygon (im Standard EPSG:4326 (WGS84)).")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Multipolygon erfolgreich vereinigt."),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Bei der Erstellung oder Durchführung der Logik ist ein Fehler aufgetreten.",
                            content = @Content(schema = @Schema(implementation = InformationResponseDto.class))
                    ),
            }
    )
    public ResponseEntity<MultiPolygonGeometryDto> unify(
            @RequestBody @NotNull @Valid final MultiPolygonGeometryDto multiPolygon) throws GeometryOperationFailedException {
        var multiPolygonModel = requestApiMapper.dto2Model(multiPolygon);
        multiPolygonModel = geometryOperationService.unify(multiPolygonModel);
        final var multiPolygonDto = responseApiMapper.model2Dto(multiPolygonModel);
        return ResponseEntity.ok(multiPolygonDto);
    }
}
