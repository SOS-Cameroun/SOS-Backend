package appli.sos.utils;

import appli.sos.model.Quartier;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;
import java.util.List;
import java.util.stream.Collectors;

public class GeoUtils {

    /**
     * Vérifie si une géométrie est valide (par exemple, pas d'auto-intersection).
     */
    public static boolean isValid(Geometry geometry) {
        return geometry != null && geometry.isValid();
    }

    /**
     * Retourne le centre géométrique d'une zone.
     * Pour une zone garantie à l'intérieur, on pourrait utiliser getInteriorPoint().
     */
    public static Point getCentroid(Geometry geometry) {
        if (geometry == null) return null;
        return (Point) geometry.getCentroid();
    }

    /**
     * Retourne les noms des quartiers impactés par une zone donnée.
     */
    public static List<String> findIntersectingQuartiers(Geometry zone, List<Quartier> quartiers) {
        if (zone == null || quartiers == null) return List.of();
        
        return quartiers.stream()
                .filter(q -> q.getZone() != null && q.getZone().intersects(zone))
                .map(Quartier::getNom)
                .collect(Collectors.toList());
    }
}
