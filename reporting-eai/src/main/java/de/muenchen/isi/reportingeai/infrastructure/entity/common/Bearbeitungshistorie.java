package de.muenchen.isi.reportingeai.infrastructure.entity.common;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Bearbeitungshistorie {

    private String zielStatus;

    private LocalDateTime zeitpunkt;

    private BearbeitendePerson bearbeitendePerson;
}
