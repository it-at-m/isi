package de.muenchen.isi.geodataeai.domain.service;

import de.muenchen.isi.geodataeai.domain.exception.FeatureRequestFailedException;
import de.muenchen.isi.geodataeai.domain.mapper.ResponseDomainMapper;
import de.muenchen.isi.geodataeai.domain.model.FeatureCollectionModel;
import de.muenchen.isi.geodataeai.domain.model.FeatureModel;
import de.muenchen.isi.geodataeai.domain.model.geometry.PointGeometryModel;
import de.muenchen.isi.geodataeai.domain.model.type.BaublockModel;
import de.muenchen.isi.geodataeai.domain.model.type.BebauungsplanUmgriffModel;
import de.muenchen.isi.geodataeai.domain.model.type.BezirksteilModel;
import de.muenchen.isi.geodataeai.domain.model.type.FlurstueckModel;
import de.muenchen.isi.geodataeai.domain.model.type.GemarkungModel;
import de.muenchen.isi.geodataeai.domain.model.type.GrundschulsprengelModel;
import de.muenchen.isi.geodataeai.domain.model.type.KitaplanungsbereichModel;
import de.muenchen.isi.geodataeai.domain.model.type.MittelschulsprengelModel;
import de.muenchen.isi.geodataeai.domain.model.type.StadtbezirkModel;
import de.muenchen.isi.geodataeai.domain.model.type.ViertelModel;
import de.muenchen.isi.geodataeai.infrastructure.client.ArcgisRestClient;
import de.muenchen.isi.geodataeai.infrastructure.entity.Feature;
import de.muenchen.isi.geodataeai.infrastructure.entity.Layer;
import de.muenchen.isi.geodataeai.infrastructure.entity.LayerResponse;
import de.muenchen.isi.geodataeai.infrastructure.entity.enums.FeatureServerLayer;
import de.muenchen.isi.geodataeai.infrastructure.entity.enums.SchoolType;
import de.muenchen.isi.geodataeai.infrastructure.entity.enums.SpatialRelation;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Baublock;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.BebauungsplanUmgriff;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Bezirksteil;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Flurstueck;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Gemarkung;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Grundschulsprengel;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Kitaplanungsbereich;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Mittelschulsprengel;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Stadtbezirk;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Viertel;
import de.muenchen.isi.geodataeai.infrastructure.exception.ArcgisNonRequestException;
import de.muenchen.isi.geodataeai.infrastructure.exception.ClientNonRequestException;
import de.muenchen.isi.geodataeai.infrastructure.exception.ClientRequestException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Point;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PointFeatureService {

    private final ResponseDomainMapper responseDomainMapper;

    private final GeometryOperationService geometryOperationService;

    private final ArcgisRestClient arcgisRestClient;

    /**
     * Ermittelt die Stadtbezirke welche sich mit der im Parameter gegebenen Punktkoordinate
     * überschneiden.
     *
     * @param pointGeometry
     * @return die gefundenen Stadtbezirke
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<StadtbezirkModel>> getStadtbezirke(
            final PointGeometryModel pointGeometry) throws FeatureRequestFailedException {
        final var point = geometryOperationService.createPoint(pointGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.STADTBEZIRKE,
                point,
                new ParameterizedTypeReference<LayerResponse<Layer<Feature<Stadtbezirk>>>>() {
                });
        final var featureModels = feature
                .stream()
                .map(responseDomainMapper::stadtbezirkEntity2Model)
                .collect(Collectors.toList());
        final var featureCollection = new FeatureCollectionModel<FeatureModel<StadtbezirkModel>>();
        featureCollection.setFeatures(featureModels);
        return featureCollection;
    }

    /**
     * Ermittelt die Gemarkungen welche sich mit der im Parameter gegebenen Punktkoordinate
     * überschneiden.
     *
     * @param pointGeometry
     * @return die gefundenen Gemarkungen
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<GemarkungModel>> getGemarkungen(final PointGeometryModel pointGeometry)
            throws FeatureRequestFailedException {
        final var point = geometryOperationService.createPoint(pointGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.GEMARKUNG,
                point,
                new ParameterizedTypeReference<LayerResponse<Layer<Feature<Gemarkung>>>>() {
                });
        final var featureModels = feature
                .stream()
                .map(responseDomainMapper::gemarkungEntity2Model)
                .collect(Collectors.toList());
        final var featureCollection = new FeatureCollectionModel<FeatureModel<GemarkungModel>>();
        featureCollection.setFeatures(featureModels);
        return featureCollection;
    }

    /**
     * Ermittelt die Flurstücke welche sich mit der im Parameter gegebenen Punktkoordinate
     * überschneiden.
     *
     * @param pointGeometry
     * @return die gefundenen Flurstücke
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<FlurstueckModel>> getFlurstuecke(final PointGeometryModel pointGeometry)
            throws FeatureRequestFailedException {
        final var point = geometryOperationService.createPoint(pointGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.FLURSTUECKE,
                point,
                new ParameterizedTypeReference<LayerResponse<Layer<Feature<Flurstueck>>>>() {
                });
        final var featureModels = feature
                .stream()
                .map(responseDomainMapper::flurstueckEntity2Model)
                .collect(Collectors.toList());
        final var featureCollection = new FeatureCollectionModel<FeatureModel<FlurstueckModel>>();
        featureCollection.setFeatures(featureModels);
        return featureCollection;
    }

    /**
     * Ermittelt die Bezirksteile welche sich mit der im Parameter gegebenen Punktkoordinate
     * überschneiden.
     *
     * @param pointGeometry
     * @return die gefundenen Bezirksteile
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<BezirksteilModel>> getBezirksteile(
            final PointGeometryModel pointGeometry) throws FeatureRequestFailedException {
        final var point = geometryOperationService.createPoint(pointGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.BEZIRKSTEILE,
                point,
                new ParameterizedTypeReference<LayerResponse<Layer<Feature<Bezirksteil>>>>() {
                });
        final var featureModels = feature
                .stream()
                .map(responseDomainMapper::bezirksteilEntity2Model)
                .collect(Collectors.toList());
        final var featureCollection = new FeatureCollectionModel<FeatureModel<BezirksteilModel>>();
        featureCollection.setFeatures(featureModels);
        return featureCollection;
    }

    /**
     * Ermittelt die Grundschulsprengel welche sich mit der im Parameter gegebenen Punktkoordinate
     * überschneiden.
     *
     * @param pointGeometry
     * @return die gefundenen Grundschulsprengel
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<GrundschulsprengelModel>> getGrundschulsprengel(
            final PointGeometryModel pointGeometry) throws FeatureRequestFailedException {
        final var point = geometryOperationService.createPoint(pointGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.SCHULSPRENGEL,
                point,
                new ParameterizedTypeReference<LayerResponse<Layer<Feature<Grundschulsprengel>>>>() {
                });
        final var featureModels = feature
                .stream()
                .map(responseDomainMapper::grundschulsprengelEntity2Model)
                .filter(
                        grundschulsprengel -> grundschulsprengel.getProperties().getEbene() == SchoolType.GRUNDSCHULSPRENGEL.getLevel())
                .collect(Collectors.toList());
        final var featureCollection = new FeatureCollectionModel<FeatureModel<GrundschulsprengelModel>>();
        featureCollection.setFeatures(featureModels);
        return featureCollection;
    }

    /**
     * Ermittelt die Mittelschulsprengel welche sich mit der im Parameter gegebenen Punktkoordinate
     * überschneiden.
     *
     * @param pointGeometry
     * @return die gefundenen Mittelschulsprengel
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<MittelschulsprengelModel>> getMittelschulsprengel(
            final PointGeometryModel pointGeometry) throws FeatureRequestFailedException {
        final var point = geometryOperationService.createPoint(pointGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.SCHULSPRENGEL,
                point,
                new ParameterizedTypeReference<LayerResponse<Layer<Feature<Mittelschulsprengel>>>>() {
                });
        final var featureModels = feature
                .stream()
                .map(responseDomainMapper::mittelschulsprengelEntity2Model)
                .filter(
                        mittelschulsprengel -> mittelschulsprengel.getProperties().getEbene() == SchoolType.MITTELSCHULSPRENGEL.getLevel())
                .collect(Collectors.toList());
        final var featureCollection = new FeatureCollectionModel<FeatureModel<MittelschulsprengelModel>>();
        featureCollection.setFeatures(featureModels);
        return featureCollection;
    }

    /**
     * Ermittelt die Kitaplanungsbereiche welche sich mit der im Parameter gegebenen Punktkoordinate
     * überschneiden.
     *
     * @param pointGeometry
     * @return die gefundenen Kitaplanungsbereiche
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<KitaplanungsbereichModel>> getKitaplanungsbereiche(
            final PointGeometryModel pointGeometry) throws FeatureRequestFailedException {
        final var point = geometryOperationService.createPoint(pointGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.KITAPLANUNGSBEREICHE,
                point,
                new ParameterizedTypeReference<LayerResponse<Layer<Feature<Kitaplanungsbereich>>>>() {
                });
        final var featureModels = feature
                .stream()
                .map(responseDomainMapper::kitaplanungsbereichEntity2Model)
                .collect(Collectors.toList());
        final var featureCollection = new FeatureCollectionModel<FeatureModel<KitaplanungsbereichModel>>();
        featureCollection.setFeatures(featureModels);
        return featureCollection;
    }

    /**
     * Ermittelt die Viertel welche sich mit der im Parameter gegebenen Punktkoordinate überschneiden.
     *
     * @param pointGeometry
     * @return die gefundenen Viertel
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<ViertelModel>> getViertel(final PointGeometryModel pointGeometry)
            throws FeatureRequestFailedException {
        final var point = geometryOperationService.createPoint(pointGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.VIERTEL,
                point,
                new ParameterizedTypeReference<LayerResponse<Layer<Feature<Viertel>>>>() {
                });
        final var featureModels = feature
                .stream()
                .map(responseDomainMapper::viertelEntity2Model)
                .collect(Collectors.toList());
        final var featureCollection = new FeatureCollectionModel<FeatureModel<ViertelModel>>();
        featureCollection.setFeatures(featureModels);
        return featureCollection;
    }

    /**
     * Ermittelt die Baublöcke welche sich mit der im Parameter gegebenen Punktkoordinate überschneiden.
     *
     * @param pointGeometry
     * @return die gefundenen Baublöcke
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<BaublockModel>> getBaubloecke(final PointGeometryModel pointGeometry)
            throws FeatureRequestFailedException {
        final var point = geometryOperationService.createPoint(pointGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.BAUBLOECKE,
                point,
                new ParameterizedTypeReference<LayerResponse<Layer<Feature<Baublock>>>>() {
                });
        final var featureModels = feature
                .stream()
                .map(responseDomainMapper::baublockEntity2Model)
                .collect(Collectors.toList());
        final var featureCollection = new FeatureCollectionModel<FeatureModel<BaublockModel>>();
        featureCollection.setFeatures(featureModels);
        return featureCollection;
    }

    /**
     * Ermittelt die Bebauungsplan-Umgriffe welche sich mit der im Parameter gegebenen Punktkoordinate
     * überschneiden.
     *
     * @param pointGeometry
     * @return die gefundenen Bebauungsplan-Umgriffe
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<BebauungsplanUmgriffModel>> getBebauungsplaene(
            final PointGeometryModel pointGeometry) throws FeatureRequestFailedException {
        final var point = geometryOperationService.createPoint(pointGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.BEBAUUNGSPLAN_UMGRIFF,
                point,
                new ParameterizedTypeReference<LayerResponse<Layer<Feature<BebauungsplanUmgriff>>>>() {
                });
        final var featureModels = feature
                .stream()
                .map(responseDomainMapper::bebauungsplanUmgriffEntity2Model)
                .collect(Collectors.toList());
        final var featureCollection = new FeatureCollectionModel<FeatureModel<BebauungsplanUmgriffModel>>();
        featureCollection.setFeatures(featureModels);
        return featureCollection;
    }

    /**
     * Zum Ausführen des Request an den Geoserver.
     *
     * @param layer der Layer im FeatureServer in dem sich das Feature befindet
     * @param point mit dem sich die Feature überschneiden sollen
     * @param typeRef definiert die Datenstruktur welche vom Geoserver erwartet und von dieser Methode
     *            zurückgegeben wird
     * @param <TYPE_WITH_ATTRIBUTES> als konkrete Ausprägung der erwarteten Feature-Datenstruktur.
     * @return die gefundenen Feature.
     * @throws FeatureRequestFailedException
     */
    protected <TYPE_WITH_ATTRIBUTES> Set<Feature<TYPE_WITH_ATTRIBUTES>> extractFeature(
            final FeatureServerLayer layer,
            final Point point,
            final ParameterizedTypeReference<LayerResponse<Layer<Feature<TYPE_WITH_ATTRIBUTES>>>> typeRef) throws FeatureRequestFailedException {
        Set<Feature<TYPE_WITH_ATTRIBUTES>> feature = new HashSet<>();
        try {
            final var response = arcgisRestClient.getFeatureData(layer, SpatialRelation.INTERSECTS, point, typeRef);
            final var featureResponse = response
                    .getLayers()
                    .stream()
                    .map(Layer::getFeatures)
                    .flatMap(Collection::stream)
                    .collect(Collectors.toSet());
            feature.addAll(featureResponse);
        } catch (ArcgisNonRequestException | ClientRequestException | ClientNonRequestException exception) {
            final var message = "Die Ermittlung der Feature für eine Punktkoordinate ist fehlgeschlagen.";
            final var exceptionToThrow = new FeatureRequestFailedException(message, exception);
            log.error(message, exceptionToThrow);
            throw exceptionToThrow;
        }
        return feature;
    }
}
