package com.diesgut.hot_stream;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Slf4j
public class HotDemo3 implements CommandLineRunner {

    private List<Integer> one = new ArrayList<Integer>();
    private List<Integer> two = new ArrayList<Integer>();
    private List<Integer> three = new ArrayList<Integer>();

    @Override
    public void run(String... args) throws Exception {
        // publish() convierte el Flux en un flujo multicast, lo que significa que el mismo flujo de datos será compartido entre múltiples suscriptores.
        // se inicie cuando se haya realizado al menos una suscripción, pero publish() no activa el flujo automáticamente.
        // autoConnect(3) se usa con publish() para controlar cuántas suscripciones son necesarias para que el flujo comience a emitir datos.
        // subscribeOn(Schedulers.immediate()) indica en qué hilo se debe ejecutar la suscripción.
        // En este caso, se está usando Schedulers.immediate(), lo que significa que la suscripción ocurrirá en el hilo que llama a este código (es decir, en el hilo actual).
        Flux<Integer> pileOn = Flux.just(1, 2, 3).publish().autoConnect(3)
                .subscribeOn(Schedulers.immediate()); //Forzar la suscripción en el mismo hilo para que podamos observar las interacciones.

        pileOn.subscribe(subscribe(one));
        pileOn.subscribe(subscribe(two));
        pileOn.subscribe(subscribe(three));

        log.debug("one {}", one);
        log.debug("two {}", two);
        log.debug("three {}", three);
    }

    private Consumer<Integer> subscribe(List<Integer> list) {
        return list::add;
    }
}
