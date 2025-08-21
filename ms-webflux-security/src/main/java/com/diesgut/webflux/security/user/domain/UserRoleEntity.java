package com.diesgut.webflux.security.user.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Setter
@NoArgsConstructor
@Table(name = "user_roles")
public class UserRoleEntity {
    private Long userId;
    private Long roleId;
}
