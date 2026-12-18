package de.muenchen.isi.geodataeai.domain.mapper;

import de.muenchen.isi.geodataeai.configuration.MapstructConfiguration;
import de.muenchen.isi.geodataeai.domain.model.FeatureModel;
import de.muenchen.isi.geodataeai.domain.model.geometry.GeometryModel;
import de.muenchen.isi.geodataeai.domain.model.type.BaublockModel;
import de.muenchen.isi.geodataeai.domain.model.type.BebauungsplanUmgriffModel;
import de.muenchen.isi.geodataeai.domain.model.type.BezirksteilModel;
import de.muenchen.isi.geodataeai.domain.model.type.FlurstueckModel;
import de.muenchen.isi.geodataeai.domain.model.type.GemarkungModel;
import de.muenchen.isi.geodataeai.domain.model.type.GrundschulsprengelModel;
import de.muenchen.isi.geodataeai.domain.model.type.KitaplanungsbereichModel;
import de.muenchen.isi.geodataeai.domain.model.type.MittelschulsprengelModel;
import de.muenchen.isi.geodataeai.domain.model.type.SchulstandortModel;
import de.muenchen.isi.geodataeai.domain.model.type.StadtbezirkModel;
import de.muenchen.isi.geodataeai.domain.model.type.ViertelModel;
import de.muenchen.isi.geodataeai.domain.service.GeometryOperationService;
import de.muenchen.isi.geodataeai.infrastructure.entity.Feature;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Baublock;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.BebauungsplanUmgriff;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Bezirksteil;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Flurstueck;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Gemarkung;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Grundschulsprengel;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Kitaplanungsbereich;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Mittelschulsprengel;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Schulstandort;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Stadtbezirk;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Viertel;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@Mapper(config = MapstructConfiguration.class)
public abstract class ResponseDomainMapper {

    @Autowired
    private GeometryOperationService geometryOperationService;

    @Mapping(target = "geometry", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(source = "attributes", target = "properties")
    public abstract FeatureModel<StadtbezirkModel> stadtbezirkEntity2Model(final Feature<Stadtbezirk> entity);

    @Mapping(target = "geometry", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(source = "attributes", target = "properties")
    public abstract FeatureModel<GemarkungModel> gemarkungEntity2Model(final Feature<Gemarkung> entity);

    @Mapping(target = "geometry", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(source = "attributes", target = "properties")
    public abstract FeatureModel<FlurstueckModel> flurstueckEntity2Model(final Feature<Flurstueck> entity);

    @Mapping(target = "geometry", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(source = "attributes", target = "properties")
    public abstract FeatureModel<SchulstandortModel> schulstandortEntity2Model(final Feature<Schulstandort> entity);

    @Mapping(target = "geometry", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(source = "attributes", target = "properties")
    public abstract FeatureModel<BezirksteilModel> bezirksteilEntity2Model(final Feature<Bezirksteil> entity);

    @Mapping(target = "geometry", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(source = "attributes", target = "properties")
    public abstract FeatureModel<GrundschulsprengelModel> grundschulsprengelEntity2Model(
            final Feature<Grundschulsprengel> entity);

    @Mapping(target = "geometry", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(source = "attributes", target = "properties")
    public abstract FeatureModel<MittelschulsprengelModel> mittelschulsprengelEntity2Model(
            final Feature<Mittelschulsprengel> entity);

    @Mapping(target = "geometry", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(source = "attributes", target = "properties")
    public abstract FeatureModel<KitaplanungsbereichModel> kitaplanungsbereichEntity2Model(
            final Feature<Kitaplanungsbereich> entity);

    public abstract KitaplanungsbereichModel kitaplanungsbereichAttributes2Model(final Kitaplanungsbereich entity);

    public abstract GrundschulsprengelModel grundschulsprengelAttributes2Model(final Grundschulsprengel entity);

    @Mapping(target = "geometry", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(source = "attributes", target = "properties")
    public abstract FeatureModel<ViertelModel> viertelEntity2Model(final Feature<Viertel> entity);

    @Mapping(target = "geometry", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(source = "attributes", target = "properties")
    public abstract FeatureModel<BaublockModel> baublockEntity2Model(final Feature<Baublock> entity);

    @Mapping(target = "geometry", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(source = "attributes", target = "properties")
    public abstract FeatureModel<BebauungsplanUmgriffModel> bebauungsplanUmgriffEntity2Model(
            final Feature<BebauungsplanUmgriff> entity);

    @SneakyThrows
    @AfterMapping
    public void mapGeometry(final Feature<?> entity, @MappingTarget final FeatureModel<?> model) {
        final var geometry = entity.getGeometry();
        final GeometryModel geometryModel = geometryOperationService.createGeometryModel(geometry);
        model.setGeometry(geometryModel);
    }
}
