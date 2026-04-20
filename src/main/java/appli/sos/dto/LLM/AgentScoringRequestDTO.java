package appli.sos.dto.LLM;

import appli.sos.model.Autorite;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Requête pour le scoring et l'affectation d'agents")
public class AgentScoringRequestDTO {
    @Schema(description = "Description textuelle de l'incident d'urgence")
    private String incident;

    @Schema(description = "Liste des agents ou autorités disponibles pour intervention")
    private Autorite agents;
}
