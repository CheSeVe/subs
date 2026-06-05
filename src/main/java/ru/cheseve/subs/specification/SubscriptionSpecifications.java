package ru.cheseve.subs.specification;

import org.springframework.data.jpa.domain.Specification;
import ru.cheseve.subs.dto.subscription.SubscriptionFilterDTO;
import ru.cheseve.subs.entity.Subscription;
import ru.cheseve.subs.enums.EventType;

import java.time.Instant;

public class SubscriptionSpecifications {
    private SubscriptionSpecifications() {
    }

    public static Specification<Subscription> hasCustomerId(Long customerId) {
        return customerId == null
                ? Specification.unrestricted()
                : (root, query, cb) ->
                cb.equal(root.get("customerId"), customerId);
    }

    public static Specification<Subscription> hasProductId(Long productId) {
        return productId == null
                ? Specification.unrestricted()
                : (root, query, cb) ->
                cb.equal(root.get("productId"), productId);
    }

    public static Specification<Subscription> hasEventType(EventType eventType) {
        return eventType == null
                ? Specification.unrestricted()
                : (root, query, cb) ->
                cb.equal(root.get("eventType"), eventType);
    }

    public static Specification<Subscription> createdFrom(Instant from) {
        return from == null
                ? Specification.unrestricted()
                : (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    public static Specification<Subscription> createdTo(Instant to) {
        return to == null
                ? Specification.unrestricted()
                : (root, query, cb) ->
                cb.lessThanOrEqualTo(root.get("createdAt"), to);
    }

    public static Specification<Subscription> withFilter(SubscriptionFilterDTO filter) {
        if (filter == null) {
            return Specification.unrestricted();
        }

        return Specification.<Subscription>unrestricted()
                .and(hasCustomerId(filter.customerId()))
                .and(hasProductId(filter.productId()))
                .and(hasEventType(filter.eventType()))
                .and(createdFrom(filter.createdFrom()))
                .and(createdTo(filter.createdTo()));
    }
}
