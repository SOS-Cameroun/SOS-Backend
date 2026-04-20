package appli.sos.exception.LLM;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Map;

@ControllerAdvice
public class GlobalAIExceptionHandler {

    @ExceptionHandler(AIInferenceException.class)
    public ResponseEntity<Map<String, String>> handleAIInferenceException(AIInferenceException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "AI Inference Error", "message", ex.getMessage()));
    }

    @ExceptionHandler(AudioProcessingException.class)
    public ResponseEntity<Map<String, String>> handleAudioProcessingException(AudioProcessingException ex) {
        return ResponseEntity.status(HttpStatus.valueOf(422))
                .body(Map.of("error", "Audio Processing Error", "message", ex.getMessage()));
    }

    @ExceptionHandler(LLMTimeoutException.class)
    public ResponseEntity<Map<String, String>> handleLLMTimeoutException(LLMTimeoutException ex) {
        return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
                .body(Map.of("error", "AI Timeout", "message", ex.getMessage()));
    }
}
