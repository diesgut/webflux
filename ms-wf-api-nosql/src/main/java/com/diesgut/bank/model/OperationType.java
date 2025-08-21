package com.diesgut.bank.model;

import com.diesgut.bank.model.enums.AffectedBalance;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@Builder(builderClassName = "OperationTypeBuilder")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "operation_types")
public class OperationType implements Cloneable{
    public static final OperationType SALARY_DEPOSIT_OPERATION_TYPE = OperationType.builder()
            .id(1L)
            .name("DEPOSITO SUELDO")
            .typeEnum(com.diesgut.bank.model.enums.OperationType.ADDITION)
            .affectedBalanceEnum(AffectedBalance.BOTH)
            .build();

    public static final OperationType CTS_DEPOSIT_OPERATION_TYPE = OperationType.builder()
            .id(2L)
            .name("DEPOSITO CTS")
            .typeEnum(com.diesgut.bank.model.enums.OperationType.ADDITION)
            .affectedBalanceEnum(AffectedBalance.ACCOUNTING)
            .build();

    public static final OperationType RETIRO_OPERATION_TYPE = OperationType.builder()
            .id(3L)
            .name("RETIRO")
            .typeEnum(com.diesgut.bank.model.enums.OperationType.SUBTRACTION)
            .affectedBalanceEnum(AffectedBalance.BOTH)
            .build();

    @NotNull
    private Long id;
    @NotNull
    private String name;
    @NotNull
    private Integer type;
    @NotNull
    private Integer affectedBalance;

    public void setTypeEnum(com.diesgut.bank.model.enums.OperationType type){
        this.type = type.getCode();
    }

    public void setAffectedBalanceEnum(AffectedBalance affectedBalance){
        this.affectedBalance = affectedBalance.getCode();
    }

    public static class OperationTypeBuilder {
        public OperationTypeBuilder typeEnum(com.diesgut.bank.model.enums.OperationType type) {
            this.type = type.getCode();
            return this;
        }

        public OperationTypeBuilder affectedBalanceEnum(AffectedBalance affectedBalance) {
            this.affectedBalance = affectedBalance.getCode();
            return this;
        }
    }

    @Override
    public OperationType clone() {
        try {
            return (OperationType) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Cloning not supported", e);
        }
    }
}
