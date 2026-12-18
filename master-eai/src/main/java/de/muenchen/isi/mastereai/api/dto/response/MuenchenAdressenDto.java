package de.muenchen.isi.mastereai.api.dto.response;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class MuenchenAdressenDto {

    private List<MuenchenAdresseDto> adressen = new ArrayList<>();
}
