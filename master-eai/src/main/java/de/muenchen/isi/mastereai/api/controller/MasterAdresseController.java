package de.muenchen.isi.mastereai.api.controller;

import de.muenchen.isi.mastereai.api.dto.error.InformationResponseDto;
import de.muenchen.isi.mastereai.api.dto.request.AdressSucheDto;
import de.muenchen.isi.mastereai.api.dto.response.MuenchenAdressenDto;
import de.muenchen.isi.mastereai.api.mapper.RequestApiMapper;
import de.muenchen.isi.mastereai.api.mapper.ResponseApiMapper;
import de.muenchen.isi.mastereai.domain.exception.MasterClientRequestException;
import de.muenchen.isi.mastereai.domain.service.MasterAdresseService;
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
@RequestMapping("/adresse")
@Tag(name = "MasterEai", description = "API zum Abfragen des MAstER-Servers von Adressen.")
@Validated
public class MasterAdresseController {

    private final MasterAdresseService masterAdresseService;

    private final RequestApiMapper requestApiMapper;

    private final ResponseApiMapper responseApiMapper;

    @PostMapping("search")
    @Operation(summary = "Holt die Adressen bei denen die Suchkriterien übereinstimmen.")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Adressen erfolgreich abgefragt."),
                    @ApiResponse(
                            responseCode = "555",
                            description = "CUSTOM INTERNAL SERVER ERROR -> Bei der Ausführung des MAstER-Requests ist ein serverseitiger Fehler aufgetreten.",
                            content = @Content(schema = @Schema(implementation = InformationResponseDto.class))
                    ),
            }
    )
    public ResponseEntity<MuenchenAdressenDto> getAdressen(@RequestBody @NotNull @Valid final AdressSucheDto adresse)
            throws MasterClientRequestException {
        final var adresseModel = this.requestApiMapper.dto2Model(adresse);
        final var model = this.masterAdresseService.getAdressen(adresseModel);
        final var dto = this.responseApiMapper.model2Dto(model);
        return ResponseEntity.ok(dto);
    }
}
