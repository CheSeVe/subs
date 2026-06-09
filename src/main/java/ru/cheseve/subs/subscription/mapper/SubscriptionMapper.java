package ru.cheseve.subs.subscription.mapper;

import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;
import ru.cheseve.subs.subscription.dto.SubscriptionRequest;
import ru.cheseve.subs.subscription.dto.SubscriptionResponse;
import ru.cheseve.subs.subscription.entity.Subscription;

@Mapper(componentModel = "spring")
@Component
public interface SubscriptionMapper {
    SubscriptionResponse toResponse(Subscription entity);
    Subscription toEntity(SubscriptionRequest request);
}
