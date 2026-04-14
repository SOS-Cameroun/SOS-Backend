package appli.sos.service.LLM;

import appli.sos.config.LLM.RabbitMQConfig;
import appli.sos.dto.LLM.AIRequestDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AIRabbitProducer {

    private final RabbitTemplate rabbitTemplate;

    /**
     * Envoie une tâche d'inférence STT (Audio vers Texte) à la file d'attente.
     */
    public void sendSTTTask(String audioPath) {
        AIRequestDTO request = new AIRequestDTO("STT_INFERENCE", audioPath, null);
        sendToQueue(request);
    }

    /**
     * Envoie une tâche d'extraction d'entités (NLP) à la file d'attente.
     */
    public void sendExtractionTask(String text) {
        AIRequestDTO request = new AIRequestDTO("EXTRACT_ENTITIES", null, text);
        sendToQueue(request);
    }

    private void sendToQueue(AIRequestDTO request) {
        log.info("📤 Envoi de la tâche IA vers RabbitMQ : {}", request.getType());
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_KEY, request);
    }
}
