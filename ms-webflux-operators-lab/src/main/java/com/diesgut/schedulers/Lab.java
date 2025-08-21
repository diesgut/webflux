package com.diesgut.schedulers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

@Slf4j
public class Lab implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
        /*
         * Shedulers types
         * Schedulers.parallel()  Ppool de hilos fijo que coincide con el número de núcleos del procesador. No afecta el orden
         * Schedulers.elastic() //Este pool de hilos elástico ajusta dinámicamente la cantidad de hilos según la carga de trabajo. Se utiliza para tareas E/S o aquellas que requieren hilos que aparecen y desaparecen
         * Schedulers.single() //Utiliza un único hilo para ejecutar todas las operaciones. Este hilo es comúnmente utilizado para tareas que deben ejecutarse de manera serializada, secuencial
         * Schedulers.immediate() //Eejecuta el flujo en el hilo actual de ejecución, es decir, no cambia el hilo de ejecución y se ejecuta de manera sincrónica en el hilo que invoca la suscripción.
         *                      //Cuando se usa Schedulers.immediate(), la ejecución de las operaciones en el Flux o Mono ocurre de manera sincrónica en el hilo actual,
         *                      pero no bloquea el hilo.
         * Schedulers.fromExecutor() //crear un Scheduler a partir de un Executor específico. Esto te da control total sobre cómo se configuran los hilos y te permite utilizar un pool de hilos personalizado.
         * Schedulers.boundedElastic() //diseñado específicamente para operaciones de E/S de larga duración o aquellas que pueden requerir un número de hilos flexible, pero con un límite en la cantidad de hilos creados.
         * */
        Flux.range(1, 5)
                .publishOn(Schedulers.parallel()) //afecta a todo lo que esta debajo de este operador, para que se ejecute en otro hilo
                .map(integer -> {
                    log.debug("m1 Valor {}, Thread {}", integer, Thread.currentThread().getName() + " - " + Thread.currentThread().getId()); //emite los valores en el mismo hilo
                    return integer;
                })
                .map(integer -> {
                    log.debug("m2 Valor {}, Thread {}", integer, Thread.currentThread().getName() + " - " + Thread.currentThread().getId()); //emite los valores en el mismo hilo
                    return integer;
                }).subscribe();
    }
}

