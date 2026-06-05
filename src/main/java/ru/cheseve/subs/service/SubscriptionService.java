package ru.cheseve.subs.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.cheseve.subs.dto.PageResponseDTO;
import ru.cheseve.subs.dto.subscription.SubscriptionFilterDTO;
import ru.cheseve.subs.dto.subscription.SubscriptionPatchRequest;
import ru.cheseve.subs.dto.subscription.SubscriptionRequestDTO;
import ru.cheseve.subs.dto.subscription.SubscriptionResponseDTO;
import ru.cheseve.subs.entity.Subscription;
import ru.cheseve.subs.enums.EventType;
import ru.cheseve.subs.exception.SubscriptionAlreadyExistsException;
import ru.cheseve.subs.exception.SubscriptionNotFoundException;
import ru.cheseve.subs.mapper.SubscriptionMapper;
import ru.cheseve.subs.repository.SubscriptionRepository;
import ru.cheseve.subs.specification.SubscriptionSpecifications;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Service
public class SubscriptionService {

    SubscriptionRepository repository;
    SubscriptionMapper mapper;

    @Transactional(readOnly = true)
    public SubscriptionResponseDTO getSubscription(Long id) {
        log.debug("getSubscription id={}", id);

        Subscription subscription = getSubscriptionOrThrow(id);
        return mapper.toResponse(subscription);
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<SubscriptionResponseDTO> getAllSubscriptions(
            SubscriptionFilterDTO filter,
            Pageable pageable
    ) {
        log.debug("getAllSubscriptions page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<SubscriptionResponseDTO> subscriptionPage = repository
                .findAll(SubscriptionSpecifications.withFilter(filter), pageable)
                .map(mapper::toResponse);

        return PageResponseDTO.from(subscriptionPage);
    }

    @Transactional
    public SubscriptionResponseDTO createSubscription(SubscriptionRequestDTO requestDTO) {
        try {
            Subscription subscription = repository.save(mapper.toEntity(requestDTO));

            log.debug("createSubscription - created id={}", subscription.getId());
            return mapper.toResponse(subscription);
        } catch (DataIntegrityViolationException ex) {
            throw new SubscriptionAlreadyExistsException("Subscription with customerId=%d, productId=%d, eventType=%s already exists"
                    .formatted(
                            requestDTO.customerId(),
                            requestDTO.productId(),
                            requestDTO.eventType().name()
                    ));
        }
    }

    @Transactional
    public SubscriptionResponseDTO changeSubscriptionEventType(SubscriptionPatchRequest patchRequest, Long id) {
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

    public boolean existsByCustomerIdAndProductIdAndEventType(
            SubscriptionRequestDTO requestDTO) {
        return repository.existsByCustomerIdAndProductIdAndEventType(
                requestDTO.customerId(), requestDTO.productId(), requestDTO.eventType());
    }

    private Subscription getSubscriptionOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new SubscriptionNotFoundException(id));
    }
}


















