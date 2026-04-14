package appli.sos.controller.LLM;

import appli.sos.service.LLM.AIRabbitProducer;
import appli.sos.service.LLM.LLMService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/llm")
@RequiredArgsConstructor
public class LLMController {

    private final LLMService llmService;
    private final AIRabbitProducer aiRabbitProducer;

    /**
     * Test synchrone (Directement via Groq).
     */
    @PostMapping("/chat")
    public ResponseEntity<String> chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        return ResponseEntity.ok(llmService.generateResponse(message));
    }

    /**
     * Test asynchrone pour STT (Via RabbitMQ -> Python Whisper).
     */
    @PostMapping("/async/stt")
    public ResponseEntity<String> asyncSTT(@RequestBody Map<String, String> request) {
        String audioPath = request.get("audio_path");
        aiRabbitProducer.sendSTTTask(audioPath);
        return ResponseEntity.ok("Tâche STT envoyée à la file d'attente.");
    }

    /**
     * Test asynchrone pour extraction (Via RabbitMQ -> Python NLP).
     */
    @PostMapping("/async/extract")
    public ResponseEntity<String> asyncExtract(@RequestBody Map<String, String> request) {
        String text = request.get("text");
        aiRabbitProducer.sendExtractionTask(text);
        return ResponseEntity.ok("Tâche d'extraction envoyée à la file d'attente.");
    }
}
