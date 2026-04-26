package appli.sos.utils;

import appli.sos.model.Quartier;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.geom.PrecisionModel;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GeoUtilsTest {

    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    @Test
    void testIsValid() {
        Coordinate[] coords = new Coordinate[] {
            new Coordinate(0, 0),
            new Coordinate(0, 10),
            new Coordinate(10, 10),
            new Coordinate(10, 0),
            new Coordinate(0, 0)
        };
        Polygon poly = geometryFactory.createPolygon(coords);
        assertTrue(GeoUtils.isValid(poly));
        
        // Poly avec auto-intersection
        Coordinate[] badCoords = new Coordinate[] {
            new Coordinate(0, 0),
            new Coordinate(10, 10),
            new Coordinate(0, 10),
            new Coordinate(10, 0),
            new Coordinate(0, 0)
        };
        Polygon badPoly = geometryFactory.createPolygon(badCoords);
        assertFalse(GeoUtils.isValid(badPoly));
    }

    @Test
    void testGetCentroid() {
        Coordinate[] coords = new Coordinate[] {
            new Coordinate(0, 0),
            new Coordinate(0, 10),
            new Coordinate(10, 10),
            new Coordinate(10, 0),
            new Coordinate(0, 0)
        };
        Polygon poly = geometryFactory.createPolygon(coords);
        Point centroid = GeoUtils.getCentroid(poly);
        assertNotNull(centroid);
        assertEquals(5.0, centroid.getX());
        assertEquals(5.0, centroid.getY());
    }

    @Test
    void testFindIntersectingQuartiers() {
        Coordinate[] coords = new Coordinate[] {
            new Coordinate(0, 0),
            new Coordinate(0, 10),
            new Coordinate(10, 10),
            new Coordinate(10, 0),
            new Coordinate(0, 0)
        };
        Polygon poly = geometryFactory.createPolygon(coords);
        
        Quartier q1 = Quartier.builder()
                .nom("Quartier A")
                .zone(geometryFactory.createPolygon(new Coordinate[] {
                    new Coordinate(1, 1), new Coordinate(1, 2), new Coordinate(2, 2), new Coordinate(2, 1), new Coordinate(1, 1)
                }))
                .build();
        
        Quartier q2 = Quartier.builder()
                .nom("Quartier B")
                .zone(geometryFactory.createPolygon(new Coordinate[] {
                    new Coordinate(20, 20), new Coordinate(20, 21), new Coordinate(21, 21), new Coordinate(21, 20), new Coordinate(20, 20)
                }))
                .build();
        
        List<String> names = GeoUtils.findIntersectingQuartiers(poly, List.of(q1, q2));
        assertEquals(1, names.size());
        assertEquals("Quartier A", names.get(0));
    }
}
