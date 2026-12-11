/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2022
 */
package de.muenchen.isi.reportingeai.api.mapper;

import de.muenchen.isi.reportingeai.api.dto.EtlTriggerJobDto;
import de.muenchen.isi.reportingeai.configuration.MapstructConfiguration;
import de.muenchen.isi.reportingeai.domain.model.EtlInterface.EtlTriggerJobModel;
import org.mapstruct.Mapper;

@Mapper(config = MapstructConfiguration.class)
public interface EtlInterfaceApiMapper {
    EtlTriggerJobModel dto2Model(final EtlTriggerJobDto dto);
}
