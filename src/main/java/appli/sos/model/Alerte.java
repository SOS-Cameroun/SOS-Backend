package appli.sos.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.locationtech.jts.geom.Point;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.List;

@Entity
@Table(name = "alerte")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Alerte {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(length = 30)
    private String type;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "photo_preuve", length = 500)
    private String photoPreuve;

    @Column(columnDefinition = "geometry(Point,4326)")
    private Point localisation;

    @Column(length = 20)
    private String statut;

    @CreationTimestamp
    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "citoyen_id")
    private Citoyen citoyen;

    @OneToMany(mappedBy = "alerte", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Media> medias;
}
