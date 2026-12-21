package de.muenchen.isi.reportingeai.api.controller;

import de.muenchen.isi.reportingeai.api.dto.AbfrageDto;
import de.muenchen.isi.reportingeai.api.mapper.ReportingApiMapper;
import de.muenchen.isi.reportingeai.domain.service.AbfrageReportingService;
import de.muenchen.isi.reportingeai.infrastructure.entity.enums.ArtAbfrage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/abfrage")
@Tag(
        name = "AbfrageReportingEai",
        description = "API zum Speichern von Abfragen mit reportingrelevanten Informationen."
)
@Validated
public class AbfrageReportingController {

    private final AbfrageReportingService abfrageReportingService;

    private final ReportingApiMapper reportingApiMapper;

    @PostMapping
    @Operation(summary = "Speichert Abfragen mit reportingrelevanten Informationen.")
    @ApiResponses(value = { @ApiResponse(responseCode = "200", description = "OK -> Abfrage gespeichert.") })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(schema = @Schema(implementation = AbfrageDto.class))
    )
    @Transactional
    public ResponseEntity<Void> save(@RequestBody @NotNull @Valid final AbfrageDto abfrage) {
        final var calculationsModel = this.reportingApiMapper.dto2Model(abfrage);
        this.abfrageReportingService.save(calculationsModel);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Löscht eine Abfrage mitsamt aller reportingrelevanten Informationen.")
    @ApiResponses(value = { @ApiResponse(responseCode = "204", description = "NO CONTENT") })
    @Transactional
    public ResponseEntity<Void> delete(
            @PathVariable(value = "id") @NotNull final UUID id,
            @RequestParam(name = "art-abfrage") @NotNull final ArtAbfrage artAbfrage) {
        this.abfrageReportingService.deleteById(id, artAbfrage);
        return ResponseEntity.noContent().build();
    }
}
