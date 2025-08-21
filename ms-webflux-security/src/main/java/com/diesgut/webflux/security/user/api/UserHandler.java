package com.diesgut.webflux.security.user.api;

import com.diesgut.webflux.security.user.application.UserApplicationService;
import com.diesgut.webflux.security.user.application.dto.CreateUserRequest;
import com.diesgut.webflux.security.user.application.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.net.URI;

@Component
@RequiredArgsConstructor
public class UserHandler {
    private final PasswordEncoder passwordEncoder;
    private final UserApplicationService userService;

    public Mono<ServerResponse> getAll(ServerRequest request) {
        return ServerResponse.ok().body(userService.findAll(), UserResponse.class);
    }

    public Mono<ServerResponse> create(ServerRequest request) {
        return request.bodyToMono(CreateUserRequest.class)
                .map(createUserRequest -> new CreateUserRequest(
                        createUserRequest.username(),
                        passwordEncoder.encode(createUserRequest.password()),
                        createUserRequest.roles()))
                .flatMap(userService::createUser)
                .flatMap(user -> ServerResponse.created(URI.create(request.uri().toString() + "/" + user.id()))
                        .bodyValue(user));
    }

    public Mono<ServerResponse> getById(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        return userService.findUserById(id)
                .flatMap(user -> ServerResponse.ok().bodyValue(user))
                .onErrorResume(RuntimeException.class, e -> ServerResponse.notFound().build());
    }
}
