package com.diesgut.webflux.security.role.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("roles")
public class RoleEntity {
    @Id
    private Long id;
    private String name; // ej: "ROLE_ADMIN", "ROLE_USER"
}
