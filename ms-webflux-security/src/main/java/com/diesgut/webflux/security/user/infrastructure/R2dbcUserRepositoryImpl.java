package com.diesgut.webflux.security.user.infrastructure;

import com.diesgut.webflux.security.user.domain.UserEntity;
import com.diesgut.webflux.security.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class R2dbcUserRepositoryImpl implements UserRepository {
    private final UserR2dbcRepository springDataRepository;
    private final DatabaseClient databaseClient;

    @Override
    public Flux<UserEntity> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public Mono<UserEntity> findById(Long id) {
        return springDataRepository.findById(id);
    }

    // Aquí podrías implementar una lógica de join más compleja si lo necesitaras
    @Override
    public Mono<UserEntity> findByUsername(String username) {
        // Para este CRUD, el método básico de Spring Data es suficiente.
        // En un caso real, aquí cargarías los roles también.
        String sql = "SELECT * FROM users WHERE username = :username";
        return databaseClient.sql(sql)
                .bind("username", username)
                .map((row, metadata) -> UserEntity.builder()
                        .id(row.get("id", Long.class))
                        .username(row.get("username", String.class))
                        .password(row.get("password", String.class))
                        .enabled(row.get("enabled", Boolean.class))
                        .build())
                .one();
    }

    @Override
    public Mono<UserEntity> save(UserEntity user) {
        return springDataRepository.save(user);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return springDataRepository.deleteById(id);
    }

    @Override
    public Mono<Boolean> existsByUsername(String username) {
        return findByUsername(username).hasElement();
    }

    @Override
    public Mono<Void> saveUserRole(Long userId, Long roleId) {
        String sql = "INSERT INTO user_roles (user_id, role_id) VALUES (:userId, :roleId)";
        return databaseClient.sql(sql)
                .bind("userId", userId)
                .bind("roleId", roleId)
                .then();
    }
}
