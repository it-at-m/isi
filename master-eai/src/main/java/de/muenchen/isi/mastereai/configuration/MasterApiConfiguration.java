package de.muenchen.isi.mastereai.configuration;

import de.muenchen.isi.mastereai.gen.master.ApiClient;
import de.muenchen.isi.mastereai.gen.master.api.AdressenMnchenApi;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@RequiredArgsConstructor
public class MasterApiConfiguration {

    /**
     * Erstellt ein {@link AdressenMnchenApi} Bean für Requests an das MAstER-Anwendungssystem
     *
     * @param isiMaster URL für den Service-Aufruf von MAstER.
     */
    @Bean
    public AdressenMnchenApi muenchenAdressenApi(@Value("${isi.master.url:}") final String isiMaster) {
        return new AdressenMnchenApi(this.masterApiClient(isiMaster));
    }

    private ApiClient masterApiClient(final String isiMaster) {
        final var webClient = WebClient.builder().build();
        final var apiClient = new ApiClient(webClient);
        apiClient.setBasePath(isiMaster);
        return apiClient;
    }
}
