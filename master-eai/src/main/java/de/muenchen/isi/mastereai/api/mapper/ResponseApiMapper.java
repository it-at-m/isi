/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2022
 */
package de.muenchen.isi.mastereai.api.mapper;

import de.muenchen.isi.mastereai.api.dto.response.MuenchenAdresseDto;
import de.muenchen.isi.mastereai.api.dto.response.MuenchenAdressenDto;
import de.muenchen.isi.mastereai.configuration.MapstructConfiguration;
import de.muenchen.isi.mastereai.domain.model.response.MuenchenAdresseModel;
import de.muenchen.isi.mastereai.domain.model.response.MuenchenAdressenModel;
import org.mapstruct.Mapper;

@Mapper(config = MapstructConfiguration.class)
public interface ResponseApiMapper {
    MuenchenAdresseDto model2Dto(final MuenchenAdresseModel model);

    MuenchenAdressenDto model2Dto(final MuenchenAdressenModel model);
}
