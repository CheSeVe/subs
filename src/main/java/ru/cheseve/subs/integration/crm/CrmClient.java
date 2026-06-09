package ru.cheseve.subs.integration.crm;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import ru.cheseve.subs.integration.crm.dto.CustomerResponse;
import ru.cheseve.subs.integration.crm.dto.ProductResponse;
import ru.cheseve.subs.integration.crm.exception.CrmClientException;

import java.util.Optional;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Component
public class CrmClient {

    RestClient crmRestClient;

    public CrmClient(@Qualifier("crmRestClient") RestClient crmRestClient) {
        this.crmRestClient = crmRestClient;
    }

    public boolean customerExistsById(Long id) {
        return findCustomerById(id).isPresent();
    }

    public boolean productExistsById(Long id) {
        return findProductById(id).isPresent();
    }

    private Optional<CustomerResponse> findCustomerById(Long id) {
        log.debug("CRM request: find customer by id={}", id);

        try {
            CustomerResponse response =  crmRestClient.get()
                    .uri("/api/customers/{id}", id)
                    .retrieve()
                    .body(CustomerResponse.class);

            log.debug("CRM customer found: id={}", id);
            return Optional.ofNullable(response);
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        } catch (RestClientException ex) {
            throw new CrmClientException("Failed to find customer with id=" + id, ex);
        }
    }

    private Optional<ProductResponse> findProductById(Long id) {
        log.debug("CRM request: find product by id={}", id);
        try {
            ProductResponse response =  crmRestClient.get()
                    .uri("/api/products/{id}", id)
                    .retrieve()
                    .body(ProductResponse.class);

            log.debug("CRM product found: id={}", id);
            return Optional.ofNullable(response);
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        } catch (RestClientException ex) {
            throw new CrmClientException("Failed to find product with id=" + id, ex);
        }
    }
}
