package de.muenchen.isi.reportingeai.api.dto.common;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class VerortungPointDto extends VerortungDto {

    private PointGeometryDto point;

    private UtmDto pointUtm;
}
