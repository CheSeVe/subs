package ru.cheseve.subs.controller;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.http.Fault;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;
import ru.cheseve.subs.TestcontainersConfig;

import java.util.stream.Stream;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.hasSize;

@Sql(scripts = "classpath:sql/cleanup.sql",
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "classpath:sql/subscription-test-data.sql",
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@SpringBootTest
@AutoConfigureMockMvc
@ImportTestcontainers(TestcontainersConfig.class)
@EnableWireMock(
        @ConfigureWireMock(name = "crm-api", baseUrlProperties = "crm.base-url")
)
public class SubscriptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @InjectWireMock("crm-api")
    private WireMockServer wireMockServer;

    @Test
    void getSubscription_existingId_returnsSubscription() throws Exception {
        mockMvc.perform(get("/api/subscriptions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.eventType").value("PRICE_CHANGED"))
                .andExpect(jsonPath("$.createdAt").value("2026-01-01T00:00:00Z"));
    }

    @Test
    void getSubscription_notExistingId_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/subscriptions/100"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void getSubscription_invalidId_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/subscriptions/строка"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllSubscriptions_default_returnsPage() throws Exception {
        mockMvc.perform(get("/api/subscriptions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(10)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(11))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @ParameterizedTest
    @MethodSource("invalidPageParams")
    void getAllSubscriptions_invalidPageParams_returnsBadRequest(
            String paramName, String paramValue
    ) throws Exception {
        mockMvc.perform(get("/api/subscriptions")
                        .param(paramName, paramValue))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllSubscriptions_withPagination_returnsPage() throws Exception {
        mockMvc.perform(get("/api/subscriptions")
                        .param("page", "2")
                        .param("size", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(3)))
                .andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.size").value(3))
                .andExpect(jsonPath("$.totalElements").value(11))
                .andExpect(jsonPath("$.totalPages").value(4));
    }

    @Test
    void getAllSubscriptions_filterByCustomerId_returnsPage() throws Exception {
        mockMvc.perform(get("/api/subscriptions")
                        .param("customerId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void getAllSubscriptions_filterByProductId_returnsPage() throws Exception {
        mockMvc.perform(get("/api/subscriptions")
                        .param("productId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(4)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(4))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void getAllSubscriptions_filterByEventType_returnsPage() throws Exception {
        mockMvc.perform(get("/api/subscriptions")
                        .param("eventType", "PRICE_CHANGED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(9)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(9))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void getAllSubscriptions_filterByCreatedFrom_returnsPage() throws Exception {
        mockMvc.perform(get("/api/subscriptions")
                        .param("createdFrom", "2026-01-10T00:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void getAllSubscriptions_filterByCreatedTo_returnsPage() throws Exception {
        mockMvc.perform(get("/api/subscriptions")
                        .param("createdTo", "2026-01-02T12:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void getAllSubscriptions_filterByMultipleParams_returnsPage() throws Exception {
        mockMvc.perform(get("/api/subscriptions")
                        .param("customerId", "3")
                        .param("productId", "5")
                        .param("eventType", "PRODUCT_AVAILABLE")
                        .param("createdFrom", "2026-01-02T12:00:00Z")
                        .param("createdTo", "2026-01-10T12:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void createSubscription_existingIds_returnsSubscription() throws Exception {
        wireMockServer.stubFor(WireMock.get(urlEqualTo("/api/customers/1"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"id": 1, "name": "Иван", "surname": "Иванов", "email": "ivanovivan@test.com"}
                                """)));

        wireMockServer.stubFor(WireMock.get(urlEqualTo("/api/products/5"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"id": 5, "name": "Смартфон", "description": "Новый", "price": "1000.00"}
                                """)));

        mockMvc.perform(post("/api/subscriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId": 1, "productId": 5, "eventType": "PRODUCT_AVAILABLE"}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void createSubscription_notExistingCustomerId_returnsNotFound() throws Exception {
        wireMockServer.stubFor(WireMock.get(urlEqualTo("/api/customers/100"))
                .willReturn(aResponse()
                        .withStatus(404)));

        wireMockServer.stubFor(WireMock.get(urlEqualTo("/api/products/5"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"id": 5, "name": "Смартфон", "description": "Новый", "price": "1000.00"}
                                """)));

        mockMvc.perform(post("/api/subscriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId": 100, "productId": 5, "eventType": "PRODUCT_AVAILABLE"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void createSubscription_notExistingProductId_returnsNotFound() throws Exception {
        wireMockServer.stubFor(WireMock.get(urlEqualTo("/api/customers/1"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"id": 1, "name": "Иван", "surname": "Иванов", "email": "ivanovivan@test.com"}
                                """)));

        wireMockServer.stubFor(WireMock.get(urlEqualTo("/api/products/100"))
                .willReturn(aResponse()
                        .withStatus(404)));

        mockMvc.perform(post("/api/subscriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId": 1, "productId": 100, "eventType": "PRODUCT_AVAILABLE"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void createSubscription_duplicateSubscription_returnsConflict() throws Exception {
        wireMockServer.stubFor(WireMock.get(urlEqualTo("/api/customers/1"))
                .willReturn(aResponse().withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {"id": 1, "name": "Иван", "surname": "Иванов", "email": "ivanovivan@test.com"}
                            """)));

        wireMockServer.stubFor(WireMock.get(urlEqualTo("/api/products/5"))
                .willReturn(aResponse().withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {"id": 1, "name": "Смартфон", "description": "Новый", "price": "1000.00"}
                            """)));

        mockMvc.perform(post("/api/subscriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"customerId": 1, "productId": 1, "eventType": "PRICE_CHANGED"}
                            """))
                .andExpect(status().isConflict());
    }

    @ParameterizedTest
    @MethodSource("invalidCreateSubscriptionRequests")
    void createSubscription_invalidRequest_returnsBadRequest(String requestBody) throws Exception {
                mockMvc.perform(post("/api/subscriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                        .andExpect(status().isBadRequest());
    }

    @Test
    void createSubscription_crmUnavailable_returnsServiceUnavailable() throws Exception {
        wireMockServer.stubFor(WireMock.get(urlEqualTo("/api/customers/1"))
                .willReturn(aResponse()
                        .withFault(Fault.CONNECTION_RESET_BY_PEER)));

        wireMockServer.stubFor(WireMock.get(urlEqualTo("/api/products/5"))
                .willReturn(aResponse()
                        .withFault(Fault.CONNECTION_RESET_BY_PEER)));

        mockMvc.perform(post("/api/subscriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId": 1, "productId": 5, "eventType": "PRODUCT_AVAILABLE"}
                                """))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void changeSubscriptionEventType_validRequest_returnsSubscription() throws Exception {
        mockMvc.perform(patch("/api/subscriptions/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                "eventType": "PRODUCT_OUT_OF_STOCK"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.eventType").value("PRODUCT_OUT_OF_STOCK"))
                .andExpect(jsonPath("$.createdAt").value("2026-01-01T00:00:00Z"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"INVALID_TYPE", "123"})
    void changeSubscriptionEventType_invalidStatus_returnsBadRequest(String eventType) throws Exception {
        String body = """
                {"eventType": %s}
                """.formatted(eventType == null ? "null" : "\"" + eventType + "\"");

        mockMvc.perform(patch("/api/subscriptions/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void changeSubscriptionEventType_notExistingId_returnsNotFound() throws Exception {
        mockMvc.perform(patch("/api/subscriptions/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                "eventType": "PRODUCT_OUT_OF_STOCK"
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteSubscription_existingId_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/subscriptions/1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/subscriptions/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteSubscription_notExistingId_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/subscriptions/100"))
                .andExpect(status().isNotFound());
    }

    static Stream<Arguments> invalidPageParams() {
        return Stream.of(
                Arguments.of("page", "-1"),
                Arguments.of("size", "0"),
                Arguments.of("size", "101")
        );
    }

    static Stream<String> invalidCreateSubscriptionRequests() {
        return Stream.of(
                """
                {"customerId": null, "productId": 1, "eventType": "PRICE_CHANGED"}
                """,
                """
                {"customerId": 1, "productId": null, "eventType": "PRICE_CHANGED"}
                """,
                """
                {"customerId": 1, "productId": 1, "eventType": null}
                """,
                """
                {"customerId": 1, "productId": 1, "eventType": "INVALID_TYPE"}
                """,
                """
                {"productId": 1, "eventType": "PRICE_CHANGED"}
                """,
                """
                {"customerId": 1, "eventType": "PRICE_CHANGED"}
                """
        );
    }
}