package com.diesgut.bank.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;
import java.math.BigDecimal;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "account_movements")
public class AccountMovement implements Cloneable {
    @Id
    private String id;
    @NotNull
    private Long accountMovementId;
    @NotNull
    private BigDecimal totalBalance;
    @NotNull
    private BigDecimal availableBalance;
    @NotNull
    private BigDecimal accountingBalance;
    @Valid
    @NotNull
    private Customer customer;
    @Valid
    @NotNull
    private OperationType operationType;
    @NotNull
    private BigDecimal movementAmount;

    @Override
    public AccountMovement clone() {
        try {
            return (AccountMovement) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Cloning not supported", e);
        }
    }
}