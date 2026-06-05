INSERT INTO subscriptions (id, customer_id, product_id, event_type, created_at)
VALUES (1, 1, 1, 'PRICE_CHANGED', '2026-01-01 00:00:00+00'),
       (2, 1, 2, 'PRICE_CHANGED', '2026-01-02 00:00:00+00'),
       (3, 2, 1, 'PRICE_CHANGED', '2026-01-03 00:00:00+00'),
       (4, 2, 3, 'PRICE_CHANGED', '2026-01-04 00:00:00+00'),
       (5, 2, 1, 'PRODUCT_AVAILABLE', '2026-01-05 00:00:00+00'),
       (6, 3, 2, 'PRICE_CHANGED', '2026-01-06 00:00:00+00'),
       (7, 3, 4, 'PRICE_CHANGED', '2026-01-07 00:00:00+00'),
       (8, 3, 5, 'PRICE_CHANGED', '2026-01-08 00:00:00+00'),
       (9, 3, 5, 'PRODUCT_AVAILABLE', '2026-01-09 00:00:00+00'),
       (10, 4, 1, 'PRICE_CHANGED', '2026-01-10 00:00:00+00'),
       (11, 4, 2, 'PRICE_CHANGED', '2026-01-11 00:00:00+00');

SELECT setval('subscriptions_seq', 50);