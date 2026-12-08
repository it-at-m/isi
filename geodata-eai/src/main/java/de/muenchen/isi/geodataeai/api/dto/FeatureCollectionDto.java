package de.muenchen.isi.geodataeai.api.dto;

import de.muenchen.isi.geodataeai.api.dto.type.FeaturePropertiesDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FeatureCollectionDto<FEATURE extends FeatureDto> {

    private String type;

    private List<FEATURE> features;
}
