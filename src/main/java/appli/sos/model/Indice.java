package appli.sos.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.locationtech.jts.geom.Point;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "indice")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Indice {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(columnDefinition = "TEXT")
    private String texte;

    @Column(name = "photo_preuve", length = 500)
    private String photoPreuve;

    @Column(columnDefinition = "geometry(Point,4326)")
    private Point localisation;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private IndiceStatut statut;

    @OneToMany(mappedBy = "indice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Media> medias;

    @CreationTimestamp
    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "citoyen_id")
    private Citoyen citoyen;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "annonce_id")
    private Annonce annonce;
}
