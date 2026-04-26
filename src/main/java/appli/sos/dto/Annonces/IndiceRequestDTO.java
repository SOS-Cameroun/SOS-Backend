package appli.sos.dto.Annonces;

import lombok.Data;
import java.util.UUID;

/**
 * DTO pour la creation d'un indice.
 * Le citoyen peut entrer des coordonnées GPS OU le nom d'un quartier.
 */
@Data
public class IndiceRequestDTO {
    private String texte;
    private Double latitude;   // Optionnel si quartierNom est fourni
    private Double longitude;  // Optionnel si quartierNom est fourni
    private String quartierNom; // Optionnel si coordonnées GPS sont fournies
    private UUID annonceId;  // Optionnel : l'annonce officielle
    private UUID citoyenId;
}
