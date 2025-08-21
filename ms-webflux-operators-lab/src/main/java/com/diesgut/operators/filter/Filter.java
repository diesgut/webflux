package com.diesgut.operators.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Slf4j
public class Filter {
    public void run(String... args) throws Exception {
        log.debug("6 Filter");

        log.debug("Take"); //Toma los primeros n elementos.
        fluxRange(10).take(3)
                .doOnNext(intElement -> log.debug("Take Element "+intElement))
                .subscribe();

        var count = 4;
        fluxRange(10).takeUntil(i -> i == (count - 1))
                .doOnNext(intElement -> log.debug("Take Until Element "+intElement))
                .subscribe();

        log.debug("Filter");
        fluxRange(10).filter(i -> i % 2 == 0)
                .doOnNext(intElement -> log.debug("Pair Number "+intElement))
                .subscribe();

        log.debug("Skip"); //Omite los primeros N elementos
        fluxRange(10).skip(3)
                .doOnNext(intElement -> log.debug("Not skipped Element "+intElement))
                .subscribe();


        fluxRange(10).skipWhile(integer ->  integer < 4)
                .doOnNext(intElement -> log.debug("Skipped , skipWhile "+intElement))
                .subscribe();
    }

    private Flux<Integer> fluxRange(int limit) {
        return Flux.range(0, limit);
    }
}
