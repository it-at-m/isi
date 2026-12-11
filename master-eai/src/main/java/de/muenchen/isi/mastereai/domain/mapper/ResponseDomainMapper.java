/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2022
 */
package de.muenchen.isi.mastereai.domain.mapper;

import de.muenchen.isi.mastereai.configuration.MapstructConfiguration;
import de.muenchen.isi.mastereai.domain.model.response.MuenchenAdresseModel;
import de.muenchen.isi.mastereai.gen.master.model.MuenchenAdresse;
import org.mapstruct.Mapper;

@Mapper(config = MapstructConfiguration.class)
public interface ResponseDomainMapper {
    MuenchenAdresseModel master2Model(final MuenchenAdresse muenchenAdresse);
}
