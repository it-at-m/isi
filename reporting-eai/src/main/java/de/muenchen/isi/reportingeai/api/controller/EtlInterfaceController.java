package de.muenchen.isi.reportingeai.api.controller;

import de.muenchen.isi.reportingeai.api.dto.EtlTriggerJobDto;
import de.muenchen.isi.reportingeai.api.dto.error.InformationResponseDto;
import de.muenchen.isi.reportingeai.api.mapper.EtlInterfaceApiMapper;
import de.muenchen.isi.reportingeai.domain.exception.EtlInterfaceResponseException;
import de.muenchen.isi.reportingeai.domain.service.EtlInterfaceService;
import de.muenchen.isi.reportingeai.infrastructure.exception.ClientNonRequestException;
import de.muenchen.isi.reportingeai.infrastructure.exception.ClientRequestException;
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
@RequestMapping("/etl")
@Tag(name = "EtlInterfaceEai", description = "API zum Aufruf von ETL-Kommandos.")
@Validated
public class EtlInterfaceController {

    private final EtlInterfaceService etlInterfaceService;

    private final EtlInterfaceApiMapper etlInterfaceApiMapper;

    @PostMapping
    @Operation(summary = "Triggert einen ETL-Job der ausgeführt werden soll")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "ETL-Interface Aufruf erfolgreich"),
                    @ApiResponse(
                            responseCode = "555",
                            description = "CUSTOM INTERNAL SERVER ERROR -> Bei der Ausführung des ETL-Interface-Requests ist ein serverseitiger Fehler aufgetreten.",
                            content = @Content(schema = @Schema(implementation = InformationResponseDto.class))
                    ),
            }
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(schema = @Schema(implementation = EtlTriggerJobDto.class))
    )
    public ResponseEntity<Void> triggerJob(@RequestBody @NotNull @Valid final EtlTriggerJobDto jobInfo)
            throws ClientRequestException, ClientNonRequestException, EtlInterfaceResponseException {
        final var triggerJobModel = this.etlInterfaceApiMapper.dto2Model(jobInfo);
        this.etlInterfaceService.triggerJob(triggerJobModel);
        return ResponseEntity.ok().build();
    }
}
