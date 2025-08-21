package com.diesgut.operators.transformation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
public class Handler {
    public void run(String... args) throws Exception {
        log.debug("9 Handler");

        this.handle(5, 4)
                .doOnNext(integer -> log.debug("Handler Integer {}", integer))
                .subscribe();

    }

    Flux<Integer> handle(int max, int indexThrowError) {
        return Flux
                .range(0, max).handle((value, sink) -> {
            var upTo = Stream.iterate(0, i -> i < indexThrowError, i -> i + 1)
                    .collect(Collectors.toList());
            if (upTo.contains(value)) {
                sink.next(value);
                return;
            }
            if (value == indexThrowError) {
                sink.error(new IllegalArgumentException("No 4 for you!"));
                return;
            }
            sink.complete();
        });
    }
}
