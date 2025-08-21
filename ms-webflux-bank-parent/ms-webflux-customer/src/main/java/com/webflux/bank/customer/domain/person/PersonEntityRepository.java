package com.webflux.bank.customer.domain.person;

import com.webflux.bank.customer.common.db.BaseRepository;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface PersonEntityRepository extends BaseRepository<PersonEntity, Long> {
    @Query("SELECT * FROM persons WHERE document_type = :documentType AND document_number = :documentNumber")
    Mono<PersonEntity> findByDocumentTypeAndDocumentNumber(
            @Param("documentType") PersonConstants.DocumentType documentType,
            @Param("documentNumber") String documentNumber
    );
}