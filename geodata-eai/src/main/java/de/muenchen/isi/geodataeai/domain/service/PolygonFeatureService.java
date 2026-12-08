package de.muenchen.isi.geodataeai.domain.service;

import de.muenchen.isi.geodataeai.domain.exception.FeatureRequestFailedException;
import de.muenchen.isi.geodataeai.domain.exception.GeometryOperationFailedException;
import de.muenchen.isi.geodataeai.domain.mapper.ResponseDomainMapper;
import de.muenchen.isi.geodataeai.domain.model.FeatureCollectionModel;
import de.muenchen.isi.geodataeai.domain.model.FeatureModel;
import de.muenchen.isi.geodataeai.domain.model.geometry.MultiPolygonGeometryModel;
import de.muenchen.isi.geodataeai.domain.model.type.BezirksteilModel;
import de.muenchen.isi.geodataeai.domain.model.type.FlurstueckModel;
import de.muenchen.isi.geodataeai.domain.model.type.GemarkungModel;
import de.muenchen.isi.geodataeai.domain.model.type.GrundschulsprengelModel;
import de.muenchen.isi.geodataeai.domain.model.type.KitaplanungsbereichModel;
import de.muenchen.isi.geodataeai.domain.model.type.MittelschulsprengelModel;
import de.muenchen.isi.geodataeai.domain.model.type.SchulstandortModel;
import de.muenchen.isi.geodataeai.domain.model.type.StadtbezirkModel;
import de.muenchen.isi.geodataeai.domain.model.type.ViertelModel;
import de.muenchen.isi.geodataeai.infrastructure.client.ArcgisRestClient;
import de.muenchen.isi.geodataeai.infrastructure.entity.Feature;
import de.muenchen.isi.geodataeai.infrastructure.entity.Layer;
import de.muenchen.isi.geodataeai.infrastructure.entity.LayerResponse;
import de.muenchen.isi.geodataeai.infrastructure.entity.enums.FeatureServerLayer;
import de.muenchen.isi.geodataeai.infrastructure.entity.enums.SchoolType;
import de.muenchen.isi.geodataeai.infrastructure.entity.enums.SpatialRelation;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Bezirksteil;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Flurstueck;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Gemarkung;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Grundschulsprengel;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Kitaplanungsbereich;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Mittelschulsprengel;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Schulstandort;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Stadtbezirk;
import de.muenchen.isi.geodataeai.infrastructure.entity.type.Viertel;
import de.muenchen.isi.geodataeai.infrastructure.exception.ArcgisNonRequestException;
import de.muenchen.isi.geodataeai.infrastructure.exception.ClientNonRequestException;
import de.muenchen.isi.geodataeai.infrastructure.exception.ClientRequestException;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Polygon;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PolygonFeatureService {

    /**
     * NUTZUNGSART-Code für Straßen-Flurstücke, welche bei der automatischen Ermittlung
     * der Flurstücke innerhalb eines Baublock- oder Bebauungsplan-Umgriffs ausgeschlossen werden.
     */
    protected static final long NUTZUNGSART_STRASSE = 510L;

    private final ResponseDomainMapper responseDomainMapper;

    private final GeometryOperationService geometryOperationService;

    private final ArcgisRestClient arcgisRestClient;

    /**
     * Ermittelt die Stadtbezirke welche sich mit dem im Parameter gegebenen Multipolygon überschneiden.
     *
     * @param multiPolygonGeometry
     * @return die gefundenen Stadtbezirke
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<StadtbezirkModel>> getStadtbezirke(
            final MultiPolygonGeometryModel multiPolygonGeometry) throws FeatureRequestFailedException, GeometryOperationFailedException {
        final var polygone = geometryOperationService.getPolygonsFromMultiPolygonGeometryModel(multiPolygonGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.STADTBEZIRKE,
                polygone,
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
     * Ermittelt die Gemarkungen welche sich mit dem im Parameter gegebenen Multipolygon überschneiden.
     *
     * @param multiPolygonGeometry
     * @return die gefundenen Gemarkungen
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<GemarkungModel>> getGemarkungen(
            final MultiPolygonGeometryModel multiPolygonGeometry) throws FeatureRequestFailedException, GeometryOperationFailedException {
        final var polygone = geometryOperationService.getPolygonsFromMultiPolygonGeometryModel(multiPolygonGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.GEMARKUNG,
                polygone,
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
     * Ermittelt die Flurstücke welche sich mit dem im Parameter gegebenen Multipolygon überschneiden.
     *
     * @param multiPolygonGeometry
     * @return die gefundenen Flurstücke
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<FlurstueckModel>> getFlurstuecke(
            final MultiPolygonGeometryModel multiPolygonGeometry) throws FeatureRequestFailedException, GeometryOperationFailedException {
        final var polygone = geometryOperationService.getPolygonsFromMultiPolygonGeometryModel(multiPolygonGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.FLURSTUECKE,
                polygone,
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
     * Ermittelt die Flurstücke, deren Zentroid (Mittelpunkt) innerhalb des im Parameter gegebenen
     * Multipolygons (Umgriff eines Baublocks oder Bebauungsplans) liegt, unter Ausschluss von
     * Straßen-Flurstücken (NUTZUNGSART {@value #NUTZUNGSART_STRASSE}).
     * <p>
     * Im Gegensatz zu {@link #getFlurstuecke(MultiPolygonGeometryModel)}, welche alle mit dem
     * Umgriff überschneidenden Flurstücke liefert, wird hier zusätzlich clientseitig anhand des
     * Zentroids gefiltert, um Flurstücke auszuschließen, die den Umgriff nur ungewollt am Rand
     * schneiden.
     *
     * @param multiPolygonGeometry der Umgriff, innerhalb dessen die Flurstücke ermittelt werden sollen
     * @return die gefundenen Flurstücke, deren Zentroid im Umgriff liegt und die keine Straßen sind
     * @throws FeatureRequestFailedException
     * @throws GeometryOperationFailedException
     */
    public FeatureCollectionModel<FeatureModel<FlurstueckModel>> getFlurstueckeInnerhalbUmgriff(
            final MultiPolygonGeometryModel multiPolygonGeometry) throws FeatureRequestFailedException, GeometryOperationFailedException {
        final var polygone = geometryOperationService.getPolygonsFromMultiPolygonGeometryModel(multiPolygonGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.FLURSTUECKE,
                polygone,
                new ParameterizedTypeReference<LayerResponse<Layer<Feature<Flurstueck>>>>() {
                });
        final var featureModels = feature
                .stream()
                .filter(this::isNotStrasse)
                .filter(einzelfeature -> this.isCentroidWithinPolygone(einzelfeature, polygone))
                .map(responseDomainMapper::flurstueckEntity2Model)
                .collect(Collectors.toList());
        final var featureCollection = new FeatureCollectionModel<FeatureModel<FlurstueckModel>>();
        featureCollection.setFeatures(featureModels);
        return featureCollection;
    }

    private boolean isNotStrasse(final Feature<Flurstueck> feature) {
        final var nutzungsart = feature.getAttributes() != null ? feature.getAttributes().getNutzungsart() : null;
        return !Long.valueOf(NUTZUNGSART_STRASSE).equals(nutzungsart);
    }

    private boolean isCentroidWithinPolygone(final Feature<Flurstueck> feature, final List<Polygon> polygone) {
        try {
            final var geometryModel = geometryOperationService.createGeometryModel(feature.getGeometry());
            if (!(geometryModel instanceof MultiPolygonGeometryModel)) {
                return false;
            }
            final var multiPolygon = geometryOperationService.createMultiPolygon(
                    (MultiPolygonGeometryModel) geometryModel);
            final var centroid = multiPolygon.getCentroid();
            return polygone.stream().anyMatch(polygon -> polygon.covers(centroid));
        } catch (final GeometryOperationFailedException exception) {
            log.warn("Der Zentroid eines Flurstücks konnte nicht ermittelt werden.", exception);
            return false;
        }
    }

    /**
     * Ermittelt die Schulstandorte welche sich mit dem im Parameter gegebenen Multipolygon
     * überschneiden.
     *
     * @param multiPolygonGeometry
     * @return die gefundenen Schulstandorte
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<SchulstandortModel>> getSchulstandorte(
            final MultiPolygonGeometryModel multiPolygonGeometry) throws FeatureRequestFailedException, GeometryOperationFailedException {
        final var polygone = geometryOperationService.getPolygonsFromMultiPolygonGeometryModel(multiPolygonGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.SCHULSTANDORT,
                polygone,
                new ParameterizedTypeReference<LayerResponse<Layer<Feature<Schulstandort>>>>() {
                });
        final var featureModels = feature
                .stream()
                .map(responseDomainMapper::schulstandortEntity2Model)
                .collect(Collectors.toList());
        final var featureCollection = new FeatureCollectionModel<FeatureModel<SchulstandortModel>>();
        featureCollection.setFeatures(featureModels);
        return featureCollection;
    }

    /**
     * Ermittelt die Bezirksteile welche sich mit dem im Parameter gegebenen Multipolygon überschneiden.
     *
     * @param multiPolygonGeometry
     * @return die gefundenen Bezirksteile
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<BezirksteilModel>> getBezirksteile(
            final MultiPolygonGeometryModel multiPolygonGeometry) throws FeatureRequestFailedException, GeometryOperationFailedException {
        final var polygone = geometryOperationService.getPolygonsFromMultiPolygonGeometryModel(multiPolygonGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.BEZIRKSTEILE,
                polygone,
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
     * Ermittelt die Grundschulsprengel welche sich mit dem im Parameter gegebenen Multipolygon
     * überschneiden.
     *
     * @param multiPolygonGeometry
     * @return die gefundenen Grundschulsprengel
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<GrundschulsprengelModel>> getGrundschulsprengel(
            final MultiPolygonGeometryModel multiPolygonGeometry) throws FeatureRequestFailedException, GeometryOperationFailedException {
        final var polygone = geometryOperationService.getPolygonsFromMultiPolygonGeometryModel(multiPolygonGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.SCHULSPRENGEL,
                polygone,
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
     * Ermittelt die Mittelschulsprengel welche sich mit dem im Parameter gegebenen Multipolygon
     * überschneiden.
     *
     * @param multiPolygonGeometry
     * @return die gefundenen Mittelschulsprengel
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<MittelschulsprengelModel>> getMittelschulsprengel(
            final MultiPolygonGeometryModel multiPolygonGeometry) throws FeatureRequestFailedException, GeometryOperationFailedException {
        final var polygone = geometryOperationService.getPolygonsFromMultiPolygonGeometryModel(multiPolygonGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.SCHULSPRENGEL,
                polygone,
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
     * Ermittelt die Kitaplanungsbereiche welche sich mit dem im Parameter gegebenen Multipolygon
     * überschneiden.
     *
     * @param multiPolygonGeometry
     * @return die gefundenen Kitaplanungsbereiche
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<KitaplanungsbereichModel>> getKitaplanungsbereiche(
            final MultiPolygonGeometryModel multiPolygonGeometry) throws FeatureRequestFailedException, GeometryOperationFailedException {
        final var polygone = geometryOperationService.getPolygonsFromMultiPolygonGeometryModel(multiPolygonGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.KITAPLANUNGSBEREICHE,
                polygone,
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
     * Ermittelt die Viertel welche sich mit dem im Parameter gegebenen Multipolygon überschneiden.
     *
     * @param multiPolygonGeometry
     * @return die gefundenen Viertel
     * @throws FeatureRequestFailedException
     */
    public FeatureCollectionModel<FeatureModel<ViertelModel>> getViertel(
            final MultiPolygonGeometryModel multiPolygonGeometry) throws FeatureRequestFailedException, GeometryOperationFailedException {
        final var polygone = geometryOperationService.getPolygonsFromMultiPolygonGeometryModel(multiPolygonGeometry);
        final var feature = this.extractFeature(
                FeatureServerLayer.VIERTEL,
                polygone,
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
     * Zum Ausführen des Request an den Geoserver.
     *
     * @param layer der Layer im FeatureServer in dem sich das Feature befindet
     * @param polygone mit dem sich die Feature überschneiden sollen
     * @param typeRef definiert die Datenstruktur welche vom Geoserver erwartet und von dieser Methode
     *            zurückgegeben wird
     * @param <TYPE_WITH_ATTRIBUTES> als konkrete Ausprägung der erwarteten Feature-Datenstruktur.
     * @return die gefundenen Feature.
     * @throws FeatureRequestFailedException
     */
    protected <TYPE_WITH_ATTRIBUTES> Set<Feature<TYPE_WITH_ATTRIBUTES>> extractFeature(
            final FeatureServerLayer layer,
            final List<Polygon> polygone,
            final ParameterizedTypeReference<LayerResponse<Layer<Feature<TYPE_WITH_ATTRIBUTES>>>> typeRef) throws FeatureRequestFailedException {
        Set<Feature<TYPE_WITH_ATTRIBUTES>> feature = new HashSet<>();
        try {
            for (final var polygon : polygone) {
                final var response = arcgisRestClient.getFeatureData(
                        layer,
                        SpatialRelation.INTERSECTS,
                        polygon,
                        typeRef);
                final var featureResponse = response
                        .getLayers()
                        .stream()
                        .map(Layer::getFeatures)
                        .flatMap(Collection::stream)
                        .collect(Collectors.toSet());
                feature.addAll(featureResponse);
            }
        } catch (ArcgisNonRequestException | ClientRequestException | ClientNonRequestException exception) {
            final var message = "Die Ermittlung der Feature für ein Multipolygon ist fehlgeschlagen.";
            final var exceptionToThrow = new FeatureRequestFailedException(message, exception);
            log.error(message, exceptionToThrow);
            throw exceptionToThrow;
        }
        return feature;
    }
}
