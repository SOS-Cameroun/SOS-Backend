package appli.sos.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name = "media")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Media {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(length = 500, nullable = false)
    private String url;

    @Column(length = 20)
    private String type; // e.g. 'IMAGE', 'VIDEO', 'AUDIO'

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "annonce_id")
    @JsonIgnore
    private Annonce annonce;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "indice_id")
    @JsonIgnore
    private Indice indice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alerte_id")
    @JsonIgnore
    private Alerte alerte;
}
