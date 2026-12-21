package de.muenchen.isi.geodataeai.api.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FeatureCollectionDto<FEATURE extends FeatureDto> {

    private String type;

    private List<FEATURE> features;
}
