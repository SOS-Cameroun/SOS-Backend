package appli.sos.dto.LLM;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Requête pour la synthèse vocale (TTS)")
public class TTSRequestDTO {
    @Schema(description = "Texte à convertir en parole", example = "Une ambulance est en route vers votre position.")
    private String text;
}
