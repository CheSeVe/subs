package ru.cheseve.subs.kafka;

import ru.cheseve.subs.subscription.enums.EventType;

import java.time.Instant;
import java.util.UUID;

public record NotificationCommandMessage(
        UUID commandId,
        UUID sourceEventId,
        Long customerId,
        Long productId,
        EventType eventType,
        Instant productEventOccurredAt,
        Instant commandCreatedAt
) {
}
