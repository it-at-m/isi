package de.muenchen.isi.geodataeai.api.mapper;

import de.muenchen.isi.geodataeai.api.dto.FeatureCollectionDto;
import de.muenchen.isi.geodataeai.api.dto.FeatureDto;
import de.muenchen.isi.geodataeai.api.dto.geometry.GeometryDto;
import de.muenchen.isi.geodataeai.api.dto.geometry.MultiPolygonGeometryDto;
import de.muenchen.isi.geodataeai.api.dto.geometry.PointGeometryDto;
import de.muenchen.isi.geodataeai.api.dto.type.BaublockDto;
import de.muenchen.isi.geodataeai.api.dto.type.BebauungsplanUmgriffDto;
import de.muenchen.isi.geodataeai.api.dto.type.BezirksteilDto;
import de.muenchen.isi.geodataeai.api.dto.type.FlurstueckDto;
import de.muenchen.isi.geodataeai.api.dto.type.GemarkungDto;
import de.muenchen.isi.geodataeai.api.dto.type.GrundschulsprengelDto;
import de.muenchen.isi.geodataeai.api.dto.type.KitaplanungsbereichDto;
import de.muenchen.isi.geodataeai.api.dto.type.MittelschulsprengelDto;
import de.muenchen.isi.geodataeai.api.dto.type.SchulstandortDto;
import de.muenchen.isi.geodataeai.api.dto.type.StadtbezirkDto;
import de.muenchen.isi.geodataeai.api.dto.type.ViertelDto;
import de.muenchen.isi.geodataeai.configuration.MapstructConfiguration;
import de.muenchen.isi.geodataeai.domain.model.FeatureCollectionModel;
import de.muenchen.isi.geodataeai.domain.model.FeatureModel;
import de.muenchen.isi.geodataeai.domain.model.geometry.GeometryModel;
import de.muenchen.isi.geodataeai.domain.model.geometry.MultiPolygonGeometryModel;
import de.muenchen.isi.geodataeai.domain.model.geometry.PointGeometryModel;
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
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.SubclassMapping;

@Mapper(config = MapstructConfiguration.class)
public interface ResponseApiMapper {
    MultiPolygonGeometryDto model2Dto(final MultiPolygonGeometryModel model);

    PointGeometryDto model2Dto(final PointGeometryModel model);

    @SubclassMapping(source = MultiPolygonGeometryModel.class, target = MultiPolygonGeometryDto.class)
    @SubclassMapping(source = PointGeometryModel.class, target = PointGeometryDto.class)
    GeometryDto model2Dto(final GeometryModel model);

    FeatureCollectionDto<FeatureDto<StadtbezirkDto>> stadtbezirkeModel2Dto(
            final FeatureCollectionModel<FeatureModel<StadtbezirkModel>> model);

    FeatureCollectionDto<FeatureDto<GemarkungDto>> gemarkungenModel2Dto(
            final FeatureCollectionModel<FeatureModel<GemarkungModel>> model);

    FeatureCollectionDto<FeatureDto<FlurstueckDto>> flurstueckeModel2Dto(
            final FeatureCollectionModel<FeatureModel<FlurstueckModel>> model);

    FeatureCollectionDto<FeatureDto<SchulstandortDto>> schulstandorteModel2Dto(
            final FeatureCollectionModel<FeatureModel<SchulstandortModel>> model);

    FeatureCollectionDto<FeatureDto<BezirksteilDto>> bezirksteilModel2Dto(
            final FeatureCollectionModel<FeatureModel<BezirksteilModel>> model);

    FeatureCollectionDto<FeatureDto<GrundschulsprengelDto>> grundschulsprengelModel2Dto(
            final FeatureCollectionModel<FeatureModel<GrundschulsprengelModel>> model);

    FeatureCollectionDto<FeatureDto<MittelschulsprengelDto>> mittelschulsprengelModel2Dto(
            final FeatureCollectionModel<FeatureModel<MittelschulsprengelModel>> model);

    FeatureCollectionDto<FeatureDto<KitaplanungsbereichDto>> kitaplanungsbereichModel2Dto(
            final FeatureCollectionModel<FeatureModel<KitaplanungsbereichModel>> model);

    List<KitaplanungsbereichDto> kitaplanungsbereicheModel2Dto(final List<KitaplanungsbereichModel> models);

    List<GrundschulsprengelDto> grundschulsprengelModel2Dto(final List<GrundschulsprengelModel> models);

    FeatureCollectionDto<FeatureDto<ViertelDto>> viertelModel2Dto(
            final FeatureCollectionModel<FeatureModel<ViertelModel>> model);

    FeatureCollectionDto<FeatureDto<BaublockDto>> baubloeckeModel2Dto(
            final FeatureCollectionModel<FeatureModel<BaublockModel>> model);

    FeatureCollectionDto<FeatureDto<BebauungsplanUmgriffDto>> bebauungsplaeneModel2Dto(
            final FeatureCollectionModel<FeatureModel<BebauungsplanUmgriffModel>> model);
}
