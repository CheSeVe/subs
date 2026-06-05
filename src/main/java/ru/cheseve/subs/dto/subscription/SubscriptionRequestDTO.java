package ru.cheseve.subs.dto.subscription;

import jakarta.validation.constraints.NotNull;
import ru.cheseve.subs.enums.EventType;

public record SubscriptionRequestDTO(
        @NotNull
        Long customerId,

        @NotNull
        Long productId,

        @NotNull
        EventType eventType
) {
}
