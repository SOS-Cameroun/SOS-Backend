package appli.sos.service.LLM;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LLMService {

    private final ChatModel chatModel;

    /**
     * Appel synchrone au LLM (via Groq configuré dans Spring AI).
     */
    public String generateResponse(String message) {
        return chatModel.call(message);
    }

    /**
     * Exemple d'extraction structurée avec un prompt spécifique.
     */
    public String extractIncidentDetails(String transcription) {
        String systemPrompt = "Tu es un assistant d'urgence. Extrait les informations suivantes du texte: type d'incident, lieu, gravité. Répond au format JSON.";
        Prompt prompt = new Prompt(systemPrompt + "\n\nTexte: " + transcription);
        return chatModel.call(prompt).getResult().getOutput().getText();
    }
}
