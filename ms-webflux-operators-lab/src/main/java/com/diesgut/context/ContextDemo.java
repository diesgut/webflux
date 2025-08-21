package com.diesgut.context;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;

import reactor.core.publisher.Mono;
import reactor.util.context.Context;

@Slf4j
public class ContextDemo implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
        log.debug("Context");
        /*
        * En Spring WebFlux, el uso de un contexto es bastante útil cuando necesitas compartir información a lo largo de las peticiones de manera reactiva.
        * Esto es especialmente útil para la propagación de datos como información de usuario, tokens de autenticación, información de sesiones, entre otros,
        * sin tener que pasarlos explícitamente en cada llamada de método.
        * */
        setUserInContext()
                .doOnNext(s -> log.debug("Set User in context {}", s))
                .then(getUserFromContext())
                .doOnNext(s -> log.debug("Get User from context {}", s))
                .contextWrite(Context.of("userId", "diesgut")) // ✅ Establece el contexto global para todo el flujo
                .subscribe();
    }


    public Mono<String> setUserInContext() {
        return Mono.deferContextual(ctx -> {
            String userFromContext = ctx.getOrDefault("userId", "Unknown");
            return Mono.just("Data for user: " + userFromContext);
        });
    }

    public Mono<String> getUserFromContext() {
        return Mono.deferContextual(ctx -> {
            String userId = ctx.getOrDefault("userId", "Unknown");
            return Mono.just("Processing for user: " + userId);
        });
    }


}
