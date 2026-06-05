package ru.cheseve.subs.controller;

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
import ru.cheseve.subs.dto.PageResponseDTO;
import ru.cheseve.subs.dto.subscription.SubscriptionFilterDTO;
import ru.cheseve.subs.dto.subscription.SubscriptionPatchRequest;
import ru.cheseve.subs.dto.subscription.SubscriptionRequestDTO;
import ru.cheseve.subs.dto.subscription.SubscriptionResponseDTO;
import ru.cheseve.subs.service.SubscriptionCreationService;
import ru.cheseve.subs.service.SubscriptionService;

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
    public ResponseEntity<SubscriptionResponseDTO> getSubscription(@PathVariable Long id) {
        log.info("GET /api/subscriptions/{}", id);
        return ResponseEntity.ok(service.getSubscription(id));
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<SubscriptionResponseDTO>> getAllSubscriptions(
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
    public ResponseEntity<SubscriptionResponseDTO> createSubscription(
            @RequestBody @Valid SubscriptionRequestDTO requestDTO) {
        log.info("POST /api/subscriptions");
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creationService.create(requestDTO));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SubscriptionResponseDTO> changeSubscriptionEventType(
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