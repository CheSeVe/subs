package ru.cheseve.subs.subscription.dto;

import jakarta.validation.constraints.NotNull;
import ru.cheseve.subs.subscription.enums.EventType;

public record SubscriptionRequest(
        @NotNull
        Long customerId,

        @NotNull
        Long productId,

        @NotNull
        EventType eventType
) {
}
