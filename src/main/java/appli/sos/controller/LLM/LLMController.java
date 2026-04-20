package appli.sos.controller.LLM;

import appli.sos.dto.LLM.*;
import appli.sos.service.LLM.AIRabbitProducer;
import appli.sos.service.LLM.LLMService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/llm")
@RequiredArgsConstructor
@Tag(name = "LLM Controller", description = "Endpoints pour les services de traitement du langage naturel et multimodal")
public class LLMController {

    private final LLMService llmService;
    private final AIRabbitProducer aiRabbitProducer;

    @Operation(summary = "Chat synchrone", description = "Envoie un message au LLM Groq et reçoit une réponse textuelle")
    @ApiResponse(responseCode = "200", description = "Réponse générée avec succès")
    @PostMapping("/chat")
    public ResponseEntity<String> chat(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Message à envoyer au LLM", required = true, 
                content = @Content(schema = @Schema(example = "{\"message\": \"Bonjour, comment vas-tu ?\"}")))
            @RequestBody Map<String, String> request) {
        String message = request.get("message");
        return ResponseEntity.ok(llmService.generateResponse(message));
    }

    @Operation(summary = "Transcription Audio Synchrone", description = "Convertit un fichier audio en texte en utilisant Whisper via HF")
    @ApiResponse(responseCode = "200", description = "Transcription réussie")
    @PostMapping(value = "/stt", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<STTResponse> transcribe(
            @Parameter(description = "Fichier audio à transcrire", required = true)
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        try {
            java.io.File tempFile = java.io.File.createTempFile("sos_audio_", file.getOriginalFilename());
            file.transferTo(tempFile);
            STTResponse result = llmService.transcribeAudio(tempFile.getAbsolutePath());
            tempFile.delete();
            return ResponseEntity.ok(result);
        } catch (java.io.IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @Operation(summary = "Synthèse Vocale Synchrone", description = "Convertit un texte en audio (TTS) via HF")
    @ApiResponse(responseCode = "200", description = "Synthèse réussie")
    @PostMapping("/tts")
    public ResponseEntity<TTSResponse> synthesize(@RequestBody TTSRequestDTO request) {
        return ResponseEntity.ok(llmService.synthesizeSpeech(request.getText()));
    }

    @Operation(summary = "Extraction d'entités NLP", description = "Extrait des informations structurées (lieu, type, gravité) d'un texte via Mistral")
    @ApiResponse(responseCode = "200", description = "Extraction réussie")
    @PostMapping("/extract")
    public ResponseEntity<ExtractionResponse> extract(@RequestBody EntityExtractionRequestDTO request) {
        return ResponseEntity.ok(llmService.extractIncidentDetails(request.getText()));
    }


    @Operation(summary = "Analyse de Stress", description = "Analyse le niveau de stress émotionnel dans un texte")
    @ApiResponse(responseCode = "200", description = "Analyse réussie")
    @PostMapping("/stress")
    public ResponseEntity<StressAnalysisResponse> analyzeStress(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Texte à analyser", required = true, 
                content = @Content(schema = @Schema(example = "{\"text\": \"Je suis en danger, aidez-moi !\"}")))
            @RequestBody Map<String, String> request) {
        return ResponseEntity.ok(llmService.analyzeStress(request.get("text")));
    }

    @Operation(summary = "Analyse Vision", description = "Analyse la fiabilité d'une image par rapport à une description textuelle")
    @ApiResponse(responseCode = "200", description = "Analyse vision réussie")
    @PostMapping(value = "/vision", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VisionAnalysisResponse> analyzeVision(
            @Parameter(description = "Description textuelle du contexte", required = true)
            @RequestParam("text") String text,
            @Parameter(description = "Fichier image à analyser", required = true)
            @RequestParam("image") org.springframework.web.multipart.MultipartFile image) {
        try {
            java.io.File tempFile = java.io.File.createTempFile("sos_vision_", image.getOriginalFilename());
            image.transferTo(tempFile);
            VisionAnalysisResponse result = llmService.analyzeVision(text, tempFile.getAbsolutePath());
            tempFile.delete();
            return ResponseEntity.ok(result);
        } catch (java.io.IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @Operation(summary = "Tâche asynchrone pour STT", description = "Envoie un chemin de fichier audio pour une transcription asynchrone via RabbitMQ")
    @ApiResponse(responseCode = "200", description = "Tâche envoyée avec succès")
    @PostMapping("/async/stt")
    public ResponseEntity<String> asyncSTT(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Chemin du fichier audio", required = true, 
                content = @Content(schema = @Schema(example = "{\"audio_path\": \"/path/to/audio.wav\"}")))
            @RequestBody Map<String, String> request) {
        String audioPath = request.get("audio_path");
        aiRabbitProducer.sendSTTTask(audioPath);
        return ResponseEntity.ok("Tâche STT envoyée à la file d'attente.");
    }
}
