package appli.sos.service.LLM;

import appli.sos.config.LLM.RabbitMQConfig;
import appli.sos.dto.LLM.AIRequestDTO;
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
     * Ecoute la file d'attente AI et redirige les taches vers le HF Space.
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void processAITask(AIRequestDTO request) {
        log.info("Reception d'une tache IA depuis RabbitMQ : {}", request.getType());

        switch (request.getType()) {
            case "STT_INFERENCE":
                aiFaceClient.transcribe(request.getAudio_path())
                    .doOnSuccess(transcription -> log.info("Transcription terminee : {}", transcription.getText()))
                    .doOnError(e -> log.error("Erreur de traitement Audio : {}", e.getMessage()))
                    .subscribe();
                break;

            case "EXTRACT_ENTITIES":
                aiFaceClient.extractEntities(request.getText())
                    .doOnSuccess(entities -> log.info("Extraction terminee : {}", entities))
                    .doOnError(e -> log.error("Erreur d'inference AI : {}", e.getMessage()))
                    .subscribe();
                break;

            default:
                log.warn("Type de tache inconnu : {}", request.getType());
        }
    }
}
