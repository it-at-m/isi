/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2022
 */
package de.muenchen.isi.reportingeai.api.mapper;

import de.muenchen.isi.reportingeai.api.dto.AbfrageDto;
import de.muenchen.isi.reportingeai.api.dto.BaugenehmigungsverfahrenDto;
import de.muenchen.isi.reportingeai.api.dto.BauleitplanverfahrenDto;
import de.muenchen.isi.reportingeai.api.dto.WeiteresVerfahrenDto;
import de.muenchen.isi.reportingeai.configuration.MapstructConfiguration;
import de.muenchen.isi.reportingeai.domain.model.AbfrageModel;
import de.muenchen.isi.reportingeai.domain.model.BaugenehmigungsverfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.BauleitplanverfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.WeiteresVerfahrenModel;
import org.mapstruct.Mapper;
import org.mapstruct.SubclassMapping;

@Mapper(config = MapstructConfiguration.class)
public interface ReportingApiMapper {
    @SubclassMapping(source = BauleitplanverfahrenDto.class, target = BauleitplanverfahrenModel.class)
    @SubclassMapping(source = BaugenehmigungsverfahrenDto.class, target = BaugenehmigungsverfahrenModel.class)
    @SubclassMapping(source = WeiteresVerfahrenDto.class, target = WeiteresVerfahrenModel.class)
    AbfrageModel dto2Model(final AbfrageDto dto);
}
