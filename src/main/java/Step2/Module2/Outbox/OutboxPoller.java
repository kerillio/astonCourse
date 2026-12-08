package Step2.Module2.Outbox;

import Step2.Module2.Models.OutboxEvent;
import Step2.Module2.Repository.OutboxRepository;
import Step2.Module2.Service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Component
public class OutboxPoller {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxPoller(OutboxRepository outboxRepository, KafkaTemplate<String, String> kafkaTemplate) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelay = 3000)
    @Transactional
    public void pollOutbox() throws ExecutionException, InterruptedException {
        List<OutboxEvent> events = outboxRepository.findPendingWithLock();

        for (OutboxEvent event : events) {
            try {
                kafkaTemplate.send("email-topic", event.getId().toString(), event.getPayload()).get();

                event.setSentAt(Instant.now());
                outboxRepository.save(event);
            } catch (Exception e) {
                log.error("Failed to publish event{}", event.getId(), e);
                throw e;
            }
        }
    }
}
