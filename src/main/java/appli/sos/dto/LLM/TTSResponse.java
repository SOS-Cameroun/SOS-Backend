package appli.sos.dto.LLM;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Résultat de la synthèse vocale")
public class TTSResponse {
    @Schema(description = "URL vers le fichier audio généré")
    private String audio_url;
    
    @Schema(description = "Moteur de synthèse utilisé", example = "Edge-TTS")
    private String engine_used;
}
