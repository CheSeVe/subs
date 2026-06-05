package ru.cheseve.subs.service;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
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

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@FieldDefaults(level = AccessLevel.PRIVATE)
@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    SubscriptionRepository repository;
    @Mock
    SubscriptionMapper mapper;

    @InjectMocks
    SubscriptionService service;

    Subscription subscription;

    @BeforeEach
    void setUp() {
        subscription = Subscription.builder()
                .id(1L)
                .customerId(2L)
                .productId(3L)
                .eventType(EventType.PRICE_CHANGED)
                .createdAt(Instant.parse("2026-01-01T00:00:00Z"))
                .build();
    }

    @Test
    void getSubscription_existingId_returnsResponse() {
        var expectedResponse = new SubscriptionResponseDTO(
                subscription.getId(),
                subscription.getCustomerId(),
                subscription.getProductId(),
                subscription.getEventType(),
                subscription.getCreatedAt());

        when(repository.findById(1L)).thenReturn(Optional.of(subscription));
        when(mapper.toResponse(subscription)).thenReturn(expectedResponse);

        var result = service.getSubscription(1L);

        assertEquals(expectedResponse, result);
        verify(repository).findById(1L);
        verify(mapper).toResponse(subscription);
        verifyNoMoreInteractions(repository, mapper);
    }

    @Test
    void getSubscription_notExistingId_throwsNotFound() {

        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(SubscriptionNotFoundException.class, () -> service.getSubscription(1L));

        verify(repository).findById(1L);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(mapper);
    }

    @Test
    void getAllSubscriptions_returnsPageResponse() {
        var filter = new SubscriptionFilterDTO(null, null, null, null, null);
        var pageable = PageRequest.of(0, 10);
        var page = new PageImpl<>(List.of(subscription), pageable, 1);
        var expectedResponse = new SubscriptionResponseDTO(
                subscription.getId(),
                subscription.getCustomerId(),
                subscription.getProductId(),
                subscription.getEventType(),
                subscription.getCreatedAt());

        when(repository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(mapper.toResponse(subscription)).thenReturn(expectedResponse);

        var result = service.getAllSubscriptions(filter, pageable);

        assertEquals(1, result.content().size());
        assertEquals(expectedResponse, result.content().getFirst());
        verify(repository).findAll(any(Specification.class), eq(pageable));
        verify(mapper).toResponse(subscription);
        verifyNoMoreInteractions(mapper, repository);
    }

    @Test
    void createSubscription_returnsResponse() {
        var request = new SubscriptionRequestDTO(2L, 3L, EventType.PRICE_CHANGED);
        var noIdSubscription = Subscription.builder()
                .customerId(2L)
                .productId(3L)
                .eventType(EventType.PRICE_CHANGED)
                .createdAt(subscription.getCreatedAt())
                .build();
        var expectedResponse = new SubscriptionResponseDTO(
                subscription.getId(),
                subscription.getCustomerId(),
                subscription.getProductId(),
                subscription.getEventType(),
                subscription.getCreatedAt());
        when(mapper.toEntity(request)).thenReturn(noIdSubscription);
        when(repository.save(noIdSubscription)).thenReturn(subscription);
        when(mapper.toResponse(subscription)).thenReturn(expectedResponse);

        var result = service.createSubscription(request);

        assertEquals(expectedResponse, result);
        verify(mapper).toEntity(request);
        verify(repository).save(noIdSubscription);
        verify(mapper).toResponse(subscription);
        verifyNoMoreInteractions(mapper, repository);
    }

    @Test
    void createSubscription_existingSubscription_throwsAlreadyExists() {
        var request = new SubscriptionRequestDTO(2L, 3L, EventType.PRICE_CHANGED);
        var noIdSubscription = Subscription.builder()
                .customerId(2L)
                .productId(3L)
                .eventType(EventType.PRICE_CHANGED)
                .createdAt(subscription.getCreatedAt())
                .build();

        when(mapper.toEntity(request)).thenReturn(noIdSubscription);
        when(repository.save(noIdSubscription)).thenThrow(DataIntegrityViolationException.class);

        assertThrows(SubscriptionAlreadyExistsException.class, () -> service.createSubscription(request));
        verify(mapper).toEntity(request);
        verify(repository).save(noIdSubscription);
        verifyNoMoreInteractions(mapper, repository);
    }

    @Test
    void changeSubscriptionEventType_existingId_returnsResponse() {
        var request = new SubscriptionPatchRequest(EventType.PRODUCT_AVAILABLE);
        var expectedResponse = new SubscriptionResponseDTO(
                1L, 2L, 3L, EventType.PRODUCT_AVAILABLE, subscription.getCreatedAt());
        when(repository.findById(1L)).thenReturn(Optional.of(subscription));
        when(mapper.toResponse(argThat(sub -> sub.getEventType() == EventType.PRODUCT_AVAILABLE)))
                .thenReturn(expectedResponse);

        var result = service.changeSubscriptionEventType(request, 1L);

        assertEquals(expectedResponse, result);
        verify(repository).findById(1L);
        verify(mapper).toResponse(argThat(sub -> sub.getEventType() == EventType.PRODUCT_AVAILABLE));
        verifyNoMoreInteractions(repository, mapper);
    }

    @Test
    void changeSubscriptionEventType_notExistingId_throwsNotFound() {
        var request = new SubscriptionPatchRequest(EventType.PRODUCT_AVAILABLE);
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(SubscriptionNotFoundException.class, () -> service.changeSubscriptionEventType(request, 1L));
        verify(repository).findById(1L);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(mapper);
    }

    @Test
    void deleteSubscription_existingId_deletes() {
        when(repository.findById(1L)).thenReturn(Optional.of(subscription));

        service.deleteSubscription(1L);

        verify(repository).delete(subscription);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(mapper);
    }

    @Test
    void deleteSubscription_notExistingId_throwsNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(SubscriptionNotFoundException.class, () -> service.deleteSubscription(1L));

        verify(repository).findById(1L);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(mapper);
    }
}
