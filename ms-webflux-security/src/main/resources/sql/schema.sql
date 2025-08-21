-- ##################################################################
-- # SCRIPT DE INICIALIZACIÓN DE BASE DE DATOS PARA MySQL            #
-- # INCLUYE DROP TABLES PARA REINICIAR EL ESQUEMA                  #
-- ##################################################################

-- Deshabilitar temporalmente la verificación de llaves foráneas para evitar errores al borrar
SET FOREIGN_KEY_CHECKS = 0;


-- CREATE DATABASE IF NOT EXISTS `security` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 1. Eliminación de tablas (en orden inverso a la creación)
DROP TABLE IF EXISTS `user_roles`;
DROP TABLE IF EXISTS `users`;
DROP TABLE IF EXISTS `roles`;

-- Habilitar nuevamente la verificación de llaves foráneas
SET FOREIGN_KEY_CHECKS = 1;


-- 2. Creación de tablas

CREATE TABLE `roles` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_roles_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `users` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(100) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `enabled` BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_users_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `user_roles` (
    `user_id` BIGINT NOT NULL,
    `role_id` BIGINT NOT NULL,
    PRIMARY KEY (`user_id`, `role_id`),
    CONSTRAINT `fk_users_roles_user`
        FOREIGN KEY (`user_id`)
        REFERENCES `users` (`id`)
        ON DELETE CASCADE,
    CONSTRAINT `fk_users_roles_role`
        FOREIGN KEY (`role_id`)
        REFERENCES `roles` (`id`)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Inserción de datos iniciales
INSERT INTO `roles` (name) VALUES ('ADMIN');
INSERT INTO `roles` (name) VALUES ('USER');

INSERT INTO `users` (username, password, enabled) VALUES ('admin', '$2a$10$xPYGtptul0VehDk/wG34Qev86KSui0PpeQY0sA0/wUVvbTkPIJOay', TRUE); --pass is admin
INSERT INTO `user_roles` (user_id, role_id) VALUES (1, 1);

INSERT INTO `users` (username, password, enabled) VALUES ('user', '$2a$10$xPYGtptul0VehDk/wG34Qev86KSui0PpeQY0sA0/wUVvbTkPIJOay', TRUE); --pass is admin
INSERT INTO `user_roles` (user_id, role_id) VALUES (2, 2);
