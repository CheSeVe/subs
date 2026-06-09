CREATE SEQUENCE IF NOT EXISTS subscriptions_seq
    START WITH 1 INCREMENT BY 50;

CREATE TABLE subscriptions
(
    id          BIGINT PRIMARY KEY DEFAULT nextval('subscriptions_seq'),
    customer_id BIGINT      NOT NULL,
    product_id  BIGINT      NOT NULL,
    event_type  VARCHAR(50) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_subscription UNIQUE (customer_id, product_id, event_type)
);


CREATE INDEX idx_subscriptions_customer_id
    ON subscriptions (customer_id);

CREATE INDEX idx_subscriptions_product_id
    ON subscriptions (product_id);

CREATE INDEX idx_subscriptions_created_at
    ON subscriptions (created_at);