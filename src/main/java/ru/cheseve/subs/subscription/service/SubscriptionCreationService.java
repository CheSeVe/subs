package ru.cheseve.subs.subscription.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.cheseve.subs.integration.crm.CrmClient;
import ru.cheseve.subs.subscription.dto.SubscriptionRequest;
import ru.cheseve.subs.subscription.dto.SubscriptionResponse;
import ru.cheseve.subs.subscription.exception.CustomerNotFoundException;
import ru.cheseve.subs.subscription.exception.ProductNotFoundException;
import ru.cheseve.subs.subscription.exception.SubscriptionAlreadyExistsException;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Service
public class SubscriptionCreationService {
    CrmClient crmClient;
    SubscriptionService subscriptionService;

    public SubscriptionResponse create(SubscriptionRequest request) {
        log.debug(
                "Create subscription started: customerId={}, productId={}",
                request.customerId(),
                request.productId()
        );
        if (subscriptionService.existsByCustomerIdAndProductIdAndEventType(request)) {
            throw new SubscriptionAlreadyExistsException(
                    "Subscription with customerId=%d, productId=%d, eventType=%s".formatted(
                            request.customerId(),
                            request.productId(),
                            request.eventType().name()
                    ));
        }

        if (!crmClient.customerExistsById(request.customerId())) {
            throw new CustomerNotFoundException(request.customerId());
        }

        if (!crmClient.productExistsById(request.productId())) {
            throw new ProductNotFoundException(request.productId());
        }

        return subscriptionService.createSubscription(request);
    }
}