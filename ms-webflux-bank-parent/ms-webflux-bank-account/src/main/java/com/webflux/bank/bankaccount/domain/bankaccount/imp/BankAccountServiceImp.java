package com.webflux.bank.bankaccount.domain.bankaccount.imp;

import com.google.common.base.CaseFormat;
import com.webflux.bank.bankaccount.common.exception.BusinessException;
import com.webflux.bank.bankaccount.common.exception.ResourceNotFoundException;
import com.webflux.bank.bankaccount.domain.bankaccount.BankAccountEntity;
import com.webflux.bank.bankaccount.domain.bankaccount.BankAccountEntityRepository;
import com.webflux.bank.bankaccount.domain.bankaccount.BankAccountService;
import com.webflux.bank.bankaccount.domain.bankaccount.dto.BankAccountDto;
import com.webflux.bank.bankaccount.domain.bankaccount.dto.CreateBankAccountDto;
import com.webflux.bank.bankaccount.domain.bankaccount.dto.UpdateBankAccountDto;
import com.webflux.bank.bankaccount.domain.bankaccount.mapper.BankAccountEntityMapper;
import com.webflux.bank.bankaccount.domain.bankaccount.mapper.CreateBankAccountEntityMapper;
import com.webflux.bank.bankaccount.domain.bankaccount.mapper.UpdateBankAccountEntityMapper;
import com.webflux.bank.bankaccount.domain.customer.CustomerWfClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Transactional
@Service
@RequiredArgsConstructor
public class BankAccountServiceImp implements BankAccountService {
    private final CustomerWfClient customerWfClient;
    private final BankAccountEntityRepository repository;
    private final CreateBankAccountEntityMapper createEntityMapper;
    private final UpdateBankAccountEntityMapper updateEntityMapper;
    private final BankAccountEntityMapper entityMapper;

    private final String MAIN_ENTITY = CaseFormat.UPPER_CAMEL.to(CaseFormat.UPPER_UNDERSCORE, BankAccountEntity.class.getSimpleName());

    @Override
    public Mono<BankAccountDto> create(CreateBankAccountDto dto) {
        return customerWfClient.findCustomerById(dto.customerUuid())
                .flatMap(customerDto -> {
                    log.info("Customer found: {}", customerDto);
                    return repository.findByBankAndAccountNumber(dto.bank(), dto.accountNumber())
                            .flatMap(existingEntity ->
                                    Mono.error(new BusinessException(MAIN_ENTITY,
                                            "BankAccount already exists with bank: " + dto.bank().name() + " and account number: " + dto.accountNumber(),
                                            HttpStatus.CONFLICT))
                            )
                            .switchIfEmpty(
                                    Mono.defer(() -> {
                                        BankAccountEntity newEntity = createEntityMapper.toEntity(dto);
                                        return repository.save(newEntity);
                                    })
                            )
                            .cast(BankAccountEntity.class)
                            .map(entityMapper::toDto);
                });
    }

    @Override
    public Flux<BankAccountDto> findAll() {
        return repository.findAll()
                .map(entityMapper::toDto);
    }

    @Override
    public Mono<BankAccountDto> findByTransactionUuid(String id) {
        return findEntityByUuid(id)
                .map(entityMapper::toDto);
    }

    @Override
    public Mono<BankAccountDto> update(String uuid, UpdateBankAccountDto dto) {
        return findEntityByUuid(uuid)
                .doOnNext(existingEntity -> updateEntityMapper.partialUpdate(dto, existingEntity))
                .flatMap(repository::save)
                .map(entityMapper::toDto);
    }

    @Override
    public Mono<Void> delete(String uuid) {
        return findEntityByUuid(uuid)
                .flatMap(repository::delete);
    }

    private Mono<BankAccountEntity> findEntityByUuid(String id) {
        return repository.findByTransactionUuid(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Customer not found with id: " + id)));
    }
}
