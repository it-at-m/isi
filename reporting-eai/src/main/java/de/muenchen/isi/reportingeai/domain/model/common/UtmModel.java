package de.muenchen.isi.reportingeai.domain.model.common;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UtmModel {

    private String zone;

    private Double north;

    private Double east;
}
