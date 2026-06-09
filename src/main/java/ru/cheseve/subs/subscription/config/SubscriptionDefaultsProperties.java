package ru.cheseve.subs.subscription.config;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import ru.cheseve.subs.subscription.enums.EventType;

@Validated
@ConfigurationProperties(prefix = "subs.defaults")
public record SubscriptionDefaultsProperties(
        @NotNull
        EventType defaultEventType
) {
}
