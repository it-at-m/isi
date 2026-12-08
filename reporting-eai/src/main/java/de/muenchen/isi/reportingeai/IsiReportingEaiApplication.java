package de.muenchen.isi.reportingeai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = { "org.springframework.data.jpa.convert.threeten", "de.muenchen.isi" })
@EntityScan(basePackages = { "org.springframework.data.jpa.convert.threeten", "de.muenchen.isi" })
@EnableJpaRepositories(basePackages = { "de.muenchen.isi" })
public class IsiReportingEaiApplication {

    public static void main(final String[] args) {
        SpringApplication.run(IsiReportingEaiApplication.class, args);
    }
}
