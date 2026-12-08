/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2022
 */
package de.muenchen.isi.geodataeai.api.mapper;

import de.muenchen.isi.geodataeai.api.dto.geometry.MultiPolygonGeometryDto;
import de.muenchen.isi.geodataeai.api.dto.geometry.PointGeometryDto;
import de.muenchen.isi.geodataeai.configuration.MapstructConfiguration;
import de.muenchen.isi.geodataeai.domain.model.geometry.MultiPolygonGeometryModel;
import de.muenchen.isi.geodataeai.domain.model.geometry.PointGeometryModel;
import org.mapstruct.Mapper;

@Mapper(config = MapstructConfiguration.class)
public interface RequestApiMapper {
    MultiPolygonGeometryModel dto2Model(final MultiPolygonGeometryDto dto);

    PointGeometryModel dto2Model(final PointGeometryDto dto);
}
