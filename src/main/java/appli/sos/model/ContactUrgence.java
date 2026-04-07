package appli.sos.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name = "contact_urgence")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContactUrgence {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(length = 100)
    private String nom;

    @Column(length = 20)
    private String telephone;

    @Column(length = 20)
    private String relation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "citoyen_id")
    private Citoyen citoyen;
}
