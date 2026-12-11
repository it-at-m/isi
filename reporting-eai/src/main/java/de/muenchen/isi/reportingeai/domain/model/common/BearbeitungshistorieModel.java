package de.muenchen.isi.reportingeai.domain.model.common;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class BearbeitungshistorieModel {

    private String zielStatus;

    private LocalDateTime zeitpunkt;

    private BearbeitendePersonModel bearbeitendePerson;
}
