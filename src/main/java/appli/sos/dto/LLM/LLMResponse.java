package appli.sos.dto.LLM;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Réponse brute du LLM.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LLMResponse implements Serializable {
    private String response;
}
