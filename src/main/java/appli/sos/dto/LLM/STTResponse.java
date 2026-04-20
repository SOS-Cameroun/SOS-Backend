package appli.sos.dto.LLM;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Résultat de la transcription audio vers texte")
public class STTResponse implements Serializable {
    @Schema(description = "Texte transcrit et éventuellement corrigé")
    private String text;
    
    @Schema(description = "Texte brut issu de la transcription")
    private String raw_text;
    
    @Schema(description = "Langue détectée dans l'audio", example = "fr")
    private String language;
    
    @Schema(description = "Durée du segment audio en secondes")
    private Double duration;
}
