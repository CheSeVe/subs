package ru.cheseve.subs.subscription.dto;

import jakarta.validation.constraints.NotNull;
import ru.cheseve.subs.subscription.enums.EventType;

public record SubscriptionPatchRequest(
        @NotNull
        EventType eventType
) {
}
