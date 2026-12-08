package de.muenchen.isi.geodataeai.infrastructure.entity;

import java.util.List;
import lombok.Data;

@Data
public class Layer<FEATURE extends Feature> {

    private Integer id;

    private List<FEATURE> features;
}
