package appli.sos.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.locationtech.jts.geom.Point;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.List;

@Entity
@Table(name = "citoyen")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Citoyen {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(length = 100)
    private String nom;

    @Column(length = 150)
    private String email;

    @Column(length = 20)
    private String telephone;

    @Column(columnDefinition = "geometry(Point,4326)")
    private Point localisation;

    @Column(name = "photo_profil", length = 500)
    private String photoProfil;

    @CreationTimestamp
    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Column(name = "last_login")
    private OffsetDateTime lastLogin;

    @OneToMany(mappedBy = "citoyen", cascade = CascadeType.ALL)
    private List<ContactUrgence> contactsUrgence;

    @OneToMany(mappedBy = "citoyen", cascade = CascadeType.ALL)
    private List<Alerte> alertes;

    @OneToMany(mappedBy = "citoyen", cascade = CascadeType.ALL)
    private List<Indice> indices;
}
