package com.webflux.bank.bankaccount.domain.customer;

import com.webflux.bank.bankaccount.common.exception.ResourceNotFoundException;
import com.webflux.bank.bankaccount.domain.customer.dto.CustomerDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Component
public class CustomerWfClient {
    private WebClient webClient;

    public CustomerWfClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl("http://ms-webflux-customer")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                //   .defaultUriVariables(Collections.singletonMap("url", "http://MS-CUSTOMER/ms-customer/api/v1/customers"))
                .build();
    }


    public Mono<CustomerDto> findCustomerById(String customerUuid) {
        return webClient.method(HttpMethod.GET).uri("/customer-service/api/v1/customers/{customerUuid}", customerUuid)
                .retrieve()
                .bodyToMono(CustomerDto.class)
                .onErrorMap(WebClientResponseException.NotFound.class, ex ->
                        new ResourceNotFoundException("Customer not found with UUID: " + customerUuid)
                );
    }
}
