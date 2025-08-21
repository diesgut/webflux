package com.diesgut.schedulers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class ScheduleHook implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
        log.debug("ScheduleHook");
        var counter = new AtomicInteger();
        Schedulers.onScheduleHook("my hook", runnable -> () -> {
            var threadName = Thread.currentThread().getName();
            counter.incrementAndGet();
            log.debug("### before execution: {}", threadName);
            runnable.run();
            log.debug("### after execution: {}", threadName);
        });
        Flux<Integer> integerFlux = Flux.just(1, 2, 3).delayElements(Duration.ofMillis(1))
                .subscribeOn(Schedulers.immediate()); //ejecuta solo en el hilo actual

        integerFlux.doFirst(() -> log.debug("ScheduleHook init"))
                .doOnNext(integer -> log.debug("ScheduleHook value {}", integer))
                .doOnComplete(() -> log.debug("Counter {}", counter.get()))
                .subscribe();


        ;
    }
}
