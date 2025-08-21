package com.diesgut.webflux.security.authentication.api;

import com.diesgut.webflux.security.authentication.application.dto.Credentials;
import com.diesgut.webflux.security.authentication.config.JwtUtil;
import com.diesgut.webflux.security.user.application.UserApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class AuthHandler {
    private final JwtUtil jwtUtil;
    private final UserApplicationService userApplicationService;
    private final PasswordEncoder passwordEncoder;

    public Mono<ServerResponse> login(ServerRequest request) {
        return request.bodyToMono(Credentials.class)
                .flatMap(credentials -> userApplicationService.findByUsername(credentials.getUsername())
                        // Usamos el passwordEncoder para una comparación segura
                        .filter(details -> passwordEncoder.matches(credentials.getPassword(), details.getPassword()))
                )
                .flatMap(details -> ServerResponse.ok()
                        .bodyValue(jwtUtil.generateToken(details)) // Generamos y devolvemos el token
                )
                // Si el Mono está vacío (usuario no encontrado o contraseña incorrecta), devolvemos 401
                .switchIfEmpty(ServerResponse.status(HttpStatus.UNAUTHORIZED).build());
    }
}
