package appli.sos.controller.LLM;

import appli.sos.dto.LLM.*;
import appli.sos.service.LLM.AIRabbitProducer;
import appli.sos.service.LLM.LLMService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Mono;

import java.io.File;
import java.nio.file.Path;

/**
 * Controlleur pour les services de traitement du langage naturel (WebFlux).
 */
@RestController
@RequestMapping("/api/llm")
@RequiredArgsConstructor
@Tag(name = "LLM Controller", description = "Endpoints reactifs pour l'IA et le multimodal")
public class LLMController {

    private final LLMService llmService;
    private final AIRabbitProducer aiRabbitProducer;

    @Operation(summary = "Chat reactif", description = "Envoie un message au LLM Groq et recoit une reponse textuelle")
    @PostMapping("/chat")
    public Mono<ResponseEntity<String>> chat(@RequestBody Map<String, String> request) {
        return llmService.generateResponse(request.get("message"))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Transcription Audio Reactive", description = "Convertit un fichier audio en texte")
    @PostMapping(value = "/stt", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<STTResponse>> transcribe(
            @RequestPart("file") FilePart filePart) {
        
        Path tempPath = Path.of(System.getProperty("java.io.tmpdir"), "sos_audio_" + filePart.filename());
        
        return filePart.transferTo(tempPath)
                .then(llmService.transcribeAudio(tempPath.toString()))
                .map(result -> {
                    new File(tempPath.toString()).delete();
                    return ResponseEntity.ok(result);
                });
    }

    @Operation(summary = "Synthese Vocale Reactive", description = "Convertit un texte en audio (TTS)")
    @PostMapping("/tts")
    public Mono<ResponseEntity<TTSResponse>> synthesize(@RequestBody TTSRequestDTO request) {
        return llmService.synthesizeSpeech(request.getText())
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Extraction d'entites NLP", description = "Extraction structuree via Mistral")
    @PostMapping("/extract")
    public Mono<ResponseEntity<ExtractionResponse>> extract(@RequestBody EntityExtractionRequestDTO request) {
        return llmService.extractIncidentDetails(request.getText())
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Analyse de Stress", description = "Analyse le niveau de stress émotionnel")
    @PostMapping("/stress")
    public Mono<ResponseEntity<StressAnalysisResponse>> analyzeStress(@RequestBody Map<String, String> request) {
        return llmService.analyzeStress(request.get("text"))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Analyse Vision Reactive", description = "Verification de fiabilite image/texte")
    @PostMapping(value = "/vision", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<VisionAnalysisResponse>> analyzeVision(
            @RequestPart("text") String text,
            @RequestPart("image") FilePart imagePart) {
        
        Path tempPath = Path.of(System.getProperty("java.io.tmpdir"), "sos_vision_" + imagePart.filename());

        return imagePart.transferTo(tempPath)
                .then(llmService.analyzeVision(text, tempPath.toString()))
                .map(result -> {
                    new File(tempPath.toString()).delete();
                    return ResponseEntity.ok(result);
                });
    }

    @Operation(summary = "Tache asynchrone pour STT", description = "Delegation a RabbitMQ")
    @PostMapping("/async/stt")
    public Mono<ResponseEntity<String>> asyncSTT(@RequestBody Map<String, String> request) {
        aiRabbitProducer.sendSTTTask(request.get("audio_path"));
        return Mono.just(ResponseEntity.ok("Tache STT envoyee a la file d'attente."));
    }
}
