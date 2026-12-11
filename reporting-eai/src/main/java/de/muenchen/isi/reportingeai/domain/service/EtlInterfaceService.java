package de.muenchen.isi.reportingeai.domain.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import de.muenchen.isi.reportingeai.domain.exception.EtlInterfaceResponseException;
import de.muenchen.isi.reportingeai.domain.model.EtlInterface.EtlInterfaceResponseModel;
import de.muenchen.isi.reportingeai.domain.model.EtlInterface.EtlTriggerJobModel;
import de.muenchen.isi.reportingeai.etlinterface.PentahoApi;
import de.muenchen.isi.reportingeai.infrastructure.exception.ClientNonRequestException;
import de.muenchen.isi.reportingeai.infrastructure.exception.ClientRequestException;
import java.util.Arrays;
import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class EtlInterfaceService {

    private static final XmlMapper XML_MAPPER = new XmlMapper();

    private final PentahoApi pentahoApi;

    @Value("${isi.pentaho.job.home:/home/default/pentaho/dev/data/jobs}")
    private String jobsHome;

    /**
     * Ruft einen Befehl des ETL-Tools zur Ausführung eines Jobs auf
     *
     * @param jobInfo {@link EtlTriggerJobModel} mit den relevanten Job-Informationen.
     * @throws ClientRequestException Es ist ein Fehler beim Aufruf der ETL-API-Schnittstelle
     *             aufgetreten
     * @throws ClientNonRequestException Es ist ein Fehler beim Aufruf der ETL-API-Schnittstelle
     *             aufgetreten
     * @throws EtlInterfaceResponseException Der Response des ETL-API-Aufrufs ist fehlerhaft
     */
    public void triggerJob(final EtlTriggerJobModel jobInfo)
            throws ClientRequestException, ClientNonRequestException, EtlInterfaceResponseException {
        final String TRIGGER_JOB = "kettle/executeJob/";
        final var apiClient = this.pentahoApi.getApiClient();

        MultiValueMap<String, String> queryParameters = this.prepareQueryParameters(jobsHome, jobInfo);
        try {
            final var response = this.executeTrigger(TRIGGER_JOB, queryParameters);
            final var checkResponse = this.checkResponse(response);
            log.info(
                    String.format(
                            "Job '%s' started with result: %s, id: %s, message: %s",
                            jobInfo.getJobname(),
                            checkResponse.getResult(),
                            checkResponse.getId(),
                            checkResponse.getMessage()));
        } catch (final Exception exception) {
            throw exception;
        }
    }

    protected MultiValueMap<String, String> prepareQueryParameters(String path, EtlTriggerJobModel jobInfo) {
        MultiValueMap<String, String> queryParameters = new LinkedMultiValueMap<>();
        queryParameters.put("job", Arrays.asList(String.format("%s/%s", path, jobInfo.getJobname())));
        if (jobInfo.getParameters() != null) {
            jobInfo.getParameters().forEach(queryParameter -> {
                queryParameters.put(queryParameter.getKey(), Arrays.asList(queryParameter.getValue()));
            });
        }
        return queryParameters;
    }

    protected EtlInterfaceResponseModel checkResponse(String response) throws EtlInterfaceResponseException {
        try {
            return XML_MAPPER.readValue(response, EtlInterfaceResponseModel.class);
        } catch (IllegalArgumentException | JsonProcessingException exception) {
            throw new EtlInterfaceResponseException(
                    String.format("Es ist ein Fehler beim ETL-Interface Aufruf aufgetreten: %s", exception.getCause()),
                    exception);
        }
    }

    protected String executeTrigger(final String trigger, final MultiValueMap<String, String> queryParameters)
            throws ClientRequestException, ClientNonRequestException {
        final var apiClient = this.pentahoApi.getApiClient();
        try {
            return apiClient
                    .get()
                    .uri(uriBuilder -> uriBuilder.path(trigger).queryParams(queryParameters).build())
                    .retrieve()
                    .onStatus(
                            httpStatusCode -> httpStatusCode.is4xxClientError() || httpStatusCode.is5xxServerError(),
                            clientResponse -> {
                                final var message = String.format(
                                        "Der Pentaho Aufruf hat mit Fehlerstatus %s geantwortet.",
                                        clientResponse.statusCode());
                                log.error(message);
                                return clientResponse.createException().flatMap(webClientResponseException -> {
                                    log.error(webClientResponseException.getMessage());
                                    return Mono.error(new ClientRequestException(message, webClientResponseException));
                                });
                            })
                    .bodyToMono(String.class)
                    .onErrorMap(Predicate.not(ClientRequestException.class::isInstance), throwable -> {
                        final var message = "Es ist ein Fehler bei der Durchführung des Requests aufgetreten.";
                        log.error(message);
                        log.error(throwable.getMessage());
                        return new ClientNonRequestException(message, throwable);
                    })
                    .block();
        } catch (final Exception exception) {
            final var cause = exception.getCause();
            if (cause.getClass().equals(ClientRequestException.class)) {
                throw (ClientRequestException) cause;
            } else if (cause.getClass().equals(ClientNonRequestException.class)) {
                throw (ClientNonRequestException) cause;
            } else {
                final var message = "Im Pentaho Aufruf ist ein allgemeiner Fehler aufgetreten.";
                log.error(message);
                throw new ClientNonRequestException(message, cause);
            }
        }
    }
}
