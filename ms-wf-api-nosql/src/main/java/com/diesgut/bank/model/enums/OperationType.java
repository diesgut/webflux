package com.diesgut.bank.model.enums;

import lombok.Getter;

@Getter
public enum OperationType {
    ADDITION(1),
    SUBTRACTION(2);

    private final Integer code;

    OperationType(Integer code) {
        this.code = code;
    }
}
