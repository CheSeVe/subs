package ru.cheseve.subs.dto.subscription;

import jakarta.validation.constraints.NotNull;
import ru.cheseve.subs.enums.EventType;

public record SubscriptionPatchRequest(
        @NotNull
        EventType eventType
) {
}
