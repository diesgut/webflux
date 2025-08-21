package com.diesgut.operators.creation;

import lombok.extern.slf4j.Slf4j;
import org.reactivestreams.Publisher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.stream.Stream;

@Slf4j
@Order(1)
public class Creation implements CommandLineRunner{

    @Override
    public void run(String... args)  {
        log.debug("INIT 1. Creation");

        /*
         * Mono
         * */

        //Mono
        long now = System.currentTimeMillis();
        Mono<String> greetingMono = Mono.just("Soy un mono");
        greetingMono.doOnNext(log::debug).subscribe();

        greetingMono.doOnNext(log::debug).subscribe();

        Mono<Object> empty = Mono.empty();
        empty.doOnNext(o -> log.debug("no me muestro doOnNext"))
                .doFirst(() -> log.debug("Soy un Mono vacío doFirst"))
                .doOnSubscribe(subscription -> log.debug("Soy un Mono vacío doOnSubscribe"))
                .subscribe(); //log no se muestra

        Mono.error(new Exception("Soy un mono error"))
                .doOnError(throwable -> log.debug("Provocamos un error")) //luego de mostrar este mensaje se muestra el error completo en Operator called default onErrorDropped
                .subscribe();

        //Crea el flujo cuando un suscriptor se suscribe
        Mono<String> deferredFlux = Mono.defer(() -> {
            log.debug("Creating mono deferred");
            return Mono.just("Mono Deferred");
        });
        deferredFlux.subscribe(log::debug);


        //Just Or Empty
        Mono<String> monoValue = Mono.justOrEmpty("Just Or Empty: JUST");
        monoValue.subscribe(
                value -> log.debug("Valor recibido {}", value),
                error -> log.debug("Error {}", error),
                () -> log.debug("Flujo completado con JUST")
        );

        Mono<String> monoEmpty = Mono.justOrEmpty(null);
        monoEmpty.subscribe(
                value -> log.debug("Valor recibido {}", value),  //will not show it
                error -> log.debug("Error {}", error),
                () -> log.debug("Flujo completado con Empty")
        );

        /*
        * FLUX
        * */

        //FluxSink
        Flux<Integer> fluxFromFluxSink = Flux.create(sink -> {
            // Emite elementos
            sink.next(1);
            sink.next(2);
            sink.next(3);

            // Completa el flujo
            sink.complete();
        });
        fluxFromFluxSink
                .doFirst(() -> log.debug("Init FluxSink"))
                .doOnNext(integer1 -> {log.debug(integer1.toString());})
                .doOnComplete(() -> log.debug("End FluxSink"))
                .subscribe();

        //Flux from Range
        Publisher<Integer> rangeOfIntegers = Flux.range(0, 10);
        Flux.from(rangeOfIntegers)
                .doOnSubscribe(subscription -> log.debug("INIT rangeOfIntegers"))
                .doOnNext(intElement -> {log.debug(intElement.toString());})
                .subscribe();

        //Flux For Some Type
        Flux<String> letters = Flux.just("A", "B", "C");
        letters.doOnNext(log::debug);

        //Flux from Array
        Flux<Integer> fromArray = Flux.fromArray(new Integer[] { 1, 2, 3 });
        fromArray.doOnNext(intElement -> log.debug(intElement.toString()));

        //Flux from iterable
        //Crea un Flux cuyos elementos provengan de un Iterable de Java, que describe, entre otras cosas, todas las subclases de java.util.Collection como List, Set, etc.
        Flux<Integer> fromIterable = Flux.fromIterable(Arrays.asList(1, 2, 3));


        //Flux from Steam
        AtomicInteger integer = new AtomicInteger();
        Supplier<Integer> supplier = integer::incrementAndGet;
        Flux<Integer> integerFlux = Flux.fromStream(Stream.generate(supplier));
        integerFlux.take(3)
                .doFirst(() -> log.debug("INIT Flux.fromStream"))
                .doOnNext(intElement -> log.debug(intElement.toString()))
                .subscribe();

        //Never , nunca emite valor y nunca termina
        Flux<String> conditionallyEmittingFlux = false
                ? Flux.just("Hello", "World")
                : Flux.never();
        conditionallyEmittingFlux.subscribe(
                value -> System.out.println("Recibido: " + value),
                error -> System.out.println("Error: " + error),
                () -> System.out.println("Completo")
        );

        //Interval
        log.debug("INTERVAL");
        Flux.interval(Duration.ofSeconds(1))
                .take(5)  // Limita las emisiones a 5 eventos
                .subscribe(
                        value -> System.out.println("INTERVAL Valor emitido: " + value),
                        error -> System.err.println("Error: " + error),
                        () -> System.out.println("INTERVAL Flujo completado")
                );
    }
}
