package de.muenchen.isi.geodataeai.domain.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import de.muenchen.isi.geodataeai.domain.exception.FeatureRequestFailedException;
import de.muenchen.isi.geodataeai.domain.exception.GeometryOperationFailedException;
import de.muenchen.isi.geodataeai.domain.mapper.ResponseDomainMapper;
import de.muenchen.isi.geodataeai.domain.mapper.ResponseDomainMapperImpl;
import de.muenchen.isi.geodataeai.domain.model.FeatureCollectionModel;
import de.muenchen.isi.geodataeai.domain.model.FeatureModel;
import de.muenchen.isi.geodataeai.domain.model.geometry.MultiPolygonGeometryModel;
import de.muenchen.isi.geodataeai.domain.model.geometry.PointGeometryModel;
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
import de.muenchen.isi.geodataeai.infrastructure.entity.geometry.ArcgisPoint;
import de.muenchen.isi.geodataeai.infrastructure.entity.geometry.ArcgisRings;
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
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.geotools.geometry.jts.JTSFactoryFinder;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.locationtech.jts.geom.Coordinate;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.core.ParameterizedTypeReference;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PolygonFeatureServiceTest {

    private final GeometryOperationService geometryOperationService = new GeometryOperationService();
    private ResponseDomainMapper responseDomainMapper = new ResponseDomainMapperImpl();

    @Mock
    private ArcgisRestClient arcgisRestClient;

    private PolygonFeatureService polygonFeatureService;

    @BeforeEach
    public void beforeEach() throws NoSuchFieldException, IllegalAccessException {
        this.responseDomainMapper = new ResponseDomainMapperImpl();
        Field fieldGeometryOperationService = responseDomainMapper
                .getClass()
                .getSuperclass()
                .getDeclaredField("geometryOperationService");
        fieldGeometryOperationService.setAccessible(true);
        fieldGeometryOperationService.set(responseDomainMapper, geometryOperationService);
        this.polygonFeatureService = new PolygonFeatureService(
                responseDomainMapper,
                geometryOperationService,
                arcgisRestClient);
        Mockito.reset(arcgisRestClient);
    }

    @Test
    void getStadtbezirke()
            throws ArcgisNonRequestException, ClientNonRequestException, ClientRequestException, GeometryOperationFailedException,
            FeatureRequestFailedException {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var polygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(10.646196, 49.641926),
                        new Coordinate(11.693760, 49.619309),
                        new Coordinate(10.995384, 49.157142),
                        new Coordinate(10.646196, 49.641926),
                }));
        final var typeRef = new ParameterizedTypeReference<LayerResponse<Layer<Feature<Stadtbezirk>>>>() {
        };

        final var stadtbezirk = new Stadtbezirk();
        stadtbezirk.setName("NAME");
        Feature<Stadtbezirk> arcgisFeature = new Feature<>();
        ArcgisRings rings = new ArcgisRings();
        rings.setRings(
                List.of(
                        List.of(
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                        )));
        arcgisFeature.setAttributes(stadtbezirk);
        arcgisFeature.setGeometry(rings);
        Layer<Feature<Stadtbezirk>> arcgisLayer = new Layer<>();
        arcgisLayer.setFeatures(List.of(arcgisFeature));
        arcgisLayer.setId(FeatureServerLayer.STADTBEZIRKE.getId());
        LayerResponse<Layer<Feature<Stadtbezirk>>> arcgisLayerResponse = new LayerResponse<>();
        arcgisLayerResponse.setLayers(List.of(arcgisLayer));

        Mockito.when(
                arcgisRestClient.getFeatureData(
                        FeatureServerLayer.STADTBEZIRKE,
                        SpatialRelation.INTERSECTS,
                        polygon,
                        typeRef))
                .thenReturn(arcgisLayerResponse);

        final var multiPolygonGeometryModelRequest = new MultiPolygonGeometryModel();
        multiPolygonGeometryModelRequest.setType("MultiPolygon");
        multiPolygonGeometryModelRequest.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926)),
                                        List.of(BigDecimal.valueOf(11.693760), BigDecimal.valueOf(49.619309)),
                                        List.of(BigDecimal.valueOf(10.995384), BigDecimal.valueOf(49.157142)),
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926))))));

        final var result = polygonFeatureService.getStadtbezirke(multiPolygonGeometryModelRequest);

        final var stadtbezirkModel = new StadtbezirkModel();
        stadtbezirkModel.setName("NAME");
        final var multiPolygonGeometryModel = new MultiPolygonGeometryModel();
        multiPolygonGeometryModel.setType("MultiPolygon");
        multiPolygonGeometryModel.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                        List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                        List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                                ))));
        final var featureModel = new FeatureModel<StadtbezirkModel>();
        featureModel.setProperties(stadtbezirkModel);
        featureModel.setGeometry(multiPolygonGeometryModel);
        final var featureCollectionModel = new FeatureCollectionModel<FeatureModel<StadtbezirkModel>>();
        featureCollectionModel.setFeatures(List.of(featureModel));

        assertThat(result, is(featureCollectionModel));
    }

    @Test
    void getGemarkungen()
            throws FeatureRequestFailedException, ArcgisNonRequestException, ClientNonRequestException, ClientRequestException,
            GeometryOperationFailedException {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var polygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(10.646196, 49.641926),
                        new Coordinate(11.693760, 49.619309),
                        new Coordinate(10.995384, 49.157142),
                        new Coordinate(10.646196, 49.641926),
                }));
        final var typeRef = new ParameterizedTypeReference<LayerResponse<Layer<Feature<Gemarkung>>>>() {
        };

        final var gemarkung = new Gemarkung();
        gemarkung.setGemarkungName("NAME");
        Feature<Gemarkung> arcgisFeature = new Feature<>();
        ArcgisRings rings = new ArcgisRings();
        rings.setRings(
                List.of(
                        List.of(
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                        )));
        arcgisFeature.setAttributes(gemarkung);
        arcgisFeature.setGeometry(rings);
        Layer<Feature<Gemarkung>> arcgisLayer = new Layer<>();
        arcgisLayer.setFeatures(List.of(arcgisFeature));
        arcgisLayer.setId(FeatureServerLayer.GEMARKUNG.getId());
        LayerResponse<Layer<Feature<Gemarkung>>> arcgisLayerResponse = new LayerResponse<>();
        arcgisLayerResponse.setLayers(List.of(arcgisLayer));

        Mockito.when(
                arcgisRestClient.getFeatureData(FeatureServerLayer.GEMARKUNG, SpatialRelation.INTERSECTS, polygon, typeRef)).thenReturn(arcgisLayerResponse);

        final var multiPolygonGeometryModelRequest = new MultiPolygonGeometryModel();
        multiPolygonGeometryModelRequest.setType("MultiPolygon");
        multiPolygonGeometryModelRequest.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926)),
                                        List.of(BigDecimal.valueOf(11.693760), BigDecimal.valueOf(49.619309)),
                                        List.of(BigDecimal.valueOf(10.995384), BigDecimal.valueOf(49.157142)),
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926))))));

        final var result = polygonFeatureService.getGemarkungen(multiPolygonGeometryModelRequest);

        final var gemarkungModel = new GemarkungModel();
        gemarkungModel.setGemarkungName("NAME");
        final var multiPolygonGeometryModel = new MultiPolygonGeometryModel();
        multiPolygonGeometryModel.setType("MultiPolygon");
        multiPolygonGeometryModel.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                        List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                        List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                                ))));
        final var featureModel = new FeatureModel<GemarkungModel>();
        featureModel.setProperties(gemarkungModel);
        featureModel.setGeometry(multiPolygonGeometryModel);
        final var featureCollectionModel = new FeatureCollectionModel<FeatureModel<GemarkungModel>>();
        featureCollectionModel.setFeatures(List.of(featureModel));

        assertThat(result, is(featureCollectionModel));
    }

    @Test
    void getFlurstuecke()
            throws ArcgisNonRequestException, ClientNonRequestException, ClientRequestException, FeatureRequestFailedException,
            GeometryOperationFailedException {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var polygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(10.646196, 49.641926),
                        new Coordinate(11.693760, 49.619309),
                        new Coordinate(10.995384, 49.157142),
                        new Coordinate(10.646196, 49.641926),
                }));
        final var typeRef = new ParameterizedTypeReference<LayerResponse<Layer<Feature<Flurstueck>>>>() {
        };

        final var flurstueck = new Flurstueck();
        flurstueck.setLage("LAGE");
        Feature<Flurstueck> arcgisFeature = new Feature<>();
        ArcgisRings rings = new ArcgisRings();
        rings.setRings(
                List.of(
                        List.of(
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                        )));
        arcgisFeature.setAttributes(flurstueck);
        arcgisFeature.setGeometry(rings);
        Layer<Feature<Flurstueck>> arcgisLayer = new Layer<>();
        arcgisLayer.setFeatures(List.of(arcgisFeature));
        arcgisLayer.setId(FeatureServerLayer.FLURSTUECKE.getId());
        LayerResponse<Layer<Feature<Flurstueck>>> arcgisLayerResponse = new LayerResponse<>();
        arcgisLayerResponse.setLayers(List.of(arcgisLayer));

        Mockito.when(
                arcgisRestClient.getFeatureData(
                        FeatureServerLayer.FLURSTUECKE,
                        SpatialRelation.INTERSECTS,
                        polygon,
                        typeRef))
                .thenReturn(arcgisLayerResponse);

        final var multiPolygonGeometryModelRequest = new MultiPolygonGeometryModel();
        multiPolygonGeometryModelRequest.setType("MultiPolygon");
        multiPolygonGeometryModelRequest.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926)),
                                        List.of(BigDecimal.valueOf(11.693760), BigDecimal.valueOf(49.619309)),
                                        List.of(BigDecimal.valueOf(10.995384), BigDecimal.valueOf(49.157142)),
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926))))));

        final var result = polygonFeatureService.getFlurstuecke(multiPolygonGeometryModelRequest);

        final var flurstueckModel = new FlurstueckModel();
        flurstueckModel.setLage("LAGE");
        final var multiPolygonGeometryModel = new MultiPolygonGeometryModel();
        multiPolygonGeometryModel.setType("MultiPolygon");
        multiPolygonGeometryModel.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                        List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                        List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                                ))));
        final var featureModel = new FeatureModel<FlurstueckModel>();
        featureModel.setProperties(flurstueckModel);
        featureModel.setGeometry(multiPolygonGeometryModel);
        final var featureCollectionModel = new FeatureCollectionModel<FeatureModel<FlurstueckModel>>();
        featureCollectionModel.setFeatures(List.of(featureModel));

        assertThat(result, is(featureCollectionModel));
    }

    @Test
    void getFlurstueckeInnerhalbUmgriff()
            throws ArcgisNonRequestException, ClientNonRequestException, ClientRequestException, FeatureRequestFailedException,
            GeometryOperationFailedException {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var polygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(0, 0),
                        new Coordinate(0, 10),
                        new Coordinate(10, 10),
                        new Coordinate(10, 0),
                        new Coordinate(0, 0),
                }));
        final var typeRef = new ParameterizedTypeReference<LayerResponse<Layer<Feature<Flurstueck>>>>() {
        };

        // Flurstück, dessen Zentroid innerhalb des Umgriffs liegt und das keine Straße ist -> wird erwartet.
        final var flurstueckInnerhalb = new Flurstueck();
        flurstueckInnerhalb.setLage("INNERHALB");
        flurstueckInnerhalb.setNutzungsart(100L);
        final var featureInnerhalb = new Feature<Flurstueck>();
        featureInnerhalb.setAttributes(flurstueckInnerhalb);
        featureInnerhalb.setGeometry(createRingsForSquare(4, 6));

        // Flurstück an derselben Stelle, aber eine Straße -> wird ausgeschlossen.
        final var flurstueckStrasse = new Flurstueck();
        flurstueckStrasse.setLage("STRASSE");
        flurstueckStrasse.setNutzungsart(PolygonFeatureService.NUTZUNGSART_STRASSE);
        final var featureStrasse = new Feature<Flurstueck>();
        featureStrasse.setAttributes(flurstueckStrasse);
        featureStrasse.setGeometry(createRingsForSquare(4, 6));

        // Flurstück, dessen Zentroid außerhalb des Umgriffs liegt -> wird ausgeschlossen.
        final var flurstueckAusserhalb = new Flurstueck();
        flurstueckAusserhalb.setLage("AUSSERHALB");
        flurstueckAusserhalb.setNutzungsart(100L);
        final var featureAusserhalb = new Feature<Flurstueck>();
        featureAusserhalb.setAttributes(flurstueckAusserhalb);
        featureAusserhalb.setGeometry(createRingsForSquare(100, 102));

        final Layer<Feature<Flurstueck>> arcgisLayer = new Layer<>();
        arcgisLayer.setFeatures(List.of(featureInnerhalb, featureStrasse, featureAusserhalb));
        arcgisLayer.setId(FeatureServerLayer.FLURSTUECKE.getId());
        final LayerResponse<Layer<Feature<Flurstueck>>> arcgisLayerResponse = new LayerResponse<>();
        arcgisLayerResponse.setLayers(List.of(arcgisLayer));

        Mockito.when(
                arcgisRestClient.getFeatureData(
                        FeatureServerLayer.FLURSTUECKE,
                        SpatialRelation.INTERSECTS,
                        polygon,
                        typeRef))
                .thenReturn(arcgisLayerResponse);

        final var multiPolygonGeometryModelRequest = new MultiPolygonGeometryModel();
        multiPolygonGeometryModelRequest.setType("MultiPolygon");
        multiPolygonGeometryModelRequest.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(0), BigDecimal.valueOf(0)),
                                        List.of(BigDecimal.valueOf(0), BigDecimal.valueOf(10)),
                                        List.of(BigDecimal.valueOf(10), BigDecimal.valueOf(10)),
                                        List.of(BigDecimal.valueOf(10), BigDecimal.valueOf(0)),
                                        List.of(BigDecimal.valueOf(0), BigDecimal.valueOf(0))))));

        final var result = polygonFeatureService.getFlurstueckeInnerhalbUmgriff(multiPolygonGeometryModelRequest);

        assertThat(result.getFeatures().size(), is(1));
        assertThat(result.getFeatures().get(0).getProperties().getLage(), is("INNERHALB"));
    }

    private ArcgisRings createRingsForSquare(final double from, final double to) {
        final var rings = new ArcgisRings();
        rings.setRings(
                List.of(
                        List.of(
                                List.of(BigDecimal.valueOf(from), BigDecimal.valueOf(from)),
                                List.of(BigDecimal.valueOf(from), BigDecimal.valueOf(to)),
                                List.of(BigDecimal.valueOf(to), BigDecimal.valueOf(to)),
                                List.of(BigDecimal.valueOf(to), BigDecimal.valueOf(from)),
                                List.of(BigDecimal.valueOf(from), BigDecimal.valueOf(from)))));
        return rings;
    }

    @Test
    void getSchulstandorte()
            throws ArcgisNonRequestException, ClientNonRequestException, ClientRequestException, GeometryOperationFailedException,
            FeatureRequestFailedException {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var polygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(10.646196, 49.641926),
                        new Coordinate(11.693760, 49.619309),
                        new Coordinate(10.995384, 49.157142),
                        new Coordinate(10.646196, 49.641926),
                }));
        final var typeRef = new ParameterizedTypeReference<LayerResponse<Layer<Feature<Schulstandort>>>>() {
        };

        final var schulstandort = new Schulstandort();
        schulstandort.setSchulname("NAME");
        Feature<Schulstandort> arcgisFeature = new Feature<>();
        ArcgisPoint arcgisPoint = new ArcgisPoint();
        arcgisPoint.setX(BigDecimal.TEN);
        arcgisPoint.setY(BigDecimal.ONE);
        arcgisFeature.setAttributes(schulstandort);
        arcgisFeature.setGeometry(arcgisPoint);
        Layer<Feature<Schulstandort>> arcgisLayer = new Layer<>();
        arcgisLayer.setFeatures(List.of(arcgisFeature));
        arcgisLayer.setId(FeatureServerLayer.SCHULSTANDORT.getId());
        LayerResponse<Layer<Feature<Schulstandort>>> arcgisLayerResponse = new LayerResponse<>();
        arcgisLayerResponse.setLayers(List.of(arcgisLayer));

        Mockito.when(
                arcgisRestClient.getFeatureData(
                        FeatureServerLayer.SCHULSTANDORT,
                        SpatialRelation.INTERSECTS,
                        polygon,
                        typeRef))
                .thenReturn(arcgisLayerResponse);

        final var multiPolygonGeometryModelRequest = new MultiPolygonGeometryModel();
        multiPolygonGeometryModelRequest.setType("MultiPolygon");
        multiPolygonGeometryModelRequest.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926)),
                                        List.of(BigDecimal.valueOf(11.693760), BigDecimal.valueOf(49.619309)),
                                        List.of(BigDecimal.valueOf(10.995384), BigDecimal.valueOf(49.157142)),
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926))))));

        final var result = polygonFeatureService.getSchulstandorte(multiPolygonGeometryModelRequest);

        final var schulstandortModel = new SchulstandortModel();
        schulstandortModel.setSchulname("NAME");
        final var pointGeometryModel = new PointGeometryModel();
        pointGeometryModel.setType("Point");
        pointGeometryModel.setCoordinates(List.of(BigDecimal.TEN, BigDecimal.ONE));
        final var featureModel = new FeatureModel<SchulstandortModel>();
        featureModel.setProperties(schulstandortModel);
        featureModel.setGeometry(pointGeometryModel);
        final var featureCollectionModel = new FeatureCollectionModel<FeatureModel<SchulstandortModel>>();
        featureCollectionModel.setFeatures(List.of(featureModel));

        assertThat(result, is(featureCollectionModel));
    }

    @Test
    void getBezirksteile()
            throws ArcgisNonRequestException, ClientNonRequestException, ClientRequestException, GeometryOperationFailedException,
            FeatureRequestFailedException {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var polygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(10.646196, 49.641926),
                        new Coordinate(11.693760, 49.619309),
                        new Coordinate(10.995384, 49.157142),
                        new Coordinate(10.646196, 49.641926),
                }));
        final var typeRef = new ParameterizedTypeReference<LayerResponse<Layer<Feature<Bezirksteil>>>>() {
        };

        final var bezirksteil = new Bezirksteil();
        bezirksteil.setBezirksteilNummer("12");
        Feature<Bezirksteil> arcgisFeature = new Feature<>();
        ArcgisRings rings = new ArcgisRings();
        rings.setRings(
                List.of(
                        List.of(
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                        )));
        arcgisFeature.setAttributes(bezirksteil);
        arcgisFeature.setGeometry(rings);
        Layer<Feature<Bezirksteil>> arcgisLayer = new Layer<>();
        arcgisLayer.setFeatures(List.of(arcgisFeature));
        arcgisLayer.setId(FeatureServerLayer.BEZIRKSTEILE.getId());
        LayerResponse<Layer<Feature<Bezirksteil>>> arcgisLayerResponse = new LayerResponse<>();
        arcgisLayerResponse.setLayers(List.of(arcgisLayer));

        Mockito.when(
                arcgisRestClient.getFeatureData(
                        FeatureServerLayer.BEZIRKSTEILE,
                        SpatialRelation.INTERSECTS,
                        polygon,
                        typeRef))
                .thenReturn(arcgisLayerResponse);

        final var multiPolygonGeometryModelRequest = new MultiPolygonGeometryModel();
        multiPolygonGeometryModelRequest.setType("MultiPolygon");
        multiPolygonGeometryModelRequest.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926)),
                                        List.of(BigDecimal.valueOf(11.693760), BigDecimal.valueOf(49.619309)),
                                        List.of(BigDecimal.valueOf(10.995384), BigDecimal.valueOf(49.157142)),
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926))))));

        final var result = polygonFeatureService.getBezirksteile(multiPolygonGeometryModelRequest);

        final var bezirksteilModel = new BezirksteilModel();
        bezirksteilModel.setBezirksteilNummer("12");
        final var multiPolygonGeometryModel = new MultiPolygonGeometryModel();
        multiPolygonGeometryModel.setType("MultiPolygon");
        multiPolygonGeometryModel.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                        List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                        List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                                ))));
        final var featureModel = new FeatureModel<BezirksteilModel>();
        featureModel.setProperties(bezirksteilModel);
        featureModel.setGeometry(multiPolygonGeometryModel);
        final var featureCollectionModel = new FeatureCollectionModel<FeatureModel<BezirksteilModel>>();
        featureCollectionModel.setFeatures(List.of(featureModel));

        assertThat(result, is(featureCollectionModel));
    }

    @Test
    void getGrundschulsprengel()
            throws ArcgisNonRequestException, ClientNonRequestException, ClientRequestException, GeometryOperationFailedException,
            FeatureRequestFailedException {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var polygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(10.646196, 49.641926),
                        new Coordinate(11.693760, 49.619309),
                        new Coordinate(10.995384, 49.157142),
                        new Coordinate(10.646196, 49.641926),
                }));
        final var typeRef = new ParameterizedTypeReference<LayerResponse<Layer<Feature<Grundschulsprengel>>>>() {
        };

        final var grundschulsprengel = new Grundschulsprengel();
        grundschulsprengel.setSchulnummer(42L);
        grundschulsprengel.setEbene((long) SchoolType.GRUNDSCHULSPRENGEL.getLevel());
        Feature<Grundschulsprengel> arcgisFeature = new Feature<>();
        ArcgisRings rings = new ArcgisRings();
        rings.setRings(
                List.of(
                        List.of(
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                        )));
        arcgisFeature.setAttributes(grundschulsprengel);
        arcgisFeature.setGeometry(rings);
        Layer<Feature<Grundschulsprengel>> arcgisLayer = new Layer<>();
        arcgisLayer.setFeatures(List.of(arcgisFeature));
        arcgisLayer.setId(FeatureServerLayer.SCHULSPRENGEL.getId());
        LayerResponse<Layer<Feature<Grundschulsprengel>>> arcgisLayerResponse = new LayerResponse<>();
        arcgisLayerResponse.setLayers(List.of(arcgisLayer));

        Mockito.when(
                arcgisRestClient.getFeatureData(
                        FeatureServerLayer.SCHULSPRENGEL,
                        SpatialRelation.INTERSECTS,
                        polygon,
                        typeRef))
                .thenReturn(arcgisLayerResponse);

        final var multiPolygonGeometryModelRequest = new MultiPolygonGeometryModel();
        multiPolygonGeometryModelRequest.setType("MultiPolygon");
        multiPolygonGeometryModelRequest.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926)),
                                        List.of(BigDecimal.valueOf(11.693760), BigDecimal.valueOf(49.619309)),
                                        List.of(BigDecimal.valueOf(10.995384), BigDecimal.valueOf(49.157142)),
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926))))));

        final var result = polygonFeatureService.getGrundschulsprengel(multiPolygonGeometryModelRequest);

        final var grundschulsprengelModel = new GrundschulsprengelModel();
        grundschulsprengelModel.setSchulnummer(42L);
        grundschulsprengelModel.setEbene((long) SchoolType.GRUNDSCHULSPRENGEL.getLevel());

        final var multiPolygonGeometryModel = new MultiPolygonGeometryModel();
        multiPolygonGeometryModel.setType("MultiPolygon");
        multiPolygonGeometryModel.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                        List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                        List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                                ))));
        final var featureModel = new FeatureModel<GrundschulsprengelModel>();
        featureModel.setProperties(grundschulsprengelModel);
        featureModel.setGeometry(multiPolygonGeometryModel);
        final var featureCollectionModel = new FeatureCollectionModel<FeatureModel<GrundschulsprengelModel>>();
        featureCollectionModel.setFeatures(List.of(featureModel));

        assertThat(result, is(featureCollectionModel));
    }

    @Test
    void getMittelschulsprengel()
            throws ArcgisNonRequestException, ClientNonRequestException, ClientRequestException, GeometryOperationFailedException,
            FeatureRequestFailedException {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var polygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(10.646196, 49.641926),
                        new Coordinate(11.693760, 49.619309),
                        new Coordinate(10.995384, 49.157142),
                        new Coordinate(10.646196, 49.641926),
                }));
        final var typeRef = new ParameterizedTypeReference<LayerResponse<Layer<Feature<Mittelschulsprengel>>>>() {
        };

        final var mittelschulsprengel = new Mittelschulsprengel();
        mittelschulsprengel.setSchulnummer(42L);
        mittelschulsprengel.setEbene((long) SchoolType.MITTELSCHULSPRENGEL.getLevel());
        Feature<Mittelschulsprengel> arcgisFeature = new Feature<>();
        ArcgisRings rings = new ArcgisRings();
        rings.setRings(
                List.of(
                        List.of(
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                        )));
        arcgisFeature.setAttributes(mittelschulsprengel);
        arcgisFeature.setGeometry(rings);
        Layer<Feature<Mittelschulsprengel>> arcgisLayer = new Layer<>();
        arcgisLayer.setFeatures(List.of(arcgisFeature));
        arcgisLayer.setId(FeatureServerLayer.SCHULSPRENGEL.getId());
        LayerResponse<Layer<Feature<Mittelschulsprengel>>> arcgisLayerResponse = new LayerResponse<>();
        arcgisLayerResponse.setLayers(List.of(arcgisLayer));

        Mockito.when(
                arcgisRestClient.getFeatureData(
                        FeatureServerLayer.SCHULSPRENGEL,
                        SpatialRelation.INTERSECTS,
                        polygon,
                        typeRef))
                .thenReturn(arcgisLayerResponse);

        final var multiPolygonGeometryModelRequest = new MultiPolygonGeometryModel();
        multiPolygonGeometryModelRequest.setType("MultiPolygon");
        multiPolygonGeometryModelRequest.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926)),
                                        List.of(BigDecimal.valueOf(11.693760), BigDecimal.valueOf(49.619309)),
                                        List.of(BigDecimal.valueOf(10.995384), BigDecimal.valueOf(49.157142)),
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926))))));

        final var result = polygonFeatureService.getMittelschulsprengel(multiPolygonGeometryModelRequest);

        final var mittelschulsprengelModel = new MittelschulsprengelModel();
        mittelschulsprengelModel.setSchulnummer(42L);
        mittelschulsprengelModel.setEbene((long) SchoolType.MITTELSCHULSPRENGEL.getLevel());

        final var multiPolygonGeometryModel = new MultiPolygonGeometryModel();
        multiPolygonGeometryModel.setType("MultiPolygon");
        multiPolygonGeometryModel.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                        List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                        List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                                ))));
        final var featureModel = new FeatureModel<MittelschulsprengelModel>();
        featureModel.setProperties(mittelschulsprengelModel);
        featureModel.setGeometry(multiPolygonGeometryModel);
        final var featureCollectionModel = new FeatureCollectionModel<FeatureModel<MittelschulsprengelModel>>();
        featureCollectionModel.setFeatures(List.of(featureModel));

        assertThat(result, is(featureCollectionModel));
    }

    @Test
    void getKitaplanungsbereiche()
            throws ArcgisNonRequestException, ClientNonRequestException, ClientRequestException, GeometryOperationFailedException,
            FeatureRequestFailedException {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var polygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(10.646196, 49.641926),
                        new Coordinate(11.693760, 49.619309),
                        new Coordinate(10.995384, 49.157142),
                        new Coordinate(10.646196, 49.641926),
                }));
        final var typeRef = new ParameterizedTypeReference<LayerResponse<Layer<Feature<Kitaplanungsbereich>>>>() {
        };

        final var kitaplanungsbereich = new Kitaplanungsbereich();
        kitaplanungsbereich.setKitaPlb(42L);
        Feature<Kitaplanungsbereich> arcgisFeature = new Feature<>();
        ArcgisRings rings = new ArcgisRings();
        rings.setRings(
                List.of(
                        List.of(
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                        )));
        arcgisFeature.setAttributes(kitaplanungsbereich);
        arcgisFeature.setGeometry(rings);
        Layer<Feature<Kitaplanungsbereich>> arcgisLayer = new Layer<>();
        arcgisLayer.setFeatures(List.of(arcgisFeature));
        arcgisLayer.setId(FeatureServerLayer.KITAPLANUNGSBEREICHE.getId());
        LayerResponse<Layer<Feature<Kitaplanungsbereich>>> arcgisLayerResponse = new LayerResponse<>();
        arcgisLayerResponse.setLayers(List.of(arcgisLayer));

        Mockito.when(
                arcgisRestClient.getFeatureData(
                        FeatureServerLayer.KITAPLANUNGSBEREICHE,
                        SpatialRelation.INTERSECTS,
                        polygon,
                        typeRef))
                .thenReturn(arcgisLayerResponse);

        final var multiPolygonGeometryModelRequest = new MultiPolygonGeometryModel();
        multiPolygonGeometryModelRequest.setType("MultiPolygon");
        multiPolygonGeometryModelRequest.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926)),
                                        List.of(BigDecimal.valueOf(11.693760), BigDecimal.valueOf(49.619309)),
                                        List.of(BigDecimal.valueOf(10.995384), BigDecimal.valueOf(49.157142)),
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926))))));

        final var result = polygonFeatureService.getKitaplanungsbereiche(multiPolygonGeometryModelRequest);

        final var kitaplanungsbereichModel = new KitaplanungsbereichModel();
        kitaplanungsbereichModel.setKitaPlb(42L);
        final var multiPolygonGeometryModel = new MultiPolygonGeometryModel();
        multiPolygonGeometryModel.setType("MultiPolygon");
        multiPolygonGeometryModel.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                        List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                        List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                                ))));
        final var featureModel = new FeatureModel<KitaplanungsbereichModel>();
        featureModel.setProperties(kitaplanungsbereichModel);
        featureModel.setGeometry(multiPolygonGeometryModel);
        final var featureCollectionModel = new FeatureCollectionModel<FeatureModel<KitaplanungsbereichModel>>();
        featureCollectionModel.setFeatures(List.of(featureModel));

        assertThat(result, is(featureCollectionModel));
    }

    @Test
    void getViertel()
            throws ArcgisNonRequestException, ClientNonRequestException, ClientRequestException, GeometryOperationFailedException,
            FeatureRequestFailedException {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var polygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(10.646196, 49.641926),
                        new Coordinate(11.693760, 49.619309),
                        new Coordinate(10.995384, 49.157142),
                        new Coordinate(10.646196, 49.641926),
                }));
        final var typeRef = new ParameterizedTypeReference<LayerResponse<Layer<Feature<Viertel>>>>() {
        };

        final var viertel = new Viertel();
        viertel.setViertelNummer("4210");
        Feature<Viertel> arcgisFeature = new Feature<>();
        ArcgisRings rings = new ArcgisRings();
        rings.setRings(
                List.of(
                        List.of(
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                        )));
        arcgisFeature.setAttributes(viertel);
        arcgisFeature.setGeometry(rings);
        Layer<Feature<Viertel>> arcgisLayer = new Layer<>();
        arcgisLayer.setFeatures(List.of(arcgisFeature));
        arcgisLayer.setId(FeatureServerLayer.VIERTEL.getId());
        LayerResponse<Layer<Feature<Viertel>>> arcgisLayerResponse = new LayerResponse<>();
        arcgisLayerResponse.setLayers(List.of(arcgisLayer));

        Mockito.when(
                arcgisRestClient.getFeatureData(FeatureServerLayer.VIERTEL, SpatialRelation.INTERSECTS, polygon, typeRef)).thenReturn(arcgisLayerResponse);

        final var multiPolygonGeometryModelRequest = new MultiPolygonGeometryModel();
        multiPolygonGeometryModelRequest.setType("MultiPolygon");
        multiPolygonGeometryModelRequest.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926)),
                                        List.of(BigDecimal.valueOf(11.693760), BigDecimal.valueOf(49.619309)),
                                        List.of(BigDecimal.valueOf(10.995384), BigDecimal.valueOf(49.157142)),
                                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926))))));

        final var result = polygonFeatureService.getViertel(multiPolygonGeometryModelRequest);

        final var viertelModel = new ViertelModel();
        viertelModel.setViertelNummer("4210");
        final var multiPolygonGeometryModel = new MultiPolygonGeometryModel();
        multiPolygonGeometryModel.setType("MultiPolygon");
        multiPolygonGeometryModel.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                        List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                        List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                                ))));
        final var featureModel = new FeatureModel<ViertelModel>();
        featureModel.setProperties(viertelModel);
        featureModel.setGeometry(multiPolygonGeometryModel);
        final var featureCollectionModel = new FeatureCollectionModel<FeatureModel<ViertelModel>>();
        featureCollectionModel.setFeatures(List.of(featureModel));

        assertThat(result, is(featureCollectionModel));
    }

    @Test
    void extractFeature()
            throws FeatureRequestFailedException, ArcgisNonRequestException, ClientNonRequestException, ClientRequestException {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var polygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(10.646196, 49.641926),
                        new Coordinate(11.693760, 49.619309),
                        new Coordinate(10.995384, 49.157142),
                        new Coordinate(10.646196, 49.641926),
                }));
        final var typeRef = new ParameterizedTypeReference<LayerResponse<Layer<Feature<Stadtbezirk>>>>() {
        };

        final var stadtbezirk = new Stadtbezirk();
        stadtbezirk.setName("NAME");
        Feature<Stadtbezirk> arcgisFeature = new Feature<>();
        ArcgisRings rings = new ArcgisRings();
        rings.setRings(
                List.of(
                        List.of(
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                        )));
        arcgisFeature.setAttributes(stadtbezirk);
        arcgisFeature.setGeometry(rings);
        Layer<Feature<Stadtbezirk>> arcgisLayer = new Layer<>();
        arcgisLayer.setFeatures(List.of(arcgisFeature));
        arcgisLayer.setId(FeatureServerLayer.STADTBEZIRKE.getId());
        LayerResponse<Layer<Feature<Stadtbezirk>>> arcgisLayerResponse = new LayerResponse<>();
        arcgisLayerResponse.setLayers(List.of(arcgisLayer));

        Mockito.when(
                arcgisRestClient.getFeatureData(
                        FeatureServerLayer.STADTBEZIRKE,
                        SpatialRelation.INTERSECTS,
                        polygon,
                        typeRef))
                .thenReturn(arcgisLayerResponse);

        final var result = polygonFeatureService.extractFeature(
                FeatureServerLayer.STADTBEZIRKE,
                List.of(polygon),
                typeRef);

        final var expected = Set.of(arcgisFeature);

        assertThat(result, is(expected));
        Mockito.verify(this.arcgisRestClient, Mockito.times(1)).getFeatureData(
                FeatureServerLayer.STADTBEZIRKE,
                SpatialRelation.INTERSECTS,
                polygon,
                typeRef);
        Mockito.reset(arcgisRestClient);

        // --

        Mockito.doThrow(new ArcgisNonRequestException("outermessage"))
                .when(this.arcgisRestClient)
                .getFeatureData(FeatureServerLayer.STADTBEZIRKE, SpatialRelation.INTERSECTS, polygon, typeRef);

        Assertions.assertThrows(FeatureRequestFailedException.class, () -> {
            polygonFeatureService.extractFeature(FeatureServerLayer.STADTBEZIRKE, List.of(polygon), typeRef);
        });
        Mockito.reset(arcgisRestClient);

        // --

        Mockito.doThrow(new ClientRequestException("outermessage"))
                .when(this.arcgisRestClient)
                .getFeatureData(FeatureServerLayer.STADTBEZIRKE, SpatialRelation.INTERSECTS, polygon, typeRef);

        Assertions.assertThrows(FeatureRequestFailedException.class, () -> {
            polygonFeatureService.extractFeature(FeatureServerLayer.STADTBEZIRKE, List.of(polygon), typeRef);
        });
        Mockito.reset(arcgisRestClient);

        // --

        Mockito.doThrow(new ClientNonRequestException("outermessage"))
                .when(this.arcgisRestClient)
                .getFeatureData(FeatureServerLayer.STADTBEZIRKE, SpatialRelation.INTERSECTS, polygon, typeRef);

        Assertions.assertThrows(FeatureRequestFailedException.class, () -> {
            polygonFeatureService.extractFeature(FeatureServerLayer.STADTBEZIRKE, List.of(polygon), typeRef);
        });
    }
}
