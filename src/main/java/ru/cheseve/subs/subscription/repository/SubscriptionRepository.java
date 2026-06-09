package ru.cheseve.subs.subscription.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.cheseve.subs.subscription.entity.Subscription;
import ru.cheseve.subs.subscription.enums.EventType;

import java.time.Instant;
import java.util.List;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long>, JpaSpecificationExecutor<Subscription> {
    boolean existsByCustomerIdAndProductIdAndEventType(
            Long customerId, Long productId, EventType eventType);

    @Modifying
    @Query(value = """
            insert into subscriptions(customer_id, product_id, event_type, created_at)
            select customer_ids.customer_id, :productId, :eventType, :createdAt
            from unnest(cast(:customerIds as bigint[])) as customer_ids(customer_id)
            on conflict (customer_id, product_id, event_type) do nothing
            """,
    nativeQuery = true)
    int insertSubscriptions(
            @Param("customerIds") Long[] customerIds,
            @Param("productId") Long productId,
            @Param("eventType") String eventType,
            @Param("createdAt") Instant createdAt
    );

    @Query("""
            select s.customerId from Subscription s
            where s.productId = :productId
            and s.eventType = :eventType
            """)
    List<Long> findCustomerIdsByProductIdAndEventType(Long productId, EventType eventType);

}
