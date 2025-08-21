package com.diesgut.webflux.security.authentication.config;

import com.diesgut.webflux.security.authentication.infrastructure.SecurityContextRepository;
import com.diesgut.webflux.security.user.application.UserApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

@RequiredArgsConstructor
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
@Configuration
public class SecurityConfig {
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final UserApplicationService userApplicationService;
/*
    @Bean
    public MapReactiveUserDetailsService users() throws Exception{
        List<UserDetails> users= List.of(
                User.withUsername("user1")
                        .password("user1")
                        .roles("USERS")
                        .build(),
                User.withUsername("admin")
                        .password("admin")
                        .roles("USERS","ADMIN")
                        .build(),
                User.withUsername("user2")
                        .password("user2")
                        .roles("OPERATOR")
                        .build()
        );
        return new MapReactiveUserDetailsService(users);
    }*/

    @Bean
    public ReactiveUserDetailsService users() throws Exception {
        return userApplicationService::findByUsername;
    }

    @Bean
    public SecurityWebFilterChain filter(ServerHttpSecurity http) throws Exception {
        // El prefijo de tu API que debe ser incluido en los matchers
        final String API_PREFIX = "/api/v1";

        return http.csrf(c -> c.disable())
                .authenticationManager(authenticationManager)
                .securityContextRepository(securityContextRepository)
                .authorizeExchange(auth ->
                        // REGLAS ORDENADAS: de la más específica a la más general
                        auth
                                // 1. Regla para GET: la más específica porque define un método HTTP
                                .pathMatchers(HttpMethod.GET, API_PREFIX + "/users/**").hasAnyRole("ADMIN", "USER")

                                // 2. Regla para el resto de métodos (POST, PUT, DELETE) en la misma ruta
                                .pathMatchers(API_PREFIX + "/users/**").hasRole("ADMIN")

                                // 3. Regla final: cualquier otra petición debe ser permitida (si es tu lógica de negocio)
                                .anyExchange().permitAll()
                )
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
