package de.muenchen.isi.reportingeai.infrastructure.entity.common;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
public class BearbeitendePerson {

    private String name;

    private String email;

    private String organisationseinheit;
}
