-- =================================================================
-- Script para la creación de tablas para el microservicio de Clientes
-- Base de Datos: MariaDB
-- =================================================================

-- Se borran las tablas en orden inverso a su creación para evitar
-- problemas con las claves foráneas. Esto es útil para desarrollo.
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS persons;


-- -----------------------------------------------------
-- Tabla: persons
-- Almacena la información básica de una persona.
-- -----------------------------------------------------
CREATE TABLE persons (
    -- Columnas de la entidad PersonEntity
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    document_type VARCHAR(50) NOT NULL, -- Para almacenar el nombre del enum
    document_number VARCHAR(50) NOT NULL,
    -- Columnas heredadas de BaseEntity
    transaction_uuid VARCHAR(36) UNIQUE NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    -- Restricción única para el documento, es una buena práctica de negocio
    UNIQUE KEY uk_person_document (document_type, document_number)
);


-- -----------------------------------------------------
-- Tabla: customers
-- Almacena la información específica de un cliente, extendiendo a una persona.
-- -----------------------------------------------------
CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    person_id BIGINT PRIMARY KEY,
    company VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone_number VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL, -- Para almacenar el nombre del enum
    -- Columnas heredadas de BaseEntity
    transaction_uuid VARCHAR(36) UNIQUE NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    -- Definición de la clave foránea
    CONSTRAINT fk_customer_person
        FOREIGN KEY (person_id)
        REFERENCES persons (id)
        ON DELETE CASCADE -- Si se borra la persona, se borra el cliente asociado
);