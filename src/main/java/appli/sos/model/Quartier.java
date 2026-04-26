package appli.sos.model;

import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Polygon;
import java.util.UUID;

@Entity
@Table(name = "quartier")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Quartier {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(length = 100, nullable = false)
    private String nom;

    @Column(columnDefinition = "geometry(Polygon,4326)")
    private Polygon zone;
}
