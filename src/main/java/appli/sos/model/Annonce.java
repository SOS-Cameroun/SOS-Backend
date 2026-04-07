package appli.sos.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.locationtech.jts.geom.Polygon;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "annonce")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Annonce {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(length = 200)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String contenu;

    @Column(columnDefinition = "geometry(Polygon,4326)")
    private Polygon zone;

    @CreationTimestamp
    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "autorite_id")
    private Autorite autorite;
}
