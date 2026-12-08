package de.muenchen.isi.mastereai.api.dto.response;

import lombok.Data;

@Data
public class PositionDto {

    private UtmDto utm;

    private WgsDto wgs;
}
