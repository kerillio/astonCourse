package Step2.Module2.Service;

import Step2.Module2.DTO.EmailMessageDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class EmailProducerService {

    private static final Logger log = LoggerFactory.getLogger(EmailProducerService.class);
    private static final String TOPIC = "email-topic";
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public EmailProducerService(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendEmailNotification(String to, String subject, String body) {
        EmailMessageDto messageDto = new EmailMessageDto(to, subject, body);

        try {
            String jsonPayload = objectMapper.writeValueAsString(messageDto);
            kafkaTemplate.send(TOPIC, to, jsonPayload);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize kafka message");
        }
    }

}
