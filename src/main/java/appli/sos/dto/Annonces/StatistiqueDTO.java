package appli.sos.dto.Annonces;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

/**
 * DTO pour les statistiques globales du système.
 */
@Data
@Builder
public class StatistiqueDTO {
    private long totalAlertes;
    private long totalAnnonces;
    private long totalIndices;
    private Map<String, Long> alertesParType;
    private Map<String, Long> indicesParStatut;
}
