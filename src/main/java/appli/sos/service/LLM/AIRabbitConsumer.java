package appli.sos.service.LLM;

import appli.sos.config.LLM.RabbitMQConfig;
import appli.sos.dto.LLM.AIRequestDTO;
import appli.sos.dto.LLM.ExtractionResponse;
import appli.sos.dto.LLM.STTResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

/**
 * Consommateur RabbitMQ qui agit comme un proxy vers le service d'inférence AI externe.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AIRabbitConsumer {

    private final AIFaceClient aiFaceClient;

    /**
     * Écoute la file d'attente AI et redirige les tâches vers le HF Space.
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void processAITask(AIRequestDTO request) {
        log.info("📥 Réception d'une tâche IA depuis RabbitMQ : {}", request.getType());

        try {
            switch (request.getType()) {
                case "STT_INFERENCE":
                    STTResponse transcription = aiFaceClient.transcribe(request.getAudio_path());
                    log.info("✅ Transcription terminée : {}", transcription.getText());
                    break;

                case "EXTRACT_ENTITIES":
                    ExtractionResponse entities = aiFaceClient.extractEntities(request.getText());
                    log.info("✅ Extraction terminée : {}", entities);
                    break;

                default:
                    log.warn("⚠️ Type de tâche inconnu : {}", request.getType());
            }
        } catch (appli.sos.exception.LLM.AudioProcessingException e) {
            log.error("❌ Erreur de traitement Audio : {}", e.getMessage());
        } catch (appli.sos.exception.LLM.AIInferenceException e) {
            log.error("❌ Erreur d'inférence AI : {}", e.getMessage());
        } catch (Exception e) {
            log.error("❌ Erreur inattendue : {}", e.getMessage());
        }
    }
}
