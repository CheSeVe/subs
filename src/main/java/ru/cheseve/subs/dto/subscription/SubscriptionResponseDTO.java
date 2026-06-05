package ru.cheseve.subs.dto.subscription;

import ru.cheseve.subs.enums.EventType;

import java.time.Instant;

public record SubscriptionResponseDTO(
        Long id,
        Long customerId,
        Long productId,
        EventType eventType,
        Instant createdAt
) {
}
