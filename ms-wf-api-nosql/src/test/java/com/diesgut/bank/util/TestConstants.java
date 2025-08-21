package com.diesgut.bank.util;

import com.diesgut.bank.model.AccountMovement;
import com.diesgut.bank.model.Customer;
import com.diesgut.bank.model.OperationType;

import java.math.BigDecimal;

public class TestConstants {
    public final static AccountMovement ACCOUNT_MOVEMENT_1;
    public final static AccountMovement ACCOUNT_MOVEMENT_2;

    static {
        Customer customerGerardo = Customer.builder()
                .code("01")
                .firstName("Gerardo")
                .lastName("Kassulke")
                .email("edgardo.trantow@gmail.com")
                .build();

        OperationType operationTypeGer1 = OperationType.CTS_DEPOSIT_OPERATION_TYPE.clone();

        ACCOUNT_MOVEMENT_1 = AccountMovement.builder()
                .id("67e1c4950c23460b22660600")
                .accountMovementId(1L)
                .customer(customerGerardo)
                .operationType(operationTypeGer1)
                .totalBalance(new BigDecimal("2182686"))
                .availableBalance(new BigDecimal("5"))
                .accountingBalance(new BigDecimal("6557"))
                .movementAmount(new BigDecimal("6557"))
                .build();

        Customer customerKimberly = Customer.builder()
                .code("02")
                .firstName("Kymberly")
                .lastName("Erdman")
                .email("jame.kuhn@yahoo.com")
                .build();

        OperationType operationTypeKim1 = OperationType.SALARY_DEPOSIT_OPERATION_TYPE.clone();

        ACCOUNT_MOVEMENT_2 = AccountMovement.builder()
                .id("67e1c4950c23460b22660601")
                .accountMovementId(2L)
                .customer(customerKimberly)
                .operationType(operationTypeKim1)
                .totalBalance(new BigDecimal("174"))
                .availableBalance(new BigDecimal("93908609"))
                .accountingBalance(new BigDecimal("100"))
                .movementAmount(new BigDecimal("6557"))
                .build();
    }
}
