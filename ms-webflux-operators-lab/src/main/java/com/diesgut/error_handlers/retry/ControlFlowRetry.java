package com.diesgut.error_handlers.retry;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import reactor.core.publisher.Flux;

import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
public class ControlFlowRetry implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
        var error = new AtomicBoolean();
        Flux<String> producer = Flux.create(sink -> {
            sink.next("I'm a producer");
            if (!error.get()) {
                error.set(true);
                sink.error(new RuntimeException("Error!"));
                log.info("returning a " + RuntimeException.class.getName() + "!");
            }
            else {
                log.info("we've already errored so here's the value");
                sink.next("hello");
            }
            sink.complete();
        });
        Flux<String> retryOnError = producer.retry();
        retryOnError
                .doFirst(() -> log.debug("Init Flux"))
                .doOnNext(value -> {log.debug(value.toString());})
                .doOnComplete(() -> log.debug("End"))
                .subscribe();
        /* output:
        2023-10-30 12:00:00.000 DEBUG [main] - Init Flux
        2023-10-30 12:00:00.000 DEBUG [main] -  I'm a producer
        2023-10-30 12:00:00.000 INFO [main] - returning a java.lang.RuntimeException!

        2023-10-30 12:00:00.000 DEBUG [main] - Init Flux
        2023-10-30 12:00:00.000 DEBUG [main] -  I'm a producer
        2023-10-30 12:00:00.000 INFO [main] - we've already errored so here's the value
        2023-10-30 12:00:00.000 DEBUG [main] - hello
        2023-10-30 12:00:00.000 DEBUG [main] - End FluxSink
        * */
    }
}
