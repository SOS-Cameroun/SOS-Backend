package appli.sos.service.LLM;

import appli.sos.dto.LLM.*;
import appli.sos.exception.LLM.AIInferenceException;
import appli.sos.exception.LLM.AudioProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.io.File;
import java.util.Map;

/**
 * Client pour le microservice AI déployé sur Hugging Face (FastAPI).
 * Whisper + LLM (Groq) + Vision + Edge-TTS.
 */
@Service
@Slf4j
public class AIFaceClient {

    private final RestClient restClient;

    public AIFaceClient(@Value("${ai.microservice.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    /**
     * Transcription Audio (STT) via faster-whisper.
     */
    public STTResponse transcribe(String audioPath) {
        log.info("🎙️ Transcription Audio via HF Space: {}", audioPath);
        File file = new File(audioPath);
        if (!file.exists()) {
            throw new AudioProcessingException("Fichier audio non trouvé: " + audioPath);
        }

        try {
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new FileSystemResource(file));

            return restClient.post()
                    .uri("/stt/transcribe")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .body(STTResponse.class);
        } catch (Exception e) {
            throw new AudioProcessingException("Erreur lors de la transcription STT", e);
        }
    }

    /**
     * Extraction d'entités structurées d'un texte d'alerte.
     */
    public ExtractionResponse extractEntities(String prompt) {
        log.info("🧠 Extraction d'entités via HF Space (Groq LLM)");
        Map<String, String> body = Map.of("prompt", prompt);

        try {
            return restClient.post()
                    .uri("/llm/extract")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(ExtractionResponse.class);
        } catch (Exception e) {
            throw new AIInferenceException("Erreur lors de l'extraction d'entités", e);
        }
    }

    /**
     * Analyse du niveau de stress émotionnel dans un texte.
     */
    public StressAnalysisResponse analyzeStress(String text) {
        log.info("😰 Analyse du stress via HF Space");
        Map<String, String> body = Map.of("prompt", text);

        try {
            return restClient.post()
                    .uri("/llm/stress")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(StressAnalysisResponse.class);
        } catch (Exception e) {
            throw new AIInferenceException("Erreur lors de l'analyse du stress", e);
        }
    }

    /**
     * Analyse de la fiabilité d'une image comparée au texte de l'alerte.
     */
    public VisionAnalysisResponse analyzeVision(String text, String imagePath) {
        log.info("🔍 Analyse Vision via HF Space: {}", imagePath);
        File file = new File(imagePath);
        if (!file.exists()) {
            throw new AIInferenceException("Fichier image non trouvé: " + imagePath);
        }

        try {
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("text", text);
            body.add("image", new FileSystemResource(file));

            return restClient.post()
                    .uri("/vision/analyze")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .body(VisionAnalysisResponse.class);
        } catch (Exception e) {
            throw new AIInferenceException("Erreur lors de l'analyse vision", e);
        }
    }

    /**
     * Synthèse Vocale (TTS) via Edge-TTS.
     */
    public TTSResponse synthesize(String text) {
        log.info("🔊 Synthèse Vocale via HF Space: {}", text);
        Map<String, String> body = Map.of("text", text);

        try {
            return restClient.post()
                    .uri("/tts/synthesize")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(TTSResponse.class);
        } catch (Exception e) {
            throw new AudioProcessingException("Erreur lors de la synthèse vocale TTS", e);
        }
    }

    /**
     * Prompt libre vers Groq LLM (Llama 3.3 70B).
     */
    public LLMResponse prompt(String prompt) {
        log.info("💬 Prompt libre via HF Space");
        Map<String, String> body = Map.of("prompt", prompt);

        try {
            return restClient.post()
                    .uri("/llm/prompt")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(LLMResponse.class);
        } catch (Exception e) {
            throw new AIInferenceException("Erreur lors du prompt LLM", e);
        }
    }

    /**
     * Liste les logs de fraude.
     */
    public FraudLogEntry[] listFraudLogs(String label, Integer limit, Integer offset) {
        log.info("📋 Récupération des logs de fraude (label={})", label);
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/fraud/logs")
                        .queryParam("label", label)
                        .queryParam("limit", limit)
                        .queryParam("offset", offset)
                        .build())
                .retrieve()
                .body(FraudLogEntry[].class);
    }

    /**
     * Détail d'un log de fraude.
     */
    public FraudLogEntry getFraudLog(String logId) {
        log.info("🔍 Détail du log de fraude: {}", logId);
        return restClient.get()
                .uri("/fraud/logs/{log_id}", logId)
                .retrieve()
                .body(FraudLogEntry.class);
    }

    /**
     * Résoudre un log de fraude.
     */
    public void resolveFraudLog(String logId) {
        log.info("✔️ Résolution du log de fraude: {}", logId);
        restClient.patch()
                .uri("/fraud/logs/{log_id}/resolve", logId)
                .retrieve()
                .toBodilessEntity();
    }

    /**
     * Statistiques de fraude.
     */
    public Map<String, Object> getFraudStats() {
        log.info("📊 Récupération des statistiques de fraude");
        return restClient.get()
                .uri("/fraud/stats")
                .retrieve()
                .body(Map.class);
    }
}
