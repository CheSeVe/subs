package ru.cheseve.subs.kafka;

import tools.jackson.core.JacksonException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.cheseve.subs.subscription.service.SubscriptionService;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductEventKafkaListener {

    JsonMapper jsonMapper;
    SubscriptionService subscriptionService;

    @KafkaListener(topics = "product-events")
    public void listen(String message) {
        log.info("Received product event message: {}", message);

        ProductEventMessage event = deserialize(message);

        log.info(
                "Parsed product event: eventId={}, productId={}, eventType={}, occurredAt={}",
                event.eventId(),
                event.productId(),
                event.eventType(),
                event.occurredAt()
        );

        subscriptionService.handleProductEvent(event);
    }

    private ProductEventMessage deserialize(String message) {
        try {
            return jsonMapper.readValue(message, ProductEventMessage.class);
        } catch (JacksonException ex) {
            throw new IllegalArgumentException("Failed to deserialize product event message: " + message, ex);
        }
    }
}
