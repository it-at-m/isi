package de.muenchen.isi.geodataeai.domain.model.type;

import lombok.Data;

@Data
public class KitaplanungsbereichModel implements FeaturePropertiesModel {

    private Long objectId;

    private Long kitaPlb;

    private String kitaPlbT;
}
