package de.muenchen.isi.mastereai.api.advice;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import de.muenchen.isi.mastereai.api.dto.error.InformationResponseDto;
import de.muenchen.isi.mastereai.domain.exception.MasterClientRequestException;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MasterClientRequestExceptionHandlerTest {

    @Mock
    private Tracer tracer;

    @Mock
    private Span span;

    @Mock
    private TraceContext traceContext;

    @Mock
    private BindingResult bindingResult;

    private RestExceptionHandler restExceptionHandler;

    @BeforeEach
    public void beforeEach() {
        this.restExceptionHandler = new RestExceptionHandler(this.tracer);
        Mockito.reset(this.tracer, this.span, this.traceContext, this.bindingResult);
        Mockito.when(this.tracer.currentSpan()).thenReturn(this.span);
        Mockito.when(this.span.context()).thenReturn(this.traceContext);
        Mockito.when(this.traceContext.spanId()).thenReturn("ffffffffffffffff");
        Mockito.when(this.traceContext.traceId()).thenReturn("1111111111111111");
    }

    @Test
    void handleMasterClientRequestException() {
        final MasterClientRequestException masterClientRequestException = new MasterClientRequestException("test");

        final ResponseEntity<Object> response = this.restExceptionHandler.handleMasterClientRequestException(
            masterClientRequestException
        );

        assertThat(response.getStatusCode(), is(HttpStatus.INTERNAL_SERVER_ERROR));

        final InformationResponseDto responseDto = (InformationResponseDto) response.getBody();

        assertThat(responseDto.getTraceId(), is("1111111111111111"));
        assertThat(responseDto.getSpanId(), is("ffffffffffffffff"));
        assertThat(responseDto.getMessages(), is(List.of("test")));
        assertThat(responseDto.getOriginalException(), is("MasterClientRequestException"));
    }
}
