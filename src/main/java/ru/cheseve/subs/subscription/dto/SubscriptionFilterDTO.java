package ru.cheseve.subs.subscription.dto;

import ru.cheseve.subs.subscription.enums.EventType;

import java.time.Instant;

public record SubscriptionFilterDTO(
        Long customerId,
        Long productId,
        EventType eventType,
        Instant createdFrom,
        Instant createdTo
) {
    public boolean isEmpty() {
        return customerId == null
                && productId == null
                && eventType == null
                && createdFrom == null
                && createdTo == null;
    }
}
