package de.muenchen.isi.geodataeai.domain.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import de.muenchen.isi.geodataeai.domain.exception.GeometryOperationFailedException;
import de.muenchen.isi.geodataeai.domain.model.geometry.GeometryModel;
import de.muenchen.isi.geodataeai.domain.model.geometry.MultiPolygonGeometryModel;
import de.muenchen.isi.geodataeai.domain.model.geometry.PointGeometryModel;
import de.muenchen.isi.geodataeai.infrastructure.entity.geometry.ArcgisPoint;
import de.muenchen.isi.geodataeai.infrastructure.entity.geometry.ArcgisRings;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.geotools.geometry.jts.JTSFactoryFinder;
import org.geotools.measure.Measure;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.LinearRing;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.geom.impl.CoordinateArraySequenceFactory;
import si.uom.SI;

class GeometryOperationServiceTest {

    private final GeometryOperationService geometryOperationService = new GeometryOperationService();

    @Test
    void unify() throws GeometryOperationFailedException {
        //48.11000528512523,11.5404768497824
        //48.110148558353664,11.54322343181365
        //48.10668123409517,11.543523839223319
        //48.10648063793053,11.54090600322478
        final var polygon1 = List.of(
                List.of(
                        List.of(BigDecimal.valueOf(11.5404768497824), BigDecimal.valueOf(48.11000528512523)),
                        List.of(BigDecimal.valueOf(11.54322343181365), BigDecimal.valueOf(48.110148558353664)),
                        List.of(BigDecimal.valueOf(11.543523839223319), BigDecimal.valueOf(48.10668123409517)),
                        List.of(BigDecimal.valueOf(11.54090600322478), BigDecimal.valueOf(48.10648063793053)),
                        List.of(BigDecimal.valueOf(11.5404768497824), BigDecimal.valueOf(48.11000528512523))));

        //48.1087829540443,11.53862960809315
        //48.109098162116645,11.544401721893198
        //48.10826715484671,11.544466094909556
        //48.10829581049348,11.53858669274891
        final var polygon2 = List.of(
                List.of(
                        List.of(BigDecimal.valueOf(11.53862960809315), BigDecimal.valueOf(48.1087829540443)),
                        List.of(BigDecimal.valueOf(11.544401721893198), BigDecimal.valueOf(48.109098162116645)),
                        List.of(BigDecimal.valueOf(11.544466094909556), BigDecimal.valueOf(48.10826715484671)),
                        List.of(BigDecimal.valueOf(11.53858669274891), BigDecimal.valueOf(48.10829581049348)),
                        List.of(BigDecimal.valueOf(11.53862960809315), BigDecimal.valueOf(48.1087829540443))));

        final List<List<List<List<BigDecimal>>>> multiPolygon = new ArrayList<>();
        multiPolygon.add(polygon1);
        multiPolygon.add(polygon2);
        final MultiPolygonGeometryModel multiPolygonGeometryModel = new MultiPolygonGeometryModel();
        multiPolygonGeometryModel.setType("MultiPolygon");
        multiPolygonGeometryModel.setCoordinates(multiPolygon);

        final var result = this.geometryOperationService.unify(multiPolygonGeometryModel);

        final var expectedMultiPolygon = List.of(
                List.of(
                        List.of(
                                // 48.10889123701095, 11.540612493878621
                                // 48.1087829540443, 11.53862960809315
                                // 48.10829581049348, 11.53858669274891
                                // 48.10828557751127, 11.540686237673345
                                // 48.10648063793053, 11.54090600322478
                                // 48.10668123409517, 11.543523839223319
                                // 48.10827241922566, 11.543385979661386
                                // 48.10826715484671, 11.544466094909556
                                // 48.109098162116645, 11.544401721893198
                                // 48.10903906645363, 11.543319557691385
                                // 48.110148558353664, 11.54322343181365
                                // 48.11000528512523, 11.5404768497824
                                List.of(BigDecimal.valueOf(11.5404768497824), BigDecimal.valueOf(48.11000528512523)),
                                List.of(BigDecimal.valueOf(11.54322343181365), BigDecimal.valueOf(48.110148558353664)),
                                List.of(BigDecimal.valueOf(11.543319557691385), BigDecimal.valueOf(48.10903906645363)),
                                List.of(BigDecimal.valueOf(11.544401721893198), BigDecimal.valueOf(48.109098162116645)),
                                List.of(BigDecimal.valueOf(11.544466094909556), BigDecimal.valueOf(48.10826715484671)),
                                List.of(BigDecimal.valueOf(11.543385979661386), BigDecimal.valueOf(48.10827241922566)),
                                List.of(BigDecimal.valueOf(11.543523839223319), BigDecimal.valueOf(48.10668123409517)),
                                List.of(BigDecimal.valueOf(11.54090600322478), BigDecimal.valueOf(48.10648063793053)),
                                List.of(BigDecimal.valueOf(11.540686237673345), BigDecimal.valueOf(48.10828557751127)),
                                List.of(BigDecimal.valueOf(11.53858669274891), BigDecimal.valueOf(48.10829581049348)),
                                List.of(BigDecimal.valueOf(11.53862960809315), BigDecimal.valueOf(48.1087829540443)),
                                List.of(BigDecimal.valueOf(11.540612493878621), BigDecimal.valueOf(48.10889123701095)),
                                List.of(BigDecimal.valueOf(11.5404768497824), BigDecimal.valueOf(48.11000528512523)))));

        final MultiPolygonGeometryModel expectedMultiPolygonGeometryModel = new MultiPolygonGeometryModel();
        expectedMultiPolygonGeometryModel.setType("MultiPolygon");
        expectedMultiPolygonGeometryModel.setCoordinates(expectedMultiPolygon);

        assertThat(result, is(expectedMultiPolygonGeometryModel));
    }

    @Test
    void calculateMultiPolygonArea() throws GeometryOperationFailedException {
        // https://www.daftlogic.com/projects-google-maps-area-calculator-tool.htm#
        //77846.92 m² | 0.08 km² | 19.24 acres | 7.78 hectares | 837937.32 feet² | 0.03 square miles | 0.02 square nautical miles
        //48.11000528512523,11.5404768497824
        //48.110148558353664,11.54322343181365
        //48.10668123409517,11.543523839223319
        //48.10648063793053,11.54090600322478

        final var coordinates = List.of(
                List.of(
                        List.of(
                                List.of(BigDecimal.valueOf(48.11000528512523), BigDecimal.valueOf(11.5404768497824)),
                                List.of(BigDecimal.valueOf(48.110148558353664), BigDecimal.valueOf(11.54322343181365)),
                                List.of(BigDecimal.valueOf(48.10668123409517), BigDecimal.valueOf(11.543523839223319)),
                                List.of(BigDecimal.valueOf(48.10648063793053), BigDecimal.valueOf(11.54090600322478)),
                                List.of(BigDecimal.valueOf(48.11000528512523), BigDecimal.valueOf(11.5404768497824)))));

        final var multiPolygonGeometry = new MultiPolygonGeometryModel();
        multiPolygonGeometry.setType("MultiPolygon");
        multiPolygonGeometry.setCoordinates(coordinates);

        final var measure = this.geometryOperationService.calculateMultiPolygonArea(multiPolygonGeometry);
        final var expected = new Measure(78108.25392572615, SI.SQUARE_METRE);
        assertThat(measure, is(expected));
    }

    @Test
    void ringsToUnifiedMultipolygonGeometry() throws GeometryOperationFailedException {
        final var rings = List.of(
                // Outer Polygon -> Clock Wise
                List.of(
                        List.of(BigDecimal.valueOf(7.141113), BigDecimal.valueOf(50.937662)), // Köln
                        List.of(BigDecimal.valueOf(13.689957), BigDecimal.valueOf(50.953180)), // Dresden
                        List.of(BigDecimal.valueOf(15.236460), BigDecimal.valueOf(47.166554)), // Graz
                        List.of(BigDecimal.valueOf(7.234987), BigDecimal.valueOf(46.891562)), // Bern
                        List.of(BigDecimal.valueOf(7.141113), BigDecimal.valueOf(50.937662)) // Köln
                ),
                // Mini Hole Outer Polygon -> Counter Clock Wise
                List.of(
                        List.of(BigDecimal.valueOf(13.123630), BigDecimal.valueOf(50.938756)), //
                        List.of(BigDecimal.valueOf(13.170224), BigDecimal.valueOf(50.876023)), //
                        List.of(BigDecimal.valueOf(13.229412), BigDecimal.valueOf(50.918119)), //
                        List.of(BigDecimal.valueOf(13.123630), BigDecimal.valueOf(50.938756)) //
                ),
                // Inner Polygon -> Clock Wise
                List.of(
                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926)), //
                        List.of(BigDecimal.valueOf(11.693760), BigDecimal.valueOf(49.619309)), //
                        List.of(BigDecimal.valueOf(10.995384), BigDecimal.valueOf(49.157142)), //
                        List.of(BigDecimal.valueOf(10.646196), BigDecimal.valueOf(49.641926)) //
                ),
                // Hole Inner Polygon -> Counter Clock Wise
                List.of(
                        List.of(BigDecimal.valueOf(11.047947), BigDecimal.valueOf(49.463455)), //
                        List.of(BigDecimal.valueOf(11.078777), BigDecimal.valueOf(49.428879)), //
                        List.of(BigDecimal.valueOf(11.102284), BigDecimal.valueOf(49.465209)), //
                        List.of(BigDecimal.valueOf(11.047947), BigDecimal.valueOf(49.463455)) //
                ),
                // Inner Inner Polygon -> Clock Wise
                List.of(
                        List.of(BigDecimal.valueOf(11.069689), BigDecimal.valueOf(49.452338)), //
                        List.of(BigDecimal.valueOf(11.081406), BigDecimal.valueOf(49.452293)), //
                        List.of(BigDecimal.valueOf(11.076365), BigDecimal.valueOf(49.448086)), //
                        List.of(BigDecimal.valueOf(11.069689), BigDecimal.valueOf(49.452338)) //
                ),
                // Other external Polygon -> Clock Wise
                List.of(
                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                        List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                        List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                ),
                // Big Hole Outer Polygon -> Counter Clock Wise
                List.of(
                        List.of(BigDecimal.valueOf(7.980725), BigDecimal.valueOf(50.515826)), //
                        List.of(BigDecimal.valueOf(8.306634), BigDecimal.valueOf(48.157662)), //
                        List.of(BigDecimal.valueOf(14.219555), BigDecimal.valueOf(48.079957)), //
                        List.of(BigDecimal.valueOf(12.857721), BigDecimal.valueOf(50.589781)), //
                        List.of(BigDecimal.valueOf(7.980725), BigDecimal.valueOf(50.515826)) //
                ));

        final var arcgisRings = new ArcgisRings();
        arcgisRings.setRings(rings);

        final var resultMultipolygonGeomtryModel = this.geometryOperationService.ringsToUnifiedMultipolygonGeometry(
                arcgisRings);
        final var resultMultiPolygon = this.geometryOperationService.createMultiPolygon(resultMultipolygonGeomtryModel);

        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var outerPolygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(7.141113, 50.937662),
                        new Coordinate(13.689957, 50.953180),
                        new Coordinate(15.236460, 47.166554),
                        new Coordinate(7.234987, 46.891562),
                        new Coordinate(7.141113, 50.937662),
                }),
                new LinearRing[] {
                        geometryFactory.createLinearRing(new Coordinate[] {
                                new Coordinate(13.123630, 50.938756),
                                new Coordinate(13.170224, 50.876023),
                                new Coordinate(13.229412, 50.918119),
                                new Coordinate(13.123630, 50.938756),
                        }),
                        geometryFactory.createLinearRing(new Coordinate[] {
                                new Coordinate(7.980725, 50.515826),
                                new Coordinate(8.306634, 48.157662),
                                new Coordinate(14.219555, 48.079957),
                                new Coordinate(12.857721, 50.589781),
                                new Coordinate(7.980725, 50.515826),
                        }),
                });

        final var innerPolygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(10.646196, 49.641926),
                        new Coordinate(11.693760, 49.619309),
                        new Coordinate(10.995384, 49.157142),
                        new Coordinate(10.646196, 49.641926),
                }),
                new LinearRing[] {
                        geometryFactory.createLinearRing(new Coordinate[] {
                                new Coordinate(11.047947, 49.463455),
                                new Coordinate(11.078777, 49.428879),
                                new Coordinate(11.102284, 49.465209),
                                new Coordinate(11.047947, 49.463455),
                        }),
                });

        final var innerInnerPolygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(11.069689, 49.452338),
                        new Coordinate(11.081406, 49.452293),
                        new Coordinate(11.076365, 49.448086),
                        new Coordinate(11.069689, 49.452338),
                }));

        final var externalPolygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(8.700144, 57.872815),
                        new Coordinate(11.493650, 57.854240),
                        new Coordinate(9.677872, 55.336981),
                        new Coordinate(8.700144, 57.872815),
                }));

        final var expected = geometryFactory.createMultiPolygon(new Polygon[] {
                outerPolygon,
                innerPolygon,
                innerInnerPolygon,
                externalPolygon,
        });

        assertThat(resultMultiPolygon, is(expected));
    }

    @Test
    void createMultiPolygon() throws GeometryOperationFailedException {
        final var polygon = List.of(
                List.of(
                        List.of(
                                List.of(BigDecimal.valueOf(11.5404768497824), BigDecimal.valueOf(48.11000528512523)),
                                List.of(BigDecimal.valueOf(11.54322343181365), BigDecimal.valueOf(48.110148558353664)),
                                List.of(BigDecimal.valueOf(11.543523839223319), BigDecimal.valueOf(48.10668123409517)),
                                List.of(BigDecimal.valueOf(11.54090600322478), BigDecimal.valueOf(48.10648063793053)),
                                List.of(BigDecimal.valueOf(11.5404768497824), BigDecimal.valueOf(48.11000528512523)))));
        final MultiPolygonGeometryModel multiPolygonGeometryModel = new MultiPolygonGeometryModel();
        multiPolygonGeometryModel.setType("MultiPolygon");
        multiPolygonGeometryModel.setCoordinates(polygon);

        final var result = this.geometryOperationService.createMultiPolygon(multiPolygonGeometryModel);

        final var coordiantes = polygon
                .get(0)
                .get(0)
                .stream()
                .map(this.geometryOperationService::createCoordinate)
                .collect(Collectors.toList())
                .toArray(new Coordinate[polygon.size()]);
        final var coordinateSequence = JTSFactoryFinder.getGeometryFactory()
                .getCoordinateSequenceFactory()
                .create(coordiantes);
        final var linearRing = new LinearRing(coordinateSequence, JTSFactoryFinder.getGeometryFactory());
        final var expectedPolygon = new Polygon(linearRing, null, JTSFactoryFinder.getGeometryFactory());
        final var expected = new MultiPolygon(new Polygon[] { expectedPolygon }, JTSFactoryFinder.getGeometryFactory());

        assertThat(result, is(expected));
    }

    @Test
    void createPoint() {
        final PointGeometryModel pointGeometry = new PointGeometryModel();
        pointGeometry.setType("Point");
        pointGeometry.setCoordinates(
                List.of(BigDecimal.valueOf(11.543319557691385), BigDecimal.valueOf(48.10903906645363)));

        final Point point = this.geometryOperationService.createPoint(pointGeometry);

        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final Point expected = geometryFactory.createPoint(new Coordinate(11.543319557691385, 48.10903906645363));

        assertThat(point, is(expected));
    }

    @Test
    void createGeometryModel() throws GeometryOperationFailedException {
        final var arcgisPoint = new ArcgisPoint();
        arcgisPoint.setX(BigDecimal.valueOf(11.543319557691385));
        arcgisPoint.setY(BigDecimal.valueOf(48.10903906645363));

        GeometryModel result = this.geometryOperationService.createGeometryModel(arcgisPoint);

        final PointGeometryModel expected1 = new PointGeometryModel();
        expected1.setType("Point");
        expected1.setCoordinates(
                List.of(BigDecimal.valueOf(11.543319557691385), BigDecimal.valueOf(48.10903906645363)));

        assertThat(result, is(expected1));

        // ---

        final var arcgisRings = new ArcgisRings();

        final var rings = List.of(
                List.of(
                        List.of(BigDecimal.valueOf(7.141113), BigDecimal.valueOf(50.937662)), // Köln
                        List.of(BigDecimal.valueOf(13.689957), BigDecimal.valueOf(50.953180)), // Dresden
                        List.of(BigDecimal.valueOf(15.236460), BigDecimal.valueOf(47.166554)), // Graz
                        List.of(BigDecimal.valueOf(7.234987), BigDecimal.valueOf(46.891562)), // Bern
                        List.of(BigDecimal.valueOf(7.141113), BigDecimal.valueOf(50.937662)) // Köln
                ));

        arcgisRings.setRings(rings);

        result = this.geometryOperationService.createGeometryModel(arcgisRings);

        final MultiPolygonGeometryModel expected2 = new MultiPolygonGeometryModel();
        expected2.setType("MultiPolygon");
        expected2.setCoordinates(List.of(rings));

        assertThat(result, is(expected2));
    }

    @Test
    void createPointGeometryModel() throws GeometryOperationFailedException {
        final var arcgisPoint = new ArcgisPoint();
        arcgisPoint.setX(BigDecimal.valueOf(11.543319557691385));
        arcgisPoint.setY(BigDecimal.valueOf(48.10903906645363));

        PointGeometryModel result = this.geometryOperationService.createPointGeometryModel(arcgisPoint);

        final PointGeometryModel expected1 = new PointGeometryModel();
        expected1.setType("Point");
        expected1.setCoordinates(
                List.of(BigDecimal.valueOf(11.543319557691385), BigDecimal.valueOf(48.10903906645363)));

        assertThat(result, is(expected1));
    }

    @Test
    void createLinearRing() {
        final var ring = List.of(
                List.of(BigDecimal.valueOf(7.141113), BigDecimal.valueOf(50.937662)), // Köln
                List.of(BigDecimal.valueOf(13.689957), BigDecimal.valueOf(50.953180)), // Dresden
                List.of(BigDecimal.valueOf(15.236460), BigDecimal.valueOf(47.166554)), // Graz
                List.of(BigDecimal.valueOf(7.234987), BigDecimal.valueOf(46.891562)), // Bern
                List.of(BigDecimal.valueOf(7.141113), BigDecimal.valueOf(50.937662)) // Köln
        );

        final LinearRing result = this.geometryOperationService.createLinearRing(ring);

        final LinearRing expected = new LinearRing(
                CoordinateArraySequenceFactory.instance().create(new Coordinate[] {
                        new Coordinate(7.141113, 50.937662),
                        new Coordinate(13.689957, 50.953180),
                        new Coordinate(15.236460, 47.166554),
                        new Coordinate(7.234987, 46.891562),
                        new Coordinate(7.141113, 50.937662),
                }),
                JTSFactoryFinder.getGeometryFactory());

        assertThat(result, is(expected));
    }

    @Test
    void createCoordinate() {
        final var result = this.geometryOperationService.createCoordinate(
                List.of(BigDecimal.valueOf(11.543319557691385), BigDecimal.valueOf(48.10903906645363)));

        final var expected = new Coordinate(11.543319557691385, 48.10903906645363);

        assertThat(expected, is(result));

        Assertions.assertThrows(GeometryOperationFailedException.class, () -> {
            this.geometryOperationService.createCoordinate(new ArrayList<>());
        });
    }

    @Test
    void createMultiPolygonGeometryModel() throws GeometryOperationFailedException {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var polygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(8.700144, 57.872815),
                        new Coordinate(11.493650, 57.854240),
                        new Coordinate(9.677872, 55.336981),
                        new Coordinate(8.700144, 57.872815),
                }));

        final var multiPolygon = geometryFactory.createMultiPolygon(new Polygon[] { polygon });

        final MultiPolygonGeometryModel result = this.geometryOperationService.createMultiPolygonGeometryModel(
                multiPolygon);

        final MultiPolygonGeometryModel expected = new MultiPolygonGeometryModel();
        expected.setType("MultiPolygon");
        expected.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                        List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                        List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                                ))));

        assertThat(result, is(expected));
    }

    @Test
    void getPolygonsFromMultiPolygonGeometryModel() throws GeometryOperationFailedException {
        final MultiPolygonGeometryModel multiPolygonGeometryModel1 = new MultiPolygonGeometryModel();
        multiPolygonGeometryModel1.setType("MultiPolygon");
        multiPolygonGeometryModel1.setCoordinates(
                List.of(
                        List.of(
                                List.of(
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)), //
                                        List.of(BigDecimal.valueOf(11.493650), BigDecimal.valueOf(57.854240)), //
                                        List.of(BigDecimal.valueOf(9.677872), BigDecimal.valueOf(55.336981)), //
                                        List.of(BigDecimal.valueOf(8.700144), BigDecimal.valueOf(57.872815)) //
                                ))));

        List<Polygon> result = this.geometryOperationService.getPolygonsFromMultiPolygonGeometryModel(
                multiPolygonGeometryModel1);

        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var polygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(8.700144, 57.872815),
                        new Coordinate(11.493650, 57.854240),
                        new Coordinate(9.677872, 55.336981),
                        new Coordinate(8.700144, 57.872815),
                }));
        List<Polygon> expected = List.of(polygon);

        assertThat(result, is(expected));

        final MultiPolygonGeometryModel multiPolygonGeometryModel2 = new MultiPolygonGeometryModel();
        multiPolygonGeometryModel2.setType("MultiPolygon");
        multiPolygonGeometryModel2.setCoordinates(List.of(List.of(List.of(List.of()))));

        Assertions.assertThrows(GeometryOperationFailedException.class, () -> {
            this.geometryOperationService.getPolygonsFromMultiPolygonGeometryModel(multiPolygonGeometryModel2);
        });
    }

    @Test
    void getPolygonsFromMultipolygon() {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var polygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(8.700144, 57.872815),
                        new Coordinate(11.493650, 57.854240),
                        new Coordinate(9.677872, 55.336981),
                        new Coordinate(8.700144, 57.872815),
                }));
        final var multipolygon = geometryFactory.createMultiPolygon(new Polygon[] { polygon });

        final var result = this.geometryOperationService.getPolygonsFromMultipolygon(multipolygon);

        assertThat(result, is(List.of(polygon)));
    }

    @Test
    void getHoles() {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var polygon = geometryFactory.createPolygon(
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(7.141113, 50.937662),
                        new Coordinate(13.689957, 50.953180),
                        new Coordinate(15.236460, 47.166554),
                        new Coordinate(7.234987, 46.891562),
                        new Coordinate(7.141113, 50.937662),
                }),
                new LinearRing[] {
                        geometryFactory.createLinearRing(new Coordinate[] {
                                new Coordinate(13.123630, 50.938756),
                                new Coordinate(13.170224, 50.876023),
                                new Coordinate(13.229412, 50.918119),
                                new Coordinate(13.123630, 50.938756),
                        }),
                        geometryFactory.createLinearRing(new Coordinate[] {
                                new Coordinate(7.980725, 50.515826),
                                new Coordinate(8.306634, 48.157662),
                                new Coordinate(14.219555, 48.079957),
                                new Coordinate(12.857721, 50.589781),
                                new Coordinate(7.980725, 50.515826),
                        }),
                });

        final LinearRing[] result = this.geometryOperationService.getHoles(polygon);

        final LinearRing[] expected = new LinearRing[] {
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(13.123630, 50.938756),
                        new Coordinate(13.170224, 50.876023),
                        new Coordinate(13.229412, 50.918119),
                        new Coordinate(13.123630, 50.938756),
                }),
                geometryFactory.createLinearRing(new Coordinate[] {
                        new Coordinate(7.980725, 50.515826),
                        new Coordinate(8.306634, 48.157662),
                        new Coordinate(14.219555, 48.079957),
                        new Coordinate(12.857721, 50.589781),
                        new Coordinate(7.980725, 50.515826),
                }),
        };

        assertThat(result, is(expected));
    }
}
