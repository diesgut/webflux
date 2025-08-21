package com.diesgut.operators.reduction_aggregation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@Slf4j
public class ReductionAggregation {
    public void run(String... args) throws Exception {
        log.debug("11 ReductionAggregation");

        log.debug("group by");
        Flux<Integer> flux = Flux.just(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        // Usamos groupBy() para agrupar los números por paridad
        flux.groupBy(number -> number % 2 == 0 ? "Par" : "Impar")
                .subscribe(group ->
                        group.collectList()  // Recolectamos los elementos de cada grupo en una lista
                                .subscribe(list -> log.debug("GroupBy Key {}, value {}",group.key(), list))
                );

        log.debug("reduce"); //Realiza una operación de acumulación sobre los elementos de un Flux y emite un solo resultado.
        flux = Flux.just(1, 2, 3, 4, 5);
        flux.reduce(0, (total, current) -> total + current)
                .subscribe(result -> log.debug("Reduce total {}", result));

        log.debug("collect"); //Acumula los elementos de un Flux en una estructura de datos, como un List, Set o Map.
        flux.collectList()
                .subscribe(list -> log.debug("Collect list {}", list));

        log.debug("collectList"); // recolectar todos los elementos emitidos por un Flux en una colección de tipo List y devolver un Mono<List<T>>
        flux.collectList()
                .subscribe(list -> log.debug("collectList total {}", list));

        log.debug("collectMap");


        Flux<String> flux2 = Flux.just("jose", "claudia", "luis");
        Map<String, String> map1 = flux2
                .collectMap(
                        item -> item,
                        String::toUpperCase)
                .block();
        map1.forEach((key, value) -> log.debug("Key {}, Value {}", key, value));

        log.debug("reduceWith");
        /*
        *similar al operador reduce(), pero tiene una diferencia clave: permite proporcionar un Supplier para el valor inicial que se usará para la acumulación.
        * Este operador es útil cuando necesitas crear un valor acumulador inicial de manera dinámica en lugar de usar un valor estático, como ocurre con reduce().
        * */
        flux.reduceWith(() -> 0, (total, current) -> total + current)
                .subscribe(result -> log.debug("Resultado reduceWith de la suma:  {}", result));
    }
}
