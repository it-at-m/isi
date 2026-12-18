package de.muenchen.isi.geodataeai.domain.service;

import de.muenchen.isi.geodataeai.domain.exception.GeometryOperationFailedException;
import de.muenchen.isi.geodataeai.domain.model.geometry.GeometryModel;
import de.muenchen.isi.geodataeai.domain.model.geometry.MultiPolygonGeometryModel;
import de.muenchen.isi.geodataeai.domain.model.geometry.PointGeometryModel;
import de.muenchen.isi.geodataeai.infrastructure.entity.geometry.ArcgisGeometry;
import de.muenchen.isi.geodataeai.infrastructure.entity.geometry.ArcgisPoint;
import de.muenchen.isi.geodataeai.infrastructure.entity.geometry.ArcgisRings;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.api.referencing.operation.MathTransform;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geojson.geom.GeometryJSON;
import org.geotools.geometry.jts.JTS;
import org.geotools.geometry.jts.JTSFactoryFinder;
import org.geotools.geometry.jts.coordinatesequence.CoordinateSequences;
import org.geotools.measure.Measure;
import org.geotools.referencing.CRS;
import org.geotools.referencing.crs.DefaultGeographicCRS;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.LinearRing;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.springframework.stereotype.Service;
import si.uom.SI;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectWriter;
import tools.jackson.databind.json.JsonMapper;

@Service
@Slf4j
public class GeometryOperationService {

    private static final int NUMBER_GEO_JSON_DECIMALS = 25;

    /**
     * Vereinigt die im Multipolygon gegebenen Polygone und gibt die Vereinigungsmenge wiederum als
     * Multipolygon zurück.
     *
     * @param multiPolygonGeometry welches vereinigt werden soll
     * @return die Vereinigungsmenge des im Parameter gegebenen Multipolygons
     * @throws GeometryOperationFailedException
     */
    public MultiPolygonGeometryModel unify(final MultiPolygonGeometryModel multiPolygonGeometry)
            throws GeometryOperationFailedException {
        final MultiPolygon multiPolygon = this.createMultiPolygon(multiPolygonGeometry);
        final Geometry unifiedGeometry = multiPolygon.union();

        final MultiPolygonGeometryModel unifiedMultiPolygonGeometry;
        if (unifiedGeometry.getClass().equals(Polygon.class)) {
            final MultiPolygon unifiedMultipolygon = new MultiPolygon(
                    new Polygon[] { (Polygon) unifiedGeometry },
                    JTSFactoryFinder.getGeometryFactory());
            unifiedMultiPolygonGeometry = this.createMultiPolygonGeometryModel(unifiedMultipolygon);
        } else if (unifiedGeometry.getClass().equals(MultiPolygon.class)) {
            unifiedMultiPolygonGeometry = this.createMultiPolygonGeometryModel((MultiPolygon) unifiedGeometry);
        } else {
            final var message = "Das Resultat der Polygonvereinigung ist kein einzelnes Polygon oder MultiPolygon.";
            log.error(message);
            throw new GeometryOperationFailedException(message);
        }
        return unifiedMultiPolygonGeometry;
    }

    /**
     * Ermittelt die Fläche des Polygons in der Einheit {@link SI#SQUARE_METRE}.
     * <p>
     * Da es sich bei den in der EAI verwendeten Polygon-Koordinaten im Format WGS84 um "nicht
     * projizierte" Koordinaten handelt,
     * wird in dieser Methode das Polygon auf eine Rektangularprojektion transformiert.
     * Das transformierte Polygon wird zur Flächenberechnung verwendet.
     *
     * @param multiPolygonGeometry welche das Polygon definieren in WGS84-Koordinaten.
     * @return {@link Measure} für die berechnete Polygonfläche.
     * @throws GeometryOperationFailedException falls die Berechnung nicht durchgeführt werden kann.
     */
    public Measure calculateMultiPolygonArea(final MultiPolygonGeometryModel multiPolygonGeometry)
            throws GeometryOperationFailedException {
        final var multipolygon = this.createMultiPolygon(multiPolygonGeometry);
        final var centroid = multipolygon.getCentroid();
        // Equirectangular (AUTO:42004) da Koordinate in WGS84
        // https://docs.geoserver.org/latest/en/user/services/wms/nonstandardautonamespace.html
        final var code = "AUTO:42004,1," + centroid.getY() + "," + centroid.getX();
        try {
            final CoordinateReferenceSystem coordinateReferenceSystem = CRS.decode(code);
            final MathTransform transform = CRS.findMathTransform(
                    DefaultGeographicCRS.WGS84,
                    coordinateReferenceSystem);
            final MultiPolygon projectedMultiPolygon = (MultiPolygon) JTS.transform(multipolygon, transform);
            return new Measure(projectedMultiPolygon.getArea(), SI.SQUARE_METRE);
        } catch (final FactoryException | TransformException exception) {
            final var message = "Die Flächenberechnung ist fehlgeschlagen.";
            log.error(message);
            throw new GeometryOperationFailedException(message, exception);
        }
    }

    /**
     * Die Methode erstellt aus den im Parameter gegebenen linearen Ringen ein Multipolygon.
     * Äußere Ringe bzw. die Hüllen eines Polygons sind im Uhrzeigersinn orientiert,
     * während Löcher gegen den Uhrzeigersinn orientiert sind.
     *
     * Jeder linearer Ring wird als eine Reihe von Punkten dargestellt.
     * Der erste Punkt eines jeden Rings ist immer derselbe wie der letzte Punkt.
     * Jeder Punkt in einem Ring wird als Zahlenfeld dargestellt.
     *
     * @param rings zur Erstellung des Multipolygons
     * @return das Multipolygon aus den linearen Ringen
     * @throws GeometryOperationFailedException
     */
    public MultiPolygonGeometryModel ringsToUnifiedMultipolygonGeometry(final ArcgisRings rings)
            throws GeometryOperationFailedException {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final List<Polygon> polygons = new ArrayList<>();
        final List<LinearRing> holes = new ArrayList<>();

        // Ermitteln der Polygone und der Polygonlöcher.
        rings.getRings().forEach(ring -> {
            final var linearRing = createLinearRing(ring);
            /*
             * CCW (Couter Clock Wise):
             * Wenn das innere der Kurve links und das Kurvenäußere rechts ist.
             * Die Koordinaten des linearen Rings sind somit der Reihe nach gegen den Uhrzeigersinn angeordnet.
             *
             * CW (Clock Wise):
             * Wenn das innere der Kurve rechts und das Kurvenäußere links ist.
             * Die Koordinaten des linearen Rings sind somit der Reihe nach im Uhrzeigersinn angeordnet.
             */
            final var isCCW = CoordinateSequences.isCCW(linearRing.getCoordinateSequence());
            if (isCCW) {
                // Loch im Polygon bei Anordnung der Ringkoordinaten GEGEN den Uhrzeigersinn.
                holes.add(linearRing);
            } else {
                // Polygon bei Anordnung der Ringkoordinaten IM Uhrzeigersinn.
                final var polygon = geometryFactory.createPolygon(linearRing);
                polygons.add(polygon);
            }
        });

        // Suchen des zum Loch passenden Polygons und anfügen an Polygon.
        for (final var hole : holes) {
            final var smallestPolygonWhichContainsHole = polygons
                    .stream()
                    // Filtern nach Polygone welche den Linearen Ring des Polygonlochs beinhalten.
                    .filter(polygon -> polygon.contains(hole))
                    // Ermitteln des kleinsten Polygons welches den Linearen Ring des Polygonlochs beinhalten
                    .reduce((polygon1, polygon2) -> polygon1.contains(polygon2) ? polygon2 : polygon1)
                    .orElseThrow(() -> {
                        final var message = "Es existiert kein Polygon, welches ein vorhandenes Loch im Polygon besitzt.";
                        log.error(message);
                        return new GeometryOperationFailedException(message);
                    });

            // Kopieren des gefundenen Polygons und anfügen des Polygonlochs, da Polygone nicht manipulierbar.
            var holesInPolygon = getHoles(smallestPolygonWhichContainsHole);
            holesInPolygon = ArrayUtils.add(holesInPolygon, hole);
            final var newPolygonFromSmallestPolygonWhichContainsHole = geometryFactory.createPolygon(
                    smallestPolygonWhichContainsHole.getExteriorRing(),
                    holesInPolygon);

            // Ersetzen des gefundenen Polygons durch kopiertes Polygon, da Polygone nicht manipulierbar.
            for (int index = 0; index < polygons.size(); index++) {
                if (polygons.get(index).equals((Object) smallestPolygonWhichContainsHole)) {
                    polygons.set(index, newPolygonFromSmallestPolygonWhichContainsHole);
                    break;
                }
            }
        }

        // Erstellen und vereinigen des Multipolygons.
        final var multiPolygon = geometryFactory.createMultiPolygon(polygons.toArray(new Polygon[polygons.size()]));
        final var multiPolygonGeometryModel = createMultiPolygonGeometryModel(multiPolygon);
        return unify(multiPolygonGeometryModel);
    }

    public MultiPolygon createMultiPolygon(final MultiPolygonGeometryModel multiPolygonGeometry)
            throws GeometryOperationFailedException {
        final GeometryJSON jsonGeometry = new GeometryJSON(NUMBER_GEO_JSON_DECIMALS);
        final ObjectWriter objectWriter = new JsonMapper().writer().withDefaultPrettyPrinter();
        try {
            final String geoJsonMultiPolygon = objectWriter.writeValueAsString(multiPolygonGeometry);
            return (MultiPolygon) jsonGeometry.read(geoJsonMultiPolygon);
        } catch (final JacksonException | IOException exception) {
            final var message = "Das übergebene Multipolygon konnte nicht verarbeitet werden.";
            log.error(message);
            throw new GeometryOperationFailedException(message, exception);
        }
    }

    public Point createPoint(final PointGeometryModel pointGeometry) {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var coordinate = createCoordinate(pointGeometry.getCoordinates());
        return geometryFactory.createPoint(coordinate);
    }

    /**
     * Die Methode erwartet eine ArcgisGeometry und erstellt daraus eine Geometry.
     *
     * @param arcgisGeometry als {@link ArcgisPoint} oder {@link ArcgisRings}
     * @return die Geometry
     * @throws GeometryOperationFailedException falls es sich bei der Geometry im Parameter nicht um
     *             einen {@link ArcgisPoint} oder einen {@link ArcgisRings} handelt.
     */
    public GeometryModel createGeometryModel(final ArcgisGeometry arcgisGeometry)
            throws GeometryOperationFailedException {
        final GeometryModel geometryModel;
        if (ArcgisRings.class.equals(arcgisGeometry.getClass())) {
            geometryModel = this.ringsToUnifiedMultipolygonGeometry((ArcgisRings) arcgisGeometry);
        } else if (ArcgisPoint.class.equals(arcgisGeometry.getClass())) {
            geometryModel = this.createPointGeometryModel((ArcgisPoint) arcgisGeometry);
        } else {
            final var message = "Die Geometry " +
                    arcgisGeometry.getClass().getCanonicalName() +
                    " der Feature-Response ist nicht in der EAI definiert.";
            final var exceptionToThrow = new GeometryOperationFailedException(message);
            log.error(message, exceptionToThrow);
            throw exceptionToThrow;
        }
        return geometryModel;
    }

    public PointGeometryModel createPointGeometryModel(final ArcgisPoint point)
            throws GeometryOperationFailedException {
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        final var coordinate = new Coordinate(point.getX().doubleValue(), point.getY().doubleValue());
        final var pointCoordiante = geometryFactory.createPoint(coordinate);
        final GeometryJSON jsonGeometry = new GeometryJSON(NUMBER_GEO_JSON_DECIMALS);
        final ObjectMapper objectMapper = new JsonMapper();
        try (final ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            jsonGeometry.writePoint(pointCoordiante, outputStream);
            return objectMapper.readValue(outputStream.toByteArray(), PointGeometryModel.class);
        } catch (final JacksonException | IOException exception) {
            final var message = "Das übergebene Multipolygon konnte nicht verarbeitet werden.";
            log.error(message);
            throw new GeometryOperationFailedException(message, exception);
        }
    }

    public LinearRing createLinearRing(final List<List<BigDecimal>> linearRing) {
        final var coordinatesLinearRing = linearRing
                .stream()
                .map(this::createCoordinate)
                .toArray(Coordinate[]::new);
        final var geometryFactory = JTSFactoryFinder.getGeometryFactory();
        return geometryFactory.createLinearRing(coordinatesLinearRing);
    }

    @SneakyThrows
    public Coordinate createCoordinate(final List<BigDecimal> coordinate) {
        if (coordinate.size() == 2) {
            return new Coordinate(coordinate.get(0).doubleValue(), coordinate.get(1).doubleValue());
        } else {
            final var message = "Die Punktkoordinate repräsentiert durch eine Liste stellt keine Punktkoordinate dar.";
            final var exceptionToThrow = new GeometryOperationFailedException(message);
            log.error(message, exceptionToThrow);
            throw exceptionToThrow;
        }
    }

    public MultiPolygonGeometryModel createMultiPolygonGeometryModel(final MultiPolygon multiPolygon)
            throws GeometryOperationFailedException {
        final GeometryJSON jsonGeometry = new GeometryJSON(NUMBER_GEO_JSON_DECIMALS);
        final ObjectMapper objectMapper = new JsonMapper();
        try (final ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            jsonGeometry.writeMultiPolygon(multiPolygon, outputStream);
            return objectMapper.readValue(outputStream.toByteArray(), MultiPolygonGeometryModel.class);
        } catch (final JacksonException | IOException exception) {
            final var message = "Das übergebene Multipolygon konnte nicht verarbeitet werden.";
            log.error(message);
            throw new GeometryOperationFailedException(message, exception);
        }
    }

    public List<Polygon> getPolygonsFromMultiPolygonGeometryModel(final MultiPolygonGeometryModel multiPolygonGeometry)
            throws GeometryOperationFailedException {
        final var multiPolygon = this.createMultiPolygon(multiPolygonGeometry);
        return this.getPolygonsFromMultipolygon(multiPolygon);
    }

    public List<Polygon> getPolygonsFromMultipolygon(final MultiPolygon multiPolygon) {
        return IntStream.range(0, multiPolygon.getNumGeometries())
                .mapToObj(multiPolygon::getGeometryN)
                .filter(Polygon.class::isInstance)
                .map(Polygon.class::cast)
                .collect(Collectors.toList());
    }

    public LinearRing[] getHoles(final Polygon polygon) {
        List<LinearRing> holes = new ArrayList<>();
        for (int index = 0; index < polygon.getNumInteriorRing(); index++) {
            holes.add(polygon.getInteriorRingN(index));
        }
        return holes.toArray(LinearRing[]::new);
    }
}
