package com.webflux.bank.customer.domain.customer;

import com.webflux.bank.customer.domain.customer.dto.CreateCustomerDto;
import com.webflux.bank.customer.domain.customer.dto.CustomerDto;
import com.webflux.bank.customer.domain.customer.dto.UpdateCustomerDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface CustomerService {
    Mono<CustomerDto> create(CreateCustomerDto dto);
    Flux<CustomerDto> findAll();
    Mono<CustomerDto> findByTransactionUuid(String id);
    Mono<CustomerDto> update(String id, UpdateCustomerDto dto);
    Mono<Void> delete(String id);
}
