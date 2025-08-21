package com.diesgut.bank.service.imp;

import com.diesgut.bank.model.AccountMovement;
import com.diesgut.bank.model.Customer;
import com.diesgut.bank.model.OperationType;
import com.diesgut.bank.repositories.AccountMovementRepository;
import com.diesgut.bank.service.IDataGeneratorService;
import com.github.javafaker.Faker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

@Slf4j
@Service
public class DataGeneratorService implements IDataGeneratorService {

    private final AccountMovementRepository accountMovementRepository;
    private final ReactiveMongoTemplate reactiveMongoTemplate;

    public DataGeneratorService(AccountMovementRepository accountMovementRepository, ReactiveMongoTemplate reactiveMongoTemplate) {
        this.accountMovementRepository = accountMovementRepository;
        this.reactiveMongoTemplate = reactiveMongoTemplate;
    }

    public void deleteData(){
        log.debug("Deleting data");
        reactiveMongoTemplate.dropCollection(AccountMovement.class)
                .subscribe();
    }

    public void generateData() {
        Faker faker = new Faker();
        log.debug("Generating data");
        List<OperationType> OPERATION_TYPES = Arrays.asList(OperationType.SALARY_DEPOSIT_OPERATION_TYPE, OperationType.CTS_DEPOSIT_OPERATION_TYPE, OperationType.RETIRO_OPERATION_TYPE);

        Flux<AccountMovement> flux = Flux.fromStream(() ->
                IntStream.range(1, 100)
                        .mapToObj(i -> {
                            Customer customer = Customer.builder()
                                    .code(faker.code().gtin8())
                                    .firstName(faker.name().firstName())
                                    .lastName(faker.name().lastName())
                                    .email(faker.internet().emailAddress())
                                    .build();

                            return AccountMovement.builder()
                                    .customer(customer)
                                    .operationType(OPERATION_TYPES.get(faker.random().nextInt(OPERATION_TYPES.size())))
                                    .accountMovementId(Long.valueOf(i))
                                    .totalBalance(new BigDecimal(faker.number().randomNumber()))
                                    .availableBalance(new BigDecimal(faker.number().randomNumber()))
                                    .accountingBalance(new BigDecimal(faker.number().randomNumber()))
                                    .movementAmount(new BigDecimal(faker.number().randomNumber()))
                                    .build();
                        })
        );
/*
        flux.map(accountMovementRepository::save)
                .subscribe(accountMovement -> log.debug("AccountMovement: {}", accountMovement));
        // accountMovement es Mono<AccountMovement>
*/
        flux.flatMap(accountMovementRepository::save)
                .subscribe(accountMovement -> log.debug("AccountMovement: {}", accountMovement));
        // accountMovement es AccountMovement
    }
}
