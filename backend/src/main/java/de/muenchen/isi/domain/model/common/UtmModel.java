package de.muenchen.isi.domain.model.common;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UtmModel {

    private String zone;

    private Double east;

    private Double north;
}
