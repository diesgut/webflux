package com.webflux.bank.bankaccount.config.db;

import com.webflux.bank.bankaccount.common.db.BaseEntity;
import org.reactivestreams.Publisher;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.r2dbc.mapping.OutboundRow;
import org.springframework.data.r2dbc.mapping.event.BeforeSaveCallback;
import org.springframework.data.relational.core.sql.SqlIdentifier;
import org.springframework.r2dbc.core.Parameter;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Configuration
public class AuditCallback implements BeforeSaveCallback<BaseEntity> {
    @Override
    public Publisher<BaseEntity> onBeforeSave(BaseEntity entity, OutboundRow row, SqlIdentifier table) {

        // Si es un nuevo registro (INSERT)
        if (entity.getTransactionUuid() == null) {
            String newUuidString = UUID.randomUUID().toString();
            LocalDateTime now = LocalDateTime.now();

            // 1. Modifica la entidad Java
            entity.setTransactionUuid(newUuidString);
            entity.setCreatedAt(now);

            // 2. ✅ AÑADE LOS NUEVOS VALORES AL OUTBOUNDROW
            // El primer argumento es el nombre exacto de la columna en la BD.
            row.put("transaction_uuid", Parameter.from(newUuidString));
            row.put("created_at", Parameter.from(now));
        }

        // Siempre se actualiza la fecha de modificación (para INSERT y UPDATE)
        LocalDateTime updatedAt = LocalDateTime.now();
        // 1. Modifica la entidad Java
        entity.setUpdatedAt(updatedAt);
        // 2. ✅ AÑADE O ACTUALIZA EL VALOR EN EL OUTBOUNDROW
        row.put("updated_at", Parameter.from(updatedAt));

        return Mono.just(entity);
    }
}
