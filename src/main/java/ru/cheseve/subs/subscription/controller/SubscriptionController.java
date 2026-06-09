package ru.cheseve.subs.subscription.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.cheseve.subs.dto.PageResponse;
import ru.cheseve.subs.subscription.dto.SubscriptionFilterDTO;
import ru.cheseve.subs.subscription.dto.SubscriptionPatchRequest;
import ru.cheseve.subs.subscription.dto.SubscriptionRequest;
import ru.cheseve.subs.subscription.dto.SubscriptionResponse;
import ru.cheseve.subs.subscription.service.SubscriptionCreationService;
import ru.cheseve.subs.subscription.service.SubscriptionService;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@RequestMapping("/api/subscriptions")
@Validated
@RestController
public class SubscriptionController {

    SubscriptionService service;
    SubscriptionCreationService creationService;

    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionResponse> getSubscription(@PathVariable Long id) {
        log.info("GET /api/subscriptions/{}", id);
        return ResponseEntity.ok(service.getSubscription(id));
    }

    @GetMapping
    public ResponseEntity<PageResponse<SubscriptionResponse>> getAllSubscriptions(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @ModelAttribute SubscriptionFilterDTO filter) {
        log.info("GET /api/subscriptions, page={}, size={}, filtered={}",
                page,
                size,
                !filter.isEmpty());
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(service.getAllSubscriptions(filter, pageable));
    }

    @PostMapping
    public ResponseEntity<SubscriptionResponse> createSubscription(
            @RequestBody @Valid SubscriptionRequest request) {
        log.info("POST /api/subscriptions");
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creationService.create(request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SubscriptionResponse> changeSubscriptionEventType(
            @PathVariable Long id,
            @RequestBody @Valid SubscriptionPatchRequest request) {
        log.info("PATCH /api/subscriptions/{}", id);
        return ResponseEntity.ok(service.changeSubscriptionEventType(request, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubscription(@PathVariable Long id) {
        log.info("DELETE /api/subscriptions/{}", id);
        service.deleteSubscription(id);
        return ResponseEntity
                .noContent()
                .build();
    }
}