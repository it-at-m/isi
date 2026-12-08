package de.muenchen.isi.mastereai.domain.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AdressSucheModel {

    private String query;

    private Integer page;

    private Integer pagesize;
}
