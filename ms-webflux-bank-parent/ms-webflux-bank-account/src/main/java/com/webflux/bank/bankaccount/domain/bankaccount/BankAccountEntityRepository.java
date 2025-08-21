package com.webflux.bank.bankaccount.domain.bankaccount;

import com.webflux.bank.bankaccount.common.db.BaseRepository;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface BankAccountEntityRepository extends BaseRepository<BankAccountEntity, Long> {
    @Query("SELECT * FROM bank_accounts WHERE bank = :bank AND account_number = :documentNumber")
    Mono<BankAccountEntity> findByBankAndAccountNumber(
            @Param("documentType") BankAccountConstants.Banks bank,
            @Param("documentNumber") String accountNumber
    );
}