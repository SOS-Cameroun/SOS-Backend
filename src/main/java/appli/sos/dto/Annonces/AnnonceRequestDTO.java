package appli.sos.dto.Annonces;

import lombok.Data;
import java.util.UUID;
import java.util.List;

/**
 * DTO pour la publication d'une annonce.
 * L'administrateur choisit une liste de noms de quartiers.
 */
@Data
public class AnnonceRequestDTO {
    private String titre;
    private String contenu;
    private List<String> quartierNoms; // Noms des quartiers impactés (ex: ["Bastos", "Mvan"])
    private UUID autoriteId;
}
