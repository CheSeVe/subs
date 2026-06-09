package ru.cheseve.subs.kafka;

import ru.cheseve.subs.subscription.enums.EventType;

import java.time.Instant;
import java.util.UUID;

public record ProductEventMessage(
        UUID eventId,
        Long productId,
        EventType eventType,
        Instant occurredAt
) {
}
