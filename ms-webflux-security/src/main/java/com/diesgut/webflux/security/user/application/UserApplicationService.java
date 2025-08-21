package com.diesgut.webflux.security.user.application;

import com.diesgut.webflux.security.role.domain.RoleEntity;
import com.diesgut.webflux.security.role.domain.RoleRepository;
import com.diesgut.webflux.security.user.application.dto.CreateUserRequest;
import com.diesgut.webflux.security.user.application.dto.UserResponse;
import com.diesgut.webflux.security.user.domain.UserEntity;
import com.diesgut.webflux.security.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserApplicationService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Transactional
    public Flux<UserResponse> findAll() {
        return userRepository.findAll()
                .map(this::toUserResponse);
    }

    @Transactional
    public Mono<UserResponse> createUser(CreateUserRequest request) {
        return userRepository.existsByUsername(request.username())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new RuntimeException("Username already exists"));
                    }

                    UserEntity user = UserEntity.builder()
                            .username(request.username())
                            .password(request.password())
                            .enabled(true)
                            .build();

                    return roleRepository.findByNames(request.roles())
                            .collect(Collectors.toList())
                            .flatMap(roles -> {
                                user.setRoles(roles);
                                return userRepository.save(user)
                                        .flatMap(savedUser ->
                                                Flux.fromIterable(roles)
                                                        .flatMap(role -> userRepository.saveUserRole(savedUser.getId(), role.getId()))
                                                        .then(Mono.just(savedUser))
                                        );
                            });
                })
                .map(this::toUserResponse);
    }

    public Mono<UserResponse> findUserById(Long id) {
        return userRepository.findById(id)
                .zipWith(roleRepository.findByUserId(id).collect(Collectors.toList()))
                .map(tuple -> {
                    UserEntity user = tuple.getT1();
                    user.setRoles(tuple.getT2());
                    return toUserResponse(user);
                })
                .switchIfEmpty(Mono.error(new RuntimeException("User not found")));
    }

    public Mono<UserDetails> findByUsername(String username) {
        return userRepository.findByUsername(username)
                .flatMap(user -> {
                    // 1. ¡Aquí ya tienes el 'user'! Ahora puedes acceder a user.getId().
                    // Buscamos los roles para este ID de usuario específico.
                    Mono<List<RoleEntity>> rolesMono = roleRepository.findByUserId(user.getId())
                            .collect(Collectors.toList());

                    // 2. Usamos 'map' en el Mono de roles para combinar el resultado con el 'user' que ya tenemos.
                    return rolesMono.map(roles -> {
                        user.setRoles(roles);
                        return user; // Devolvemos el objeto User ya enriquecido con sus roles.
                    });
                })
                .map(userEntity -> {
                    return User.withUsername(userEntity.getUsername())
                            .password(userEntity.getPassword())
                            .roles(userEntity.getRoles().stream()
                                    .map(RoleEntity::getName)
                                    .toArray(String[]::new))
                            .disabled(!userEntity.getEnabled())
                            .build();
                }) // 3. Mapeamos el User completo a la respuesta final (UserResponse).
                .switchIfEmpty(Mono.error(new RuntimeException("User not found")));
        // 4. Si quieres que toda la operación sea transaccional de forma explícita:
        // .as(transactionalOperator::transactional);
    }

    private UserResponse toUserResponse(UserEntity user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.isEnabled(),
                user.getRoles().stream().map(RoleEntity::getName).collect(Collectors.toList())
        );
    }


}