package de.muenchen.isi.mastereai.domain.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PositionModel {

    private UtmModel utm;

    private WgsModel wgs;
}
