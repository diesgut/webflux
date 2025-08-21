package com.diesgut.error_handlers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
public class ErrorHandlers implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
        log.debug("ErrorHandlers");

        Flux<Integer> resultsInError = Flux.just(1, 2, 3).flatMap(counter -> {
            if (counter == 2) {
                return Flux.error(new IllegalArgumentException("Oops!"));
            }
            else {
                return Flux.just(counter);
            }
        });

        log.debug("On Resume");
        Flux<Integer> integerFlux = resultsInError
                .onErrorResume(IllegalArgumentException.class, e -> Flux.just(3, 2, 1));

        var first = new ArrayList<Integer>();
        integerFlux.subscribe(first::add);
        log.debug("Result 1 {}", first); //[1, 3, 2, 1]

        log.debug("onErrorReturn");
        Flux<Integer> integerFlux2 = resultsInError.onErrorReturn(0); //only return one value
        var second = new ArrayList<Integer>();
        integerFlux2.subscribe(second::add); //[1, 0]
        log.debug("Result 2 {}", second);

        log.debug("errorMap");
        var counter = new AtomicInteger();
        Flux<Integer> resultsInErrorMap = Flux.error(new IllegalArgumentException("oops!"));
        Flux<Integer> errorHandlingStream = resultsInErrorMap
                .onErrorMap(IllegalArgumentException.class, ex -> new GenericException(ex))
                .doOnError(GenericException.class, ge -> counter.incrementAndGet())
                .doFinally(signalType -> log.debug("Error map count {}", counter.get()));
        errorHandlingStream.subscribe();

    }

    static class GenericException extends RuntimeException {
        public GenericException(Exception ex){
            super(ex);
        }
    }
}

