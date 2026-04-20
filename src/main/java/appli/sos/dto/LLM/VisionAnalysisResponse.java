package appli.sos.dto.LLM;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Résultat de l'analyse vision d'une image")
public class VisionAnalysisResponse {
    @Schema(description = "Description textuelle de la scène analysée")
    private String description_scene;
    
    @Schema(description = "Liste des dangers potentiels détectés dans l'image")
    private List<String> dangers_detectes;
    
    @Schema(description = "Indique si l'image est cohérente avec le texte de l'alerte")
    private boolean coherence_avec_texte;
    
    @Schema(description = "Score de cohérence globale (0 à 1)")
    private Double score_coherence;
    
    @Schema(description = "Détails explicatifs en cas d'incohérence")
    private String details_incoherence;
}
