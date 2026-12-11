package de.muenchen.isi.geodataeai.api.controller;

import de.muenchen.isi.geodataeai.api.dto.FeatureCollectionDto;
import de.muenchen.isi.geodataeai.api.dto.FeatureDto;
import de.muenchen.isi.geodataeai.api.dto.error.InformationResponseDto;
import de.muenchen.isi.geodataeai.api.dto.geometry.PointGeometryDto;
import de.muenchen.isi.geodataeai.api.dto.type.BaublockDto;
import de.muenchen.isi.geodataeai.api.dto.type.BebauungsplanUmgriffDto;
import de.muenchen.isi.geodataeai.api.dto.type.BezirksteilDto;
import de.muenchen.isi.geodataeai.api.dto.type.FlurstueckDto;
import de.muenchen.isi.geodataeai.api.dto.type.GemarkungDto;
import de.muenchen.isi.geodataeai.api.dto.type.GrundschulsprengelDto;
import de.muenchen.isi.geodataeai.api.dto.type.KitaplanungsbereichDto;
import de.muenchen.isi.geodataeai.api.dto.type.MittelschulsprengelDto;
import de.muenchen.isi.geodataeai.api.dto.type.StadtbezirkDto;
import de.muenchen.isi.geodataeai.api.dto.type.ViertelDto;
import de.muenchen.isi.geodataeai.api.mapper.RequestApiMapper;
import de.muenchen.isi.geodataeai.api.mapper.ResponseApiMapper;
import de.muenchen.isi.geodataeai.domain.exception.FeatureRequestFailedException;
import de.muenchen.isi.geodataeai.domain.service.PointFeatureService;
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
@RequestMapping("/point")
@Tag(
        name = "Controller zur Extraktion von Feature auf Basis von Punkt-Koordinaten im Standard EPSG:4326 (WGS84)",
        description = "API zum Abfragen des FeatureServers für Punkt-Koordinaten."
)
@Validated
public class PointFeatureController {

    private final PointFeatureService pointFeatureService;

    private final RequestApiMapper requestApiMapper;

    private final ResponseApiMapper responseApiMapper;

    @PostMapping("stadtbezirke")
    @Operation(summary = "Holt die Stadtbezirke die sich mit dem Punkt (im Standard EPSG:4326 (WGS84)) überschneiden.")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Stadtbezirke erfolgreich abgefragt."),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Bei der Erstellung oder Durchführung des Requests ist ein Fehler aufgetreten.",
                            content = @Content(schema = @Schema(implementation = InformationResponseDto.class))
                    ),
            }
    )
    public ResponseEntity<FeatureCollectionDto<FeatureDto<StadtbezirkDto>>> getStadtbezirke(
            @RequestBody @NotNull @Valid final PointGeometryDto point) throws FeatureRequestFailedException {
        final var pointModel = requestApiMapper.dto2Model(point);
        final var featureCollectionModel = pointFeatureService.getStadtbezirke(pointModel);
        final var featureCollectionDto = responseApiMapper.stadtbezirkeModel2Dto(featureCollectionModel);
        return ResponseEntity.ok(featureCollectionDto);
    }

    @PostMapping("gemarkungen")
    @Operation(summary = "Holt die Gemarkungen die sich mit dem Punkt (im Standard EPSG:4326 (WGS84)) überschneiden.")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Gemarkungen erfolgreich abgefragt."),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Bei der Erstellung oder Durchführung des Requests ist ein Fehler aufgetreten.",
                            content = @Content(schema = @Schema(implementation = InformationResponseDto.class))
                    ),
            }
    )
    public ResponseEntity<FeatureCollectionDto<FeatureDto<GemarkungDto>>> getGemarkungen(
            @RequestBody @NotNull @Valid final PointGeometryDto point) throws FeatureRequestFailedException {
        final var pointModel = requestApiMapper.dto2Model(point);
        final var featureCollectionModel = pointFeatureService.getGemarkungen(pointModel);
        final var featureCollectionDto = responseApiMapper.gemarkungenModel2Dto(featureCollectionModel);
        return ResponseEntity.ok(featureCollectionDto);
    }

    @PostMapping("flurstuecke")
    @Operation(summary = "Holt die Flurstücke die sich mit dem Punkt (im Standard EPSG:4326 (WGS84)) überschneiden.")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Flurstücke erfolgreich abgefragt."),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Bei der Erstellung oder Durchführung des Requests ist ein Fehler aufgetreten.",
                            content = @Content(schema = @Schema(implementation = InformationResponseDto.class))
                    ),
            }
    )
    public ResponseEntity<FeatureCollectionDto<FeatureDto<FlurstueckDto>>> getFlurstuecke(
            @RequestBody @NotNull @Valid final PointGeometryDto point) throws FeatureRequestFailedException {
        final var pointModel = requestApiMapper.dto2Model(point);
        final var featureCollectionModel = pointFeatureService.getFlurstuecke(pointModel);
        final var featureCollectionDto = responseApiMapper.flurstueckeModel2Dto(featureCollectionModel);
        return ResponseEntity.ok(featureCollectionDto);
    }

    @PostMapping("bezirksteile")
    @Operation(summary = "Holt die Bezirksteile die sich mit dem Punkt (im Standard EPSG:4326 (WGS84)) überschneiden.")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Bezirksteile erfolgreich abgefragt."),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Bei der Erstellung oder Durchführung des Requests ist ein Fehler aufgetreten.",
                            content = @Content(schema = @Schema(implementation = InformationResponseDto.class))
                    ),
            }
    )
    public ResponseEntity<FeatureCollectionDto<FeatureDto<BezirksteilDto>>> getBezirksteile(
            @RequestBody @NotNull @Valid final PointGeometryDto point) throws FeatureRequestFailedException {
        final var pointModel = requestApiMapper.dto2Model(point);
        final var featureCollectionModel = pointFeatureService.getBezirksteile(pointModel);
        final var featureCollectionDto = responseApiMapper.bezirksteilModel2Dto(featureCollectionModel);
        return ResponseEntity.ok(featureCollectionDto);
    }

    @PostMapping("grundschulsprengel")
    @Operation(
            summary = "Holt die Grundschulsprengel die sich mit dem Punkt (im Standard EPSG:4326 (WGS84)) überschneiden."
    )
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
    public ResponseEntity<FeatureCollectionDto<FeatureDto<GrundschulsprengelDto>>> getGrundschulsprengel(
            @RequestBody @NotNull @Valid final PointGeometryDto point) throws FeatureRequestFailedException {
        final var pointModel = requestApiMapper.dto2Model(point);
        final var featureCollectionModel = pointFeatureService.getGrundschulsprengel(pointModel);
        final var featureCollectionDto = responseApiMapper.grundschulsprengelModel2Dto(featureCollectionModel);
        return ResponseEntity.ok(featureCollectionDto);
    }

    @PostMapping("mittelschulsprengel")
    @Operation(
            summary = "Holt die Mittelschulsprengel die sich mit dem Punkt (im Standard EPSG:4326 (WGS84)) überschneiden."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Mittelschulsprengel erfolgreich abgefragt."),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Bei der Erstellung oder Durchführung des Requests ist ein Fehler aufgetreten.",
                            content = @Content(schema = @Schema(implementation = InformationResponseDto.class))
                    ),
            }
    )
    public ResponseEntity<FeatureCollectionDto<FeatureDto<MittelschulsprengelDto>>> getMittelschulsprengel(
            @RequestBody @NotNull @Valid final PointGeometryDto point) throws FeatureRequestFailedException {
        final var pointModel = requestApiMapper.dto2Model(point);
        final var featureCollectionModel = pointFeatureService.getMittelschulsprengel(pointModel);
        final var featureCollectionDto = responseApiMapper.mittelschulsprengelModel2Dto(featureCollectionModel);
        return ResponseEntity.ok(featureCollectionDto);
    }

    @PostMapping("kitaplanungsbereiche")
    @Operation(
            summary = "Holt die Kitaplanungsbereiche die sich mit dem Punkt (im Standard EPSG:4326 (WGS84)) überschneiden."
    )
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
    public ResponseEntity<FeatureCollectionDto<FeatureDto<KitaplanungsbereichDto>>> getKitaplanungsbereiche(
            @RequestBody @NotNull @Valid final PointGeometryDto point) throws FeatureRequestFailedException {
        final var pointModel = requestApiMapper.dto2Model(point);
        final var featureCollectionModel = pointFeatureService.getKitaplanungsbereiche(pointModel);
        final var featureCollectionDto = responseApiMapper.kitaplanungsbereichModel2Dto(featureCollectionModel);
        return ResponseEntity.ok(featureCollectionDto);
    }

    @PostMapping("viertel")
    @Operation(summary = "Holt die Viertel die sich mit dem Punkt (im Standard EPSG:4326 (WGS84)) überschneiden.")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Viertel erfolgreich abgefragt."),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Bei der Erstellung oder Durchführung des Requests ist ein Fehler aufgetreten.",
                            content = @Content(schema = @Schema(implementation = InformationResponseDto.class))
                    ),
            }
    )
    public ResponseEntity<FeatureCollectionDto<FeatureDto<ViertelDto>>> getViertel(
            @RequestBody @NotNull @Valid final PointGeometryDto point) throws FeatureRequestFailedException {
        final var pointModel = requestApiMapper.dto2Model(point);
        final var featureCollectionModel = pointFeatureService.getViertel(pointModel);
        final var featureCollectionDto = responseApiMapper.viertelModel2Dto(featureCollectionModel);
        return ResponseEntity.ok(featureCollectionDto);
    }

    @PostMapping("baubloecke")
    @Operation(summary = "Holt die Baublöcke die sich mit dem Punkt (im Standard EPSG:4326 (WGS84)) überschneiden.")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Baublöcke erfolgreich abgefragt."),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Bei der Erstellung oder Durchführung des Requests ist ein Fehler aufgetreten.",
                            content = @Content(schema = @Schema(implementation = InformationResponseDto.class))
                    ),
            }
    )
    public ResponseEntity<FeatureCollectionDto<FeatureDto<BaublockDto>>> getBaubloecke(
            @RequestBody @NotNull @Valid final PointGeometryDto point) throws FeatureRequestFailedException {
        final var pointModel = requestApiMapper.dto2Model(point);
        final var featureCollectionModel = pointFeatureService.getBaubloecke(pointModel);
        final var featureCollectionDto = responseApiMapper.baubloeckeModel2Dto(featureCollectionModel);
        return ResponseEntity.ok(featureCollectionDto);
    }

    @PostMapping("bebauungsplaene")
    @Operation(
            summary = "Holt die Bebauungsplan-Umgriffe die sich mit dem Punkt (im Standard EPSG:4326 (WGS84)) überschneiden."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Bebauungsplan-Umgriffe erfolgreich abgefragt."),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Bei der Erstellung oder Durchführung des Requests ist ein Fehler aufgetreten.",
                            content = @Content(schema = @Schema(implementation = InformationResponseDto.class))
                    ),
            }
    )
    public ResponseEntity<FeatureCollectionDto<FeatureDto<BebauungsplanUmgriffDto>>> getBebauungsplaene(
            @RequestBody @NotNull @Valid final PointGeometryDto point) throws FeatureRequestFailedException {
        final var pointModel = requestApiMapper.dto2Model(point);
        final var featureCollectionModel = pointFeatureService.getBebauungsplaene(pointModel);
        final var featureCollectionDto = responseApiMapper.bebauungsplaeneModel2Dto(featureCollectionModel);
        return ResponseEntity.ok(featureCollectionDto);
    }
}
