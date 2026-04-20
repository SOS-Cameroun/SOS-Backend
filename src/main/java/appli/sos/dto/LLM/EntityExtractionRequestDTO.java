package appli.sos.dto.LLM;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Requête pour l'extraction d'entités NLP")
public class EntityExtractionRequestDTO {
    @Schema(description = "Texte brut de l'alerte ou de la transcription à analyser", example = "Accident de voiture à Yaoundé quartier Bastos")
    private String text;
}
