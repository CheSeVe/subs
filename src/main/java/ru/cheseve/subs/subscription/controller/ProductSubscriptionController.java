package ru.cheseve.subs.subscription.controller;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.cheseve.subs.subscription.dto.CreateProductSubscriptionsRequest;
import ru.cheseve.subs.subscription.dto.CreateProductSubscriptionsResponse;
import ru.cheseve.subs.subscription.dto.SubscriptionResponse;
import ru.cheseve.subs.subscription.service.SubscriptionService;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@RequestMapping("/api/products/{productId}/subscriptions")
@RestController
public class ProductSubscriptionController {

    SubscriptionService subscriptionService;

    @PostMapping
    public ResponseEntity<CreateProductSubscriptionsResponse> createForProduct(
            @PathVariable Long productId,
            @RequestBody @Valid CreateProductSubscriptionsRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(subscriptionService.createForProduct(productId, request));
    }
}
