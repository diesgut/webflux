package com.diesgut.bank.model.enums;

import lombok.Getter;

@Getter
public enum AffectedBalance {
    AVAILABLE(1),
    ACCOUNTING(2),
    BOTH(3);

    private final Integer code;

    AffectedBalance(Integer code) {
        this.code = code;
    }
}
