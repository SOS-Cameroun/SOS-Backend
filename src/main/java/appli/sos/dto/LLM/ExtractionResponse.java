package appli.sos.dto.LLM;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Données extraites par le LLM pour le formulaire d'alerte")
public class ExtractionResponse implements Serializable {
    @Schema(description = "Type d'incident identifié", example = "Incendie")
    private String type_incident;
    
    @Schema(description = "Niveau de gravité estimé", example = "Critique")
    private String gravite;
    
    @Schema(description = "Lieu mentionné dans l'alerte", example = "Yaoundé, Mvan")
    private String lieu;
}
