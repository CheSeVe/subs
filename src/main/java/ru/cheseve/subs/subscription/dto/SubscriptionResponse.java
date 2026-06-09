package ru.cheseve.subs.subscription.dto;

import ru.cheseve.subs.subscription.enums.EventType;

import java.time.Instant;

public record SubscriptionResponse(
        Long id,
        Long customerId,
        Long productId,
        EventType eventType,
        Instant createdAt
) {
}
