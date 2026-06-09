package ru.cheseve.subs.subscription.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.cheseve.subs.kafka.NotificationCommandKafkaProducer;
import ru.cheseve.subs.kafka.NotificationCommandMessage;
import ru.cheseve.subs.kafka.ProductEventMessage;
import ru.cheseve.subs.subscription.config.SubscriptionDefaultsProperties;
import ru.cheseve.subs.dto.PageResponse;
import ru.cheseve.subs.subscription.dto.*;
import ru.cheseve.subs.subscription.entity.Subscription;
import ru.cheseve.subs.subscription.enums.EventType;
import ru.cheseve.subs.subscription.exception.EmptyCustomerIdsException;
import ru.cheseve.subs.subscription.exception.SubscriptionAlreadyExistsException;
import ru.cheseve.subs.subscription.exception.SubscriptionNotFoundException;
import ru.cheseve.subs.subscription.mapper.SubscriptionMapper;
import ru.cheseve.subs.subscription.repository.SubscriptionRepository;
import ru.cheseve.subs.subscription.specification.SubscriptionSpecifications;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Service
public class SubscriptionService {

    SubscriptionRepository repository;
    SubscriptionMapper mapper;
    SubscriptionDefaultsProperties properties;
    NotificationCommandKafkaProducer producer;

    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscription(Long id) {
        log.debug("getSubscription id={}", id);

        Subscription subscription = getSubscriptionOrThrow(id);
        return mapper.toResponse(subscription);
    }

    @Transactional(readOnly = true)
    public PageResponse<SubscriptionResponse> getAllSubscriptions(
            SubscriptionFilterDTO filter,
            Pageable pageable
    ) {
        log.debug("getAllSubscriptions page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<SubscriptionResponse> subscriptionPage = repository
                .findAll(SubscriptionSpecifications.withFilter(filter), pageable)
                .map(mapper::toResponse);

        return PageResponse.from(subscriptionPage);
    }

    @Transactional
    public SubscriptionResponse createSubscription(SubscriptionRequest request) {
        try {
            Subscription subscription = repository.save(mapper.toEntity(request));

            log.debug("createSubscription - created id={}", subscription.getId());
            return mapper.toResponse(subscription);
        } catch (DataIntegrityViolationException ex) {
            throw new SubscriptionAlreadyExistsException("Subscription with customerId=%d, productId=%d, eventType=%s already exists"
                    .formatted(
                            request.customerId(),
                            request.productId(),
                            request.eventType().name()
                    ));
        }
    }

    @Transactional
    public CreateProductSubscriptionsResponse createForProduct(Long productId, CreateProductSubscriptionsRequest request) {
        Long[] customerIdsArray = normalizeCustomersIds(request);

        if (customerIdsArray.length == 0) {
            throw new EmptyCustomerIdsException("Customer ids must not be empty");
        }

        EventType eventType = properties.defaultEventType();

        int insertedCount = repository.insertSubscriptions(
                customerIdsArray,
                productId,
                eventType.name(),
                Instant.now());

        return new CreateProductSubscriptionsResponse(
                request.customerIds().size(),
                insertedCount,
                customerIdsArray.length - insertedCount,
                eventType);
    }

    @Transactional
    public SubscriptionResponse changeSubscriptionEventType(SubscriptionPatchRequest patchRequest, Long id) {
        log.debug("changeSubscriptionEventType id={}", id);
        Subscription subscription = getSubscriptionOrThrow(id);

        subscription.setEventType(patchRequest.eventType());

        return mapper.toResponse(subscription);
    }

    @Transactional
    public void deleteSubscription(Long id) {
        log.debug("deleteSubscription id={}", id);
        Subscription subscription = getSubscriptionOrThrow(id);

        repository.delete(subscription);
    }

    @Transactional(readOnly = true)
    public void handleProductEvent(ProductEventMessage event) {
        repository.findCustomerIdsByProductIdAndEventType(
                        event.productId(),
                        event.eventType()
                ).stream()
                .map(customerId -> createNotificationCommand(event, customerId))
                .forEach(producer::send);
    }

    public boolean existsByCustomerIdAndProductIdAndEventType(
            SubscriptionRequest request) {
        return repository.existsByCustomerIdAndProductIdAndEventType(
                request.customerId(), request.productId(), request.eventType());
    }

    private Subscription getSubscriptionOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new SubscriptionNotFoundException(id));
    }

    private Long[] normalizeCustomersIds(CreateProductSubscriptionsRequest request) {
        if (request == null || request.customerIds() == null) {
            throw new EmptyCustomerIdsException("Customer ids must not be empty");
        }

        return request.customerIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .toArray(Long[]::new);
    }

    private NotificationCommandMessage createNotificationCommand(ProductEventMessage event, Long customerId) {
        return new NotificationCommandMessage(
                UUID.randomUUID(),
                event.eventId(),
                customerId,
                event.productId(),
                event.eventType(),
                event.occurredAt(),
                Instant.now()
        );
    }
}


















