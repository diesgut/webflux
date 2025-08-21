package com.diesgut.webflux.security.role.domain;

import reactor.core.publisher.Flux;

import java.util.List;

public interface RoleRepository {
    Flux<RoleEntity> findByNames(List<String> names);
    Flux<RoleEntity> findByUserId(Long userId);
}
