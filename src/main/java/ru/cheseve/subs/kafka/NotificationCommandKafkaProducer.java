package ru.cheseve.subs.kafka;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationCommandKafkaProducer {

    private static final String TOPIC = "notification-commands";

    KafkaTemplate<String, NotificationCommandMessage> kafkaTemplate;

    public void send(NotificationCommandMessage message) {
        log.info("Trying to send notification command: {}", message);

        kafkaTemplate.send(TOPIC, message.customerId().toString(), message)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to send notification command message: {}", message, ex);
                        return;
                    }

                    log.info("Sent notification command: {}", message);
                });
    }
}
