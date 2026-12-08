package de.muenchen.isi.geodataeai.api.dto.type;

import lombok.Data;

@Data
public class KitaplanungsbereichDto implements FeaturePropertiesDto {

    private Long objectId;

    private Long kitaPlb;

    private String kitaPlbT;
}
