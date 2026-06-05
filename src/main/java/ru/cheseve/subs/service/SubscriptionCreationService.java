package ru.cheseve.subs.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.cheseve.subs.crm.CrmClient;
import ru.cheseve.subs.dto.subscription.SubscriptionRequestDTO;
import ru.cheseve.subs.dto.subscription.SubscriptionResponseDTO;
import ru.cheseve.subs.exception.CustomerNotFoundException;
import ru.cheseve.subs.exception.ProductNotFoundException;
import ru.cheseve.subs.exception.SubscriptionAlreadyExistsException;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Service
public class SubscriptionCreationService {
    CrmClient crmClient;
    SubscriptionService subscriptionService;

    public SubscriptionResponseDTO create(SubscriptionRequestDTO requestDTO) {
        log.debug(
                "Create subscription started: customerId={}, productId={}",
                requestDTO.customerId(),
                requestDTO.productId()
        );
        if (subscriptionService.existsByCustomerIdAndProductIdAndEventType(requestDTO)) {
            throw new SubscriptionAlreadyExistsException(
                    "Subscription with customerId=%d, productId=%d, eventType=%s".formatted(
                            requestDTO.customerId(),
                            requestDTO.productId(),
                            requestDTO.eventType().name()
                    ));
        }

        if (!crmClient.customerExistsById(requestDTO.customerId())) {
            throw new CustomerNotFoundException(requestDTO.customerId());
        }

        if (!crmClient.productExistsById(requestDTO.productId())) {
            throw new ProductNotFoundException(requestDTO.productId());
        }

        return subscriptionService.createSubscription(requestDTO);
    }
}