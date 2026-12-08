package de.muenchen.isi.reportingeai.api.advice;

import de.muenchen.isi.reportingeai.api.dto.enums.InformationResponseType;
import de.muenchen.isi.reportingeai.api.dto.error.InformationResponseDto;
import de.muenchen.isi.reportingeai.domain.exception.EtlInterfaceResponseException;
import de.muenchen.isi.reportingeai.infrastructure.exception.ClientNonRequestException;
import de.muenchen.isi.reportingeai.infrastructure.exception.ClientRequestException;
import io.micrometer.tracing.Tracer;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Zur Behandlung der in den Controller geworfenen Exceptions.
 * Erforderlich um ein einheitliches {@link InformationResponseDto} an das Frontend zurückzugeben.
 */

@RestControllerAdvice
@RequiredArgsConstructor
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

    private static final int CUSTOM_INTERNAL_SERVER_ERROR = 555;

    private final Tracer tracer;

    @ExceptionHandler(ClientRequestException.class)
    public ResponseEntity<Object> handleClientRequestException(final ClientRequestException ex) {
        final var httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        final var errorResponseDto =
            this.createInformationResponseDtoWithTraceInformationAndTimestampAndOriginalExceptionName(
                ex,
                httpStatus.value(),
                List.of(ex.getMessage())
            );
        return ResponseEntity.status(httpStatus).body(errorResponseDto);
    }

    @ExceptionHandler(ClientNonRequestException.class)
    public ResponseEntity<Object> handleClientNonRequestException(final ClientNonRequestException ex) {
        final var httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        final var errorResponseDto =
            this.createInformationResponseDtoWithTraceInformationAndTimestampAndOriginalExceptionName(
                ex,
                httpStatus.value(),
                List.of(ex.getMessage())
            );
        return ResponseEntity.status(httpStatus).body(errorResponseDto);
    }

    @ExceptionHandler(EtlInterfaceResponseException.class)
    public ResponseEntity<Object> handleEtlInterfaceResponseException(final EtlInterfaceResponseException ex) {
        final var httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        final var errorResponseDto =
            this.createInformationResponseDtoWithTraceInformationAndTimestampAndOriginalExceptionName(
                ex,
                httpStatus.value(),
                List.of(ex.getMessage())
            );
        return ResponseEntity.status(httpStatus).body(errorResponseDto);
    }

    protected InformationResponseDto createInformationResponseDtoWithTraceInformationAndTimestampAndOriginalExceptionName(
        final Exception ex,
        final int httpStatus,
        final List<String> messages
    ) {
        final var errorResponseDto =
            this.createInformationResponseDtoWithTraceInformationAndTimestampAndOriginalExceptionName(ex);
        errorResponseDto.setHttpStatus(
            httpStatus == HttpStatus.INTERNAL_SERVER_ERROR.value() ? CUSTOM_INTERNAL_SERVER_ERROR : httpStatus
        );
        errorResponseDto.setMessages(messages);
        return errorResponseDto;
    }

    protected InformationResponseDto createInformationResponseDtoWithTraceInformationAndTimestampAndOriginalExceptionName(
        final Exception ex
    ) {
        final var span = this.tracer.currentSpan();
        final var errorResponseDto = new InformationResponseDto();
        errorResponseDto.setType(InformationResponseType.ERROR);
        errorResponseDto.setTimestamp(LocalDateTime.now());
        errorResponseDto.setOriginalException(ex.getClass().getSimpleName());
        if (ObjectUtils.isNotEmpty(span)) {
            errorResponseDto.setTraceId(span.context().traceId());
            errorResponseDto.setSpanId(span.context().spanId());
        }
        return errorResponseDto;
    }
}
