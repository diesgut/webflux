package com.diesgut.webflux.security.user.infrastructure;

import com.diesgut.webflux.security.user.domain.UserEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface UserR2dbcRepository extends ReactiveCrudRepository<UserEntity, Long> {
}