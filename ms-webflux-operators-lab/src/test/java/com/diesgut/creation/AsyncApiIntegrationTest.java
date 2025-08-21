package com.diesgut.creation;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;
import reactor.test.StepVerifier;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class AsyncApiIntegrationTest {
    private final ExecutorService executorService = Executors.newFixedThreadPool(1);

   // @Test
    public void async() {
        /*
        * El método de fábrica Flux.create pasa una referencia a un FluxSink<T> en un Consumer<FluxSink<T>>.
        * Usaremos el FluxSink<T> para emitir nuevos elementos a medida que se vayan haciendo disponibles.
        * Es importante que guardemos esta referencia para más tarde.
        * */
        Flux<Integer> integers = Flux.create(emitter -> this.launch(emitter, 5));

        //Es importante liberar cualquier recurso una vez que el Flux haya terminado su trabajo.
        StepVerifier.create(integers.doFinally(signalType -> this.executorService.shutdown()
                ))
                .expectNextCount(5)//
                .verifyComplete();
    }

    /*
    * El método launch inicia un hilo en segundo plano usando ExecutorService.
    * Establece las conexiones con una API externa solo después de que la ejecución dentro del callback haya comenzado.
    * */
    private void launch(FluxSink<Integer> integerFluxSink, int count) {
        this.executorService.submit(() -> {
            var integer = new AtomicInteger();
            Assertions.assertNotNull(integerFluxSink);
            while (integer.get() < count) {
                double random = Math.random();
                integerFluxSink.next(integer.incrementAndGet()); //Cada vez que haya un nuevo elemento, utiliza el FluxSink<T> para emitir un nuevo elemento.
                this.sleep((long) (random * 1_000));
            }
            integerFluxSink.complete(); //Finalmente, una vez que hayamos terminado de emitir elementos, notificamos a las instancias de Subscriber<T>.
        });
    }

    private void sleep(long s) {
        try {
            Thread.sleep(s);
        } catch (Exception e) {
            log.error("Eerror on sleep", e);
        }
    }
}
