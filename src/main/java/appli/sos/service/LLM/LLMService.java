package appli.sos.service.LLM;

import appli.sos.dto.LLM.*;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

import java.util.Map;



import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;


/**
 * Service central pour l'IA, orchestrant les appels entre Groq (Spring AI)
 * et le microservice externe sur Hugging Face.
 * Version reactive pour Spring WebFlux.
 */
@Service
@RequiredArgsConstructor
public class LLMService {

    private final ChatModel chatModel;
    private final AIFaceClient aiFaceClient;

    /**
     * Appel au LLM (via Groq).
     * Enveloppe l'appel bloquant dans un Mono sur le scheduler boundedElastic.
     */
    public Mono<String> generateResponse(String message) {
        return Mono.fromCallable(() -> chatModel.call(message))
                .subscribeOn(Schedulers.boundedElastic());
    }

    /**
     * Extraction d'entites NLP (UC14). Utilise Mistral 7B via HF Space.
     */
    public Mono<ExtractionResponse> extractIncidentDetails(String transcription) {
        String systemPrompt = "Tu es un assistant d'urgence. Extrait les informations suivantes du texte: type d'incident, lieu, gravite. Repond au format JSON.";
        return aiFaceClient.extractEntities(systemPrompt + "\n\nTexte: " + transcription);
    }

    /**
     * Resume oral d'alerte (UC51).
     */
    public Mono<String> summarizeAlert(String details) {
        String prompt = "Fais un resume court et clair de cette alerte pour une lecture vocale :\n" + details;
        return generateResponse(prompt); 
    }

    /**
     * Transcription Audio directe (UC12).
     */
    public Mono<STTResponse> transcribeAudio(String audioPath) {
        return aiFaceClient.transcribe(audioPath);
    }

    /**
     * Synthese vocale directe (UC25, UC50).
     */
    public Mono<TTSResponse> synthesizeSpeech(String text) {
        return aiFaceClient.synthesize(text);
    }

    /**
     * Analyse emotionnelle (stress).
     */
    public Mono<StressAnalysisResponse> analyzeStress(String text) {
        return aiFaceClient.analyzeStress(text);
    }

    /**
     * Analyse de fiabilite image/texte.
     */
    public Mono<VisionAnalysisResponse> analyzeVision(String text, String imagePath) {
        return aiFaceClient.analyzeVision(text, imagePath);
    }

}
