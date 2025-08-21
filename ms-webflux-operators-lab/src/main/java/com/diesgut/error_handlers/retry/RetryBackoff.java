package com.diesgut.error_handlers.retry;

import org.springframework.boot.CommandLineRunner;
import reactor.core.publisher.Flux;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

public class RetryBackoff implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
        // Usamos AtomicInteger para simular un estado que cambia entre intentos
        AtomicInteger failureCounter = new AtomicInteger(0);

        Flux<String> faultyProducer = Flux.defer(() -> {
            int attempt = failureCounter.incrementAndGet();
            System.out.println("--- Intento #" + attempt + " ---");

            if (attempt == 1) {
                System.out.println("El servicio falla. Emitiendo error...");
                return Flux.error(new IllegalStateException("Error temporal de conexión"));
            } else {
                System.out.println("El servicio responde correctamente.");
                return Flux.just("Dato A", "Dato B");
            }
        });

        System.out.println("Iniciando flujo con estrategia de retry backoff...");

        faultyProducer
                .retryWhen(Retry.backoff(2, Duration.ofMillis(100)) // Reintentar 2 veces, con un backoff inicial de 100ms
                        .doBeforeRetry(retrySignal -> System.out.println("Fallo detectado. Reintentando en 100ms... Causa: " + retrySignal.failure().getMessage()))
                )
                .subscribe(
                        data -> System.out.println("Dato recibido: " + data),
                        error -> System.err.println("Error final no recuperable: " + error),
                        () -> System.out.println("== Flujo completado ==")
                );
    }
    /*
    * Output:
    * --- Intento #1 ---
    * El servicio falla. Emitiendo error...
    * Fallo detectado. Reintentando en 100ms... Causa: Error temporal de conexión
    * --- Intento #2 ---
    * El servicio responde correctamente.
    * Dato recibido: Dato A
    * Dato recibido: Dato B
    * == Flujo completado ==
    * */
}
