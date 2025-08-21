DROP TABLE IF EXISTS bank_accounts;

CREATE TABLE bank_accounts (
    -- Columna de la PK, autoincremental de 64 bits
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    -- Campos de la entidad BankAccountEntity
    customer_uuid VARCHAR(36) NOT NULL,
    bank VARCHAR(50) NOT NULL,          -- Para almacenar el nombre del enum BankAccountConstants.Banks
    account_number VARCHAR(50) NOT NULL,
    total_balance NUMERIC(19, 4) NOT NULL DEFAULT 0.00, -- Tipo NUMERIC para precisión financiera
    status VARCHAR(50) NOT NULL,        -- Para almacenar el nombre del enum BankAccountConstants.Status

    -- Campos asumidos de la clase BaseEntity (muy común en diseños de BBDD)
    transaction_uuid VARCHAR(36) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),

    -- Restricción de unicidad para evitar cuentas duplicadas en el mismo banco
    CONSTRAINT uq_bank_account UNIQUE (bank, account_number)
);

-- Índices para optimizar las consultas más frecuentes
CREATE INDEX idx_bank_accounts_customer_uuid ON bank_accounts(customer_uuid);