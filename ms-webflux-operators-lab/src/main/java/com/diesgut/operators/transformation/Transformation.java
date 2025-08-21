package com.diesgut.operators.transformation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
public class Transformation {

    public void run(String... args) throws Exception {
        log.debug("INIT 5. Transformation");

        log.debug("1 Transform");
        var finished = new AtomicBoolean();
        //Transform, provide the current reference flow  and allow customize it
        var letters = Flux
                .just("A", "B", "C").transform(
                        stringFlux -> stringFlux.doFinally(signal -> finished.set(true)));
        letters.doOnNext(log::debug)
                .subscribe();
        log.debug("Variable finished " + finished.get());

        log.debug("2 Map"); //mapNotNull() Similar a map(), pero omite los valores null.
        /*
         * aplica una funcion a cada elemento emitido en el flujo (no cambia el flujo, solo el valor), y se crea un nuevo flujo con los elementos modificados, Forma sincrona
         * Utilizado para transformar un valor sin alterar el flujo.
         * */
        Flux<Integer> fluxIntegers = Flux.range(1, 10);
        fluxIntegers.map(number -> number * 2)
                .map(Object::toString)
                .doOnNext(log::debug)
                .subscribe(); //

        log.debug("3 FlatMap");
        /*
        * Similar al anterior pero aplanando flujos internos fusionandolos con el tipo de flujo exterior, Forma asincrona, no garantiza el orden de emision de los elementos
        * Cuando necesitas manejar flujos anidados o transformaciones que generan flujos reactivos.
        * Utilizado cuando cada valor debe ser transformado en un flujo y estos flujos deben ser "aplanados".
        * */
        fluxIntegers.flatMap(s -> {
                    return Mono.just(s.toString());
                }).doOnNext(log::debug)
                .subscribe();

        log.debug("4 ConcatMap"); //Similar a flatMap(), pero garantiza el orden de emisión de los elementos.
        fluxIntegers.concatMap(s -> {
                    return Mono.just(s.toString());
                }).doOnNext(log::debug)
                .subscribe();

        log.debug("5 SwitchMap");
        /*
        * Cuando solo te interesa el resultado del último flujo y deseas cancelar los flujos anteriores.
        * */

        // Usamos switchMap para cancelar las emisiones anteriores si llega un nuevo valor
        /*
        * Tanto flatMap como concatMap procesan eventualmente cada flujo interno siempre que todos ellos finalmente terminen.
        * switchMap es diferente; cancela cualquier publicador interno pendiente en cuanto llega un nuevo valor.
        * */
        Flux.just("re", "rea", "reac", "react", "reactive")
                .delayElements(Duration.ofMillis(100))
                .switchMap(s -> Mono.just("Switch Map " + s)
                        .delayElement(Duration.ofMillis(500))
                )
                .doOnNext(log::debug)
                .subscribe();


    }

}
