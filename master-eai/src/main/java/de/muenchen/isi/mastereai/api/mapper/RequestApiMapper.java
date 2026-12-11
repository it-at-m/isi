/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2022
 */
package de.muenchen.isi.mastereai.api.mapper;

import de.muenchen.isi.mastereai.api.dto.request.AdressSucheDto;
import de.muenchen.isi.mastereai.configuration.MapstructConfiguration;
import de.muenchen.isi.mastereai.domain.model.request.AdressSucheModel;
import org.mapstruct.Mapper;

@Mapper(config = MapstructConfiguration.class)
public interface RequestApiMapper {
    AdressSucheModel dto2Model(final AdressSucheDto dto);
}
