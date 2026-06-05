package ru.cheseve.subs;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;

public interface TestcontainersConfig {
    @Container
    @ServiceConnection
    PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");
}
