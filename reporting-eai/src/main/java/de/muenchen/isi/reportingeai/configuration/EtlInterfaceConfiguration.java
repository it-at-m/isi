package de.muenchen.isi.reportingeai.configuration;

import de.muenchen.isi.reportingeai.etlinterface.PentahoApi;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ExchangeFilterFunctions;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@RequiredArgsConstructor
public class EtlInterfaceConfiguration {

    /**
     * Erstellt ein {@link PentahoApi} Bean für Requests an das ETL-Anwendungssystem
     *
     * @param url URL für das ETL-Anwendungssystem
     */
    @Bean
    public PentahoApi pentahoApi(
            @Value("${isi.pentaho.url:http://localhost:8087}") final String url,
            @Value("${isi.pentaho.user:cluster}") final String user,
            @Value("${isi.pentaho.password:cluster}") final String password) {
        final var api = new PentahoApi();
        api.setApiClient(this.pentahoApiClient(url, user, password));
        return api;
    }

    private WebClient pentahoApiClient(final String url, final String user, final String password) {
        final var webClientBuilder = WebClient.builder();
        webClientBuilder.baseUrl(url);
        webClientBuilder
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .filter(ExchangeFilterFunctions.basicAuthentication(user, password));
        final var apiClient = new PentahoApi();
        apiClient.setApiClient(webClientBuilder.build());
        return apiClient.getApiClient();
    }
}
