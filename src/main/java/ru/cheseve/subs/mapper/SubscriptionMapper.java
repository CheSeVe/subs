package ru.cheseve.subs.mapper;

import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;
import ru.cheseve.subs.dto.subscription.SubscriptionRequestDTO;
import ru.cheseve.subs.dto.subscription.SubscriptionResponseDTO;
import ru.cheseve.subs.entity.Subscription;

@Mapper(componentModel = "spring")
@Component
public interface SubscriptionMapper {
    SubscriptionResponseDTO toResponse(Subscription entity);
    Subscription toEntity(SubscriptionRequestDTO requestDTO);
}
