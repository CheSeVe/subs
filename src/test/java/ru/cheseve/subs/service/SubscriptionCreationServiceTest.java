package ru.cheseve.subs.service;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.cheseve.subs.integration.crm.CrmClient;
import ru.cheseve.subs.subscription.dto.SubscriptionRequest;
import ru.cheseve.subs.subscription.dto.SubscriptionResponse;
import ru.cheseve.subs.subscription.enums.EventType;
import ru.cheseve.subs.subscription.exception.CustomerNotFoundException;
import ru.cheseve.subs.subscription.exception.ProductNotFoundException;
import ru.cheseve.subs.subscription.exception.SubscriptionAlreadyExistsException;
import ru.cheseve.subs.subscription.service.SubscriptionCreationService;
import ru.cheseve.subs.subscription.service.SubscriptionService;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@FieldDefaults(level = AccessLevel.PRIVATE)
@ExtendWith(MockitoExtension.class)
class SubscriptionCreationServiceTest {
    @Mock
    CrmClient crmClient;
    @Mock
    SubscriptionService subscriptionService;

    @InjectMocks
    SubscriptionCreationService service;

    @Test
    void create_existingIds_createsSubscription() {
        var request = new SubscriptionRequest(1L, 2L, EventType.PRICE_CHANGED);
        var response = new SubscriptionResponse(10L, 1L, 2L, EventType.PRICE_CHANGED, Instant.parse("2026-01-01T00:00:00Z"));

        when(subscriptionService.existsByCustomerIdAndProductIdAndEventType(request)).thenReturn(false);
        when(crmClient.customerExistsById(1L)).thenReturn(true);
        when(crmClient.productExistsById(2L)).thenReturn(true);
        when(subscriptionService.createSubscription(request)).thenReturn(response);

        var result = service.create(request);

        assertEquals(response, result);

        verify(subscriptionService).existsByCustomerIdAndProductIdAndEventType(request);
        verify(crmClient).customerExistsById(1L);
        verify(crmClient).productExistsById(2L);
        verify(subscriptionService).createSubscription(request);
        verifyNoMoreInteractions(crmClient, subscriptionService);
    }

    @Test
    void create_conflictSubscription_throwsAlreadyExists() {
        var request = new SubscriptionRequest(1L, 2L, EventType.PRICE_CHANGED);

        when(subscriptionService.existsByCustomerIdAndProductIdAndEventType(request)).thenReturn(true);

        assertThrows(SubscriptionAlreadyExistsException.class, () -> service.create(request));
        verify(subscriptionService).existsByCustomerIdAndProductIdAndEventType(request);
        verifyNoMoreInteractions(subscriptionService);
        verifyNoInteractions(crmClient);
    }

    @Test
    void create_customerDoesNotExist_throwsCustomerNotFound() {
        var request = new SubscriptionRequest(1L, 2L, EventType.PRICE_CHANGED);


        when(subscriptionService.existsByCustomerIdAndProductIdAndEventType(request)).thenReturn(false);
        when(crmClient.customerExistsById(1L)).thenReturn(false);

        assertThrows(CustomerNotFoundException.class, () -> service.create(request));
        verify(subscriptionService).existsByCustomerIdAndProductIdAndEventType(request);
        verify(crmClient).customerExistsById(1L);
        verifyNoMoreInteractions(crmClient, subscriptionService);
    }

    @Test
    void create_productDoesNotExist_throwsProductNotFound() {
        var request = new SubscriptionRequest(1L, 2L, EventType.PRICE_CHANGED);

        when(subscriptionService.existsByCustomerIdAndProductIdAndEventType(request)).thenReturn(false);
        when(crmClient.customerExistsById(1L)).thenReturn(true);
        when(crmClient.productExistsById(2L)).thenReturn(false);

        assertThrows(ProductNotFoundException.class, () -> service.create(request));

        verify(subscriptionService).existsByCustomerIdAndProductIdAndEventType(request);
        verify(crmClient).customerExistsById(1L);
        verify(crmClient).productExistsById(2L);
        verifyNoMoreInteractions(crmClient, subscriptionService);
    }
}
