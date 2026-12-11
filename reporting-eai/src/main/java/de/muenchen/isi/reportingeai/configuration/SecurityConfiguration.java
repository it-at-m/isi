/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2022
 */
package de.muenchen.isi.reportingeai.configuration;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * The central class for configuration of all security aspects.
 */
@Configuration
@Profile("!no-security")
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true)
@RequiredArgsConstructor
public class SecurityConfiguration {

    /**
     * Absichern der Rest-Endpunkte mit Definition der Ausnahmen.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(final HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(request -> request
                        .requestMatchers(
                                // allow access to /v3/api-docs
                                "/v3/api-docs",
                                // allow access to /swagger-resources
                                "/swagger-resources",
                                // allow access to /swagger-ui
                                "/swagger-ui",
                                // allow access to /swagger-ui.html
                                "/swagger-ui.html",
                                // allow access to /actuator/info
                                "/actuator/info",
                                // allow access to /actuator/health for OpenShift Health Check
                                "/actuator/health",
                                // allow access to /actuator/health/liveness for OpenShift Liveness Check
                                "/actuator/health/liveness",
                                // allow access to /actuator/health/readiness for OpenShift Readiness Check
                                "/actuator/health/readiness",
                                // allow access to /actuator/sbom (software bill of materials, as in refarch-templates)
                                "/actuator/sbom",
                                "/actuator/sbom/application",
                                // allow access to /actuator/metrics for Prometheus monitoring in OpenShift
                                "/actuator/metrics")
                        .permitAll()
                        .anyRequest()
                        .authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .build();
    }
}
