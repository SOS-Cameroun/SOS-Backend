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
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.io.File;
import java.time.Duration;
import java.util.Map;

/**
 * Client reactif pour le microservice AI deployee sur Hugging Face.
 * Utilise WebClient pour des appels non-bloquants vers Whisper, LLM et Vision.
 */
@Service
@Slf4j
public class AIFaceClient {

    private final WebClient webClient;

    public AIFaceClient(@Value("${ai.microservice.base-url}") String baseUrl) {
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofSeconds(60));
        
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    /**
     * Transcription Audio (STT) via faster-whisper (Non-bloquant).
     */
    public Mono<STTResponse> transcribe(String audioPath) {
        log.info("Transcription Audio via HF Space: {}", audioPath);
        File file = new File(audioPath);
        if (!file.exists()) {
            return Mono.error(new AudioProcessingException("Fichier audio non trouve: " + audioPath));
        }

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new FileSystemResource(file));

        return webClient.post()
                .uri("/stt/transcribe")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(STTResponse.class)
                .onErrorMap(e -> new AudioProcessingException("Erreur lors de la transcription STT", e));
    }

    /**
     * Extraction d'entites structurees d'un texte d'alerte (Non-bloquant).
     */
    public Mono<ExtractionResponse> extractEntities(String prompt) {
        log.info("Extraction d'entites via HF Space (Groq LLM)");
        Map<String, String> body = Map.of("prompt", prompt);

        return webClient.post()
                .uri("/llm/extract")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(ExtractionResponse.class)
                .onErrorMap(e -> new AIInferenceException("Erreur lors de l'extraction d'entites", e));
    }

    /**
     * Analyse du niveau de stress emotionnel dans un texte (Non-bloquant).
     */
    public Mono<StressAnalysisResponse> analyzeStress(String text) {
        log.info("Analyse du stress via HF Space");
        Map<String, String> body = Map.of("prompt", text);

        return webClient.post()
                .uri("/llm/stress")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(StressAnalysisResponse.class)
                .onErrorMap(e -> new AIInferenceException("Erreur lors de l'analyse du stress", e));
    }

    /**
     * Analyse de la fiabilite d'une image comparée au texte de l'alerte (Non-bloquant).
     */
    public Mono<VisionAnalysisResponse> analyzeVision(String text, String imagePath) {
        log.info("Analyse Vision via HF Space: {}", imagePath);
        File file = new File(imagePath);
        if (!file.exists()) {
            return Mono.error(new AIInferenceException("Fichier image non trouve: " + imagePath));
        }

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("text", text);
        body.add("image", new FileSystemResource(file));

        return webClient.post()
                .uri("/vision/analyze")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(VisionAnalysisResponse.class)
                .onErrorMap(e -> new AIInferenceException("Erreur lors de l'analyse vision", e));
    }

    /**
     * Synthese Vocale (TTS) via Edge-TTS (Non-bloquant).
     */
    public Mono<TTSResponse> synthesize(String text) {
        log.info("Synthese Vocale via HF Space: {}", text);
        Map<String, String> body = Map.of("text", text);

        return webClient.post()
                .uri("/tts/synthesize")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(TTSResponse.class)
                .onErrorMap(e -> new AudioProcessingException("Erreur lors de la synthese vocale TTS", e));
    }

    /**
     * Prompt libre vers Groq LLM (Llama 3.3 70B) (Non-bloquant).
     */
    public Mono<LLMResponse> prompt(String prompt) {
        log.info("Prompt libre via HF Space");
        Map<String, String> body = Map.of("prompt", prompt);

        return webClient.post()
                .uri("/llm/prompt")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(LLMResponse.class)
                .onErrorMap(e -> new AIInferenceException("Erreur lors du prompt LLM", e));
    }

    /**
     * Liste les logs de fraude (Non-bloquant).
     */
    public Mono<FraudLogEntry[]> listFraudLogs(String label, Integer limit, Integer offset) {
        log.info("Recuperation des logs de fraude (label={})", label);
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/fraud/logs")
                        .queryParam("label", label)
                        .queryParam("limit", limit)
                        .queryParam("offset", offset)
                        .build())
                .retrieve()
                .bodyToMono(FraudLogEntry[].class);
    }

    /**
     * Detail d'un log de fraude (Non-bloquant).
     */
    public Mono<FraudLogEntry> getFraudLog(String logId) {
        log.info("Detail du log de fraude: {}", logId);
        return webClient.get()
                .uri("/fraud/logs/{log_id}", logId)
                .retrieve()
                .bodyToMono(FraudLogEntry.class);
    }

    /**
     * Resoudre un log de fraude (Non-bloquant).
     */
    public Mono<Void> resolveFraudLog(String logId) {
        log.info("Resolution du log de fraude: {}", logId);
        return webClient.patch()
                .uri("/fraud/logs/{log_id}/resolve", logId)
                .retrieve()
                .toBodilessEntity()
                .then();
    }

    /**
     * Statistiques de fraude (Non-bloquant).
     */
    public Mono<Map<String, Object>> getFraudStats() {
        log.info("Recuperation des statistiques de fraude");
        return webClient.get()
                .uri("/fraud/stats")
                .retrieve()
                .bodyToMono(Map.class)
                .map(m -> (Map<String, Object>) m);
    }
}
