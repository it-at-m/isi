/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2022
 */
package de.muenchen.isi.geodataeai.configuration;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * The central class for configuration of all security aspects.
 */
@Configuration
@Profile("!no-security")
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true)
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
                                AntPathRequestMatcher.antMatcher("/v3/api-docs"),
                                // allow access to /swagger-resources
                                AntPathRequestMatcher.antMatcher("/swagger-resources"),
                                // allow access to /swagger-ui
                                AntPathRequestMatcher.antMatcher("/swagger-ui"),
                                // allow access to /swagger-ui.html
                                AntPathRequestMatcher.antMatcher("/swagger-ui.html"),
                                // allow access to /actuator/info
                                AntPathRequestMatcher.antMatcher("/actuator/info"),
                                // allow access to /actuator/health for OpenShift Health Check
                                AntPathRequestMatcher.antMatcher("/actuator/health"),
                                // allow access to /actuator/health/liveness for OpenShift Liveness Check
                                AntPathRequestMatcher.antMatcher("/actuator/health/liveness"),
                                // allow access to /actuator/health/readiness for OpenShift Readiness Check
                                AntPathRequestMatcher.antMatcher("/actuator/health/readiness"),
                                // allow access to /actuator/sbom (software bill of materials, as in refarch-templates)
                                AntPathRequestMatcher.antMatcher("/actuator/sbom"),
                                AntPathRequestMatcher.antMatcher("/actuator/sbom/application"),
                                // allow access to /actuator/metrics for Prometheus monitoring in OpenShift
                                AntPathRequestMatcher.antMatcher("/actuator/metrics"))
                        .permitAll()
                        .requestMatchers(AntPathRequestMatcher.antMatcher("/**"))
                        .authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .build();
    }
}
