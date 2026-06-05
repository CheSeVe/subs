package ru.cheseve.subs.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import ru.cheseve.subs.entity.Subscription;
import ru.cheseve.subs.enums.EventType;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long>, JpaSpecificationExecutor<Subscription> {
    boolean existsByCustomerIdAndProductIdAndEventType(
            Long customerId, Long productId, EventType eventType);
}
