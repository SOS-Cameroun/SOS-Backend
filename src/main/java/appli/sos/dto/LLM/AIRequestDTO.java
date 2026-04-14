package appli.sos.dto.LLM;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * DTO pour envoyer des requêtes asynchrones au microservice Python.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AIRequestDTO implements Serializable {
    private String type; // ex: "STT_INFERENCE" ou "EXTRACT_ENTITIES"
    private String audio_path; // pour STT
    private String text; // pour extraction LLM
}
