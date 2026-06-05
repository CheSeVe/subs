package ru.cheseve.subs.crm;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import ru.cheseve.subs.crm.responseDTO.CustomerResponseDTO;
import ru.cheseve.subs.crm.responseDTO.ProductResponseDTO;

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

    private Optional<CustomerResponseDTO> findCustomerById(Long id) {
        log.debug("CRM request: find customer by id={}", id);

        try {
            CustomerResponseDTO response =  crmRestClient.get()
                    .uri("/api/customers/{id}", id)
                    .retrieve()
                    .body(CustomerResponseDTO.class);

            log.debug("CRM customer found: id={}", id);
            return Optional.ofNullable(response);
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        } catch (RestClientException ex) {
            throw new CrmClientException("Failed to find customer with id: " + id, ex);
        }
    }

    private Optional<ProductResponseDTO> findProductById(Long id) {
        log.debug("CRM request: find product by id={}", id);
        try {
            ProductResponseDTO response =  crmRestClient.get()
                    .uri("/api/products/{id}", id)
                    .retrieve()
                    .body(ProductResponseDTO.class);

            log.debug("CRM product found: id={}", id);
            return Optional.ofNullable(response);
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        } catch (RestClientException ex) {
            throw new CrmClientException("Failed to find product with id: " + id, ex);
        }
    }
}
