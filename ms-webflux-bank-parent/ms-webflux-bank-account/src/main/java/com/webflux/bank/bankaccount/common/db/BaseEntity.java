package com.webflux.bank.bankaccount.common.db;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.relational.core.mapping.Column;

import java.time.LocalDateTime;

@Setter
@Getter
//@MappedSuperclass //in R2DBC, this annotation is not used, but we keep it for JPA compatibility
public class BaseEntity {
    @Column("transaction_uuid") //no se puede usar unique, notnulo, maxlength, etc. en R2DBC
    private String transactionUuid;

    @Column( "created_at")
    private LocalDateTime createdAt;

    @Column( "updated_at")
    private LocalDateTime updatedAt;

    //Dont use JPA callbacks in R2DBC, but we keep them for JPA compatibility
/*
    @PrePersist
    public void onCreate() {
        if (this.transaction_uuid == null) {
            this.transaction_uuid = UUID.randomUUID();
        }
        if (this.created_at == null) {
            this.created_at = LocalDateTime.now();
        }

        if (this.updated_at == null) {
            this.updated_at = this.created_at;
        }
    }

    @PreUpdate
    public void onUpdate() {
        this.updated_at = LocalDateTime.now();
    }
    */

}
