package com.diesgut.operators.temporal;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class Temporal implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
        log.debug("Temporal");

        log.debug("timeout");
        // Puede actuar como un circuit breaker, donde la condición de error es el paso de un intervalo de tiempo
        // Es útil para crear eventos periódicos.
        Flux<Integer> ids = Flux.just(1, 2, 3).delayElements(Duration.ofSeconds(1))
                .timeout(Duration.ofMillis(500)).onErrorResume(error -> { //TimeoutException
                    return Mono.just(0);
                });
        ids.doOnNext(integer -> log.debug("timeout return {}", integer)).subscribe();

        log.debug("interval"); // generar un flujo de valores a intervalos regulares de tiempo.
        Flux<Long> flux = Flux.interval(Duration.ofSeconds(1))
                .take(5);
        flux.subscribe(aLong -> log.debug("Interval elements {}", aLong));

        log.debug("delay"); // retrasa emision de elementos, no crea flujo nuevo
        Flux<Integer> fluxDelay = Flux.just(1, 2, 3)
                .delayElements(Duration.ofSeconds(1)); //emite todos los valores, pero cada elemento se retrasa un segundo
        fluxDelay.subscribe(aLong -> log.debug("Delay elements {}", aLong));

        log.debug("first");
        Flux<Integer> slow = Flux.just(1, 2, 3).delayElements(Duration.ofMillis(10));
        Flux<Integer> fast = Flux.just(4, 5, 6, 7).delayElements(Duration.ofMillis(2));

        List<Integer> result = new ArrayList<>();
        Flux<Integer> first = Flux.first(slow, fast);
        first.doOnNext(integer -> log.debug("first value {}", integer)).subscribe(); //muestro los valores del flujo fast

    }


}
