package ru.cheseve.subs.dto.subscription;

import ru.cheseve.subs.enums.EventType;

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
