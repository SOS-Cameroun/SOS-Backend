package appli.sos.dto.LLM;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Résultat de l'analyse du niveau de stress")
public class StressAnalysisResponse {
    @Schema(description = "Niveau de stress qualitatif", example = "ELEVÉ")
    private String niveau;
    
    @Schema(description = "Score de stress numérique (0 à 1)")
    private Double score;
    
    @Schema(description = "Indicateurs textuels de stress détectés")
    private List<String> indicateurs;
}
