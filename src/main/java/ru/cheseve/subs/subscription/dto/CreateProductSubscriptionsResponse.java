package ru.cheseve.subs.subscription.dto;

import ru.cheseve.subs.subscription.enums.EventType;

public record CreateProductSubscriptionsResponse(
        int requestedCount,
        int insertedCount,
        int skippedCount,
        EventType eventType
) {
}
