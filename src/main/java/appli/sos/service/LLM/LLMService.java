package appli.sos.service.LLM;

import appli.sos.dto.LLM.*;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

import java.util.Map;



/**
 * Service central pour l'IA, orchestrant les appels entre Groq (Spring AI)
 * et le microservice externe sur Hugging Face.
 */
@Service
@RequiredArgsConstructor
public class LLMService {

    private final ChatModel chatModel;
    private final AIFaceClient aiFaceClient;

    /**
     * Appel synchrone au LLM (via Groq configuré dans Spring AI).
     * Utilisé pour la logique générale et le chat.
     */
    public String generateResponse(String message) {
        return chatModel.call(message);
    }

    /**
     * Extraction d'entités NLP (UC14). Utilise Mistral 7B via HF Space.
     */
    public ExtractionResponse extractIncidentDetails(String transcription) {
        String systemPrompt = "Tu es un assistant d'urgence. Extrait les informations suivantes du texte: type d'incident, lieu, gravité. Répond au format JSON.";
        return aiFaceClient.extractEntities(systemPrompt + "\n\nTexte: " + transcription);
    }

    /**
     * Résumé oral d'alerte (UC51).
     */
    public String summarizeAlert(String details) {
        String prompt = "Fais un résumé court et clair de cette alerte pour une lecture vocale :\n" + details;
        return generateResponse(prompt); 
    }

    /**
     * Transcription Audio directe (UC12).
     */
    public STTResponse transcribeAudio(String audioPath) {
        return aiFaceClient.transcribe(audioPath);
    }

    /**
     * Synthèse vocale directe (UC25, UC50).
     */
    public TTSResponse synthesizeSpeech(String text) {
        return aiFaceClient.synthesize(text);
    }

    /**
     * Analyse émotionnelle (stress).
     */
    public StressAnalysisResponse analyzeStress(String text) {
        return aiFaceClient.analyzeStress(text);
    }

    /**
     * Analyse de fiabilité image/texte.
     */
    public VisionAnalysisResponse analyzeVision(String text, String imagePath) {
        return aiFaceClient.analyzeVision(text, imagePath);
    }

    public FraudLogEntry[] getFraudLogs(String label, Integer limit, Integer offset) {
        return aiFaceClient.listFraudLogs(label, limit, offset);
    }

    public FraudLogEntry getFraudLog(String logId) {
        return aiFaceClient.getFraudLog(logId);
    }

    public void resolveFraudLog(String logId) {
        aiFaceClient.resolveFraudLog(logId);
    }

    public Map<String, Object> getFraudStats() {
        return aiFaceClient.getFraudStats();
    }
}
