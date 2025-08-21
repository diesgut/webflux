package com.diesgut.operators.fusion;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class Fusion implements CommandLineRunner {
    public void run(String... args) throws Exception {
        log.debug("10 Merge");

        log.debug("1 Merge"); //los elementos se emitirán de forma concurrente y sin un orden garantizado
        Flux<String> fluxAbc = Flux.just("A", "B", "C");
        Flux<String> fluxDef = Flux.just("D", "E", "F");
        Flux.merge(fluxAbc, fluxDef).doOnNext(integer -> log.debug("Merge {}", integer))
                .subscribe();
        // fluxAbc.mergeWith(fluxDef); //similar a Flux.merge, salvo que uno es metodo estatico y el otro de instancia


        log.debug("2 Concat"); //concat(): Combina múltiples Flux en un solo Flux que emite los elementos de manera secuencial. se respeta el orden de emision de los flujos concatenados
        Flux.concat(fluxAbc, fluxDef)
                .subscribe(value -> log.debug("Concat {}", value));


        log.debug("3 Then Many");
        /*
         * La diferencia con otros operadores como flatMap() es que then() no emite elementos del flujo original,
         * sino que espera a que el Mono o Flux anterior termine y luego continúa con el siguiente flujo
         * sin que los valores del primer flujo sean parte del resultado final.
         * */
        var letters = new AtomicInteger();
        var numbers = new AtomicInteger();

        Flux<String> lettersPublisher = Flux.just("a", "b", "c")
                .doOnNext(value -> letters.incrementAndGet());

        Flux<Integer> numbersPublisher = Flux.just(1, 2, 3)
                .doOnNext(number -> numbers.incrementAndGet());

        Flux<Integer> thisBeforeThat = lettersPublisher.thenMany(numbersPublisher);
        thisBeforeThat.doOnNext(integer -> log.debug("thenMany {}", integer)).subscribe();

        log.debug("letters {} numbers {}", letters, numbers);

        log.debug("4 ZipWith"); //Combina dos Flux o Mono en un solo Flux de pares de elementos.
        // Combinamos Mono con Flux usando zipWith(), emite los valores de forma sincronizada (solo emite valor cuando ambos flujos estan emitiendo, su valor correspondiente),
        // Emision se detiene a penas el flujo mas corto termine de emitir elementos
        // solo permite dos flujos
        Flux<String> flux1 = Flux.just("Hello");
        Flux<Integer> flux2 = Flux.just(1, 2, 3);
        Flux<String> flux2String = Flux.just("1", "2", "3");

        flux1.zipWith(flux2)
                .subscribe(tuple -> {
                    System.out.println("Flux ZipWith 1: " + tuple.getT1() + ", Flux ZipWith 2: " + tuple.getT2());
                });

        log.debug("4 Zip"); //Combina dos Flux o Mono en un solo Flux de pares de elementos., permite combinar multiples flux
        Flux.zip(flux1, flux2)
                .subscribe(tuple -> log.debug("Valor Zip 1: {} Valor Zip 2: {}", tuple.getT1(), tuple.getT2()));

        log.debug("5 combineLatest");
        // Para empezar a emit espera que uno de los flujos emita su ultimo valor
        // Luego empieza a emitir por cada valor emitido de algun flujo
        Flux.combineLatest(flux1, flux2, (number, letter) -> number + " " + letter)
                .subscribe(result -> System.out.println("CombineLatest Resultado combinado: " + result));

        log.debug("6 concatWith"); //Combina el Flux original con otro flujo de manera secuencial. Termine de emimitr el primer flujo y pasa al segundo
        flux1.concatWith(flux2String)
                .subscribe(value -> log.debug("ConcatWith Valor recibido: {}", value));

        log.debug("7 Mergewith"); // Combina flujos en uno solo de manera concurrente, los elementos se emiten conforme van llegando
        flux1.mergeWith(flux2String)
                .subscribe(value -> log.debug("Mergewith Valor recibido: {}", value));
    }
}