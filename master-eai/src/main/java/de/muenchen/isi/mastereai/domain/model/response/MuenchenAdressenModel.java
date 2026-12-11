package de.muenchen.isi.mastereai.domain.model.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MuenchenAdressenModel {

    private List<MuenchenAdresseModel> adressen;
}
