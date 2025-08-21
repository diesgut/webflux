package com.diesgut.webflux.security.user.domain;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface UserRepository {
    Flux<UserEntity> findAll();
    Mono<UserEntity> findById(Long id);
    Mono<UserEntity> findByUsername(String username);
    Mono<UserEntity> save(UserEntity user);
    Mono<Void> deleteById(Long id);
    Mono<Boolean> existsByUsername(String username);
    Mono<Void> saveUserRole(Long userId, Long roleId);
}