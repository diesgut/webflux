package com.diesgut.operators.creation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class CreationFromThreadPool {
    private final ExecutorService executorService = Executors.newFixedThreadPool(1);

    public void run(String... args) throws Exception {
        log.debug("INIT 2. CreationFromThreadPool");

        Flux<Integer> integers = Flux.create(emitter -> this.asyncLaunch(emitter, 5));
        integers.doOnNext(intElement -> {
                    log.debug("Element " + intElement.toString());
                })
                .doFirst(() -> log.debug("INIT CreationFromThreadPool"))
                .doFinally(signalType -> this.executorService.shutdown())
                .subscribe();

    }

    private void asyncLaunch(FluxSink<Integer> integerFluxSink, int count) {
        this.executorService.submit(() -> {
            var integer = new AtomicInteger();
            while (integer.get() < count) {
                integerFluxSink.next(integer.incrementAndGet()); //Cada vez que haya un nuevo elemento, utiliza el FluxSink<T> para emitir un nuevo elemento.
                // double random = Math.random();
                //  this.sleep((long) (random * 1_000));
            }
            integerFluxSink.complete(); //Finalmente, una vez que hayamos terminado de emitir elementos, notificamos a las instancias de Subscriber<T>.
        });
    }
}
