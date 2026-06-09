package ru.cheseve.subs.subscription.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cheseve.subs.subscription.enums.EventType;

import java.time.Instant;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Entity
@Table(name = "subscriptions")
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "subscriptions_seq")
    @SequenceGenerator(
            name = "subscriptions_seq",
            sequenceName = "subscriptions_seq"
    )
    @Column(name = "id")
    Long id;

    @Column(name = "customer_id", nullable = false)
    Long customerId;

    @Column(name = "product_id", nullable = false)
    Long productId;

    @Setter
    @Column(name = "event_type", nullable = false)
    @Enumerated(value = EnumType.STRING)
    EventType eventType;

    @Column(name = "created_at", nullable = false)
    Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

}
