package com.webflux.bank.bankaccount.config.db;

import com.webflux.bank.bankaccount.common.db.BaseEntity;
import com.webflux.bank.bankaccount.common.db.BaseRepository;
import org.springframework.data.r2dbc.convert.R2dbcConverter;
import org.springframework.data.r2dbc.core.R2dbcEntityOperations;
import org.springframework.data.r2dbc.repository.support.SimpleR2dbcRepository;
import org.springframework.data.relational.core.dialect.Dialect;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;
import org.springframework.data.relational.repository.query.RelationalEntityInformation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

public class SimpleBaseRepositoryImpl<T extends BaseEntity, ID>
        extends SimpleR2dbcRepository<T, ID> implements BaseRepository<T, ID> {

    // R2dbcEntityOperations nos da métodos de alto nivel para interactuar con la BD
    private final R2dbcEntityOperations entityOperations;
    private final RelationalEntityInformation<T, ID> entityInformation;

    public SimpleBaseRepositoryImpl(
            RelationalEntityInformation<T, ID> entity,
            R2dbcEntityOperations entityOperations,
            R2dbcConverter converter,
            Dialect dialect
    ) {
        // Pasamos todos los argumentos requeridos al constructor de la clase padre
        super(entity, entityOperations, converter);
        this.entityInformation = entity;
        this.entityOperations = entityOperations;
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<T> findByTransactionUuid(String uuid) {
        // Usamos el constructor de consultas de Spring para crear el criterio de búsqueda
        Query query = Query.query(Criteria.where("transaction_uuid").is(uuid));

        // Usamos el método selectOne, que ya sabe el tipo de entidad y la tabla
        return entityOperations.selectOne(query, this.entityInformation.getJavaType());
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<Boolean> existsByCreatedAt(String uuid) {
        Query query = Query.query(Criteria.where("transaction_uuid").is(uuid));

        // El método exists es la forma correcta de verificar la existencia
        return entityOperations.exists(query, this.entityInformation.getJavaType());
    }
}