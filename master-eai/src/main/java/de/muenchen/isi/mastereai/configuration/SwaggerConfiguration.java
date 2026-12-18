package de.muenchen.isi.mastereai.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfiguration {

    @Bean
    public OpenAPI openAPI(@Value("${info.application.version}") final String buildVersion) {
        return new OpenAPI().info(
                new Info()
                        .title("ISI MAstER EAI")
                        .version(buildVersion)
                        .description("ISI MAstER EAI - Service zum Abfragen von Adressen von MAstER")
                        .contact(new Contact().name("ISI Management").email("unbekannt@muenchen.de")));
    }
}
