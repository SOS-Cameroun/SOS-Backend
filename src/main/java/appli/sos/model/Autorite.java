package appli.sos.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Polygon;
import java.util.UUID;
import java.util.List;

@Entity
@Table(name = "autorite")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Autorite {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(length = 100)
    private String nom;

    @Column(length = 150)
    private String email;

    @Column(length=150)
    private String password;

    @Column(length = 20)
    private String telephone;

    @Column(length = 20)
    private String role;

    @Column(columnDefinition = "geometry(Polygon,4326)")
    private Polygon zone;

    private Boolean actif;

    @JsonIgnore
    @OneToMany(mappedBy = "autorite", cascade = CascadeType.ALL)
    private List<Annonce> annonces;
}
