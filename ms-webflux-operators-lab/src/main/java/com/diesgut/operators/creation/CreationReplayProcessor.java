package com.diesgut.operators.creation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;
import reactor.core.publisher.ReplayProcessor;

@Slf4j
@Order(4)
public class CreationReplayProcessor {
    public void run(String... args) throws Exception {
        log.debug("INIT 4 CreationReplayProcessor");

        int historySize = 2; //solo mostrara los ultimos 2 elementos
        boolean unbounded = false;
        ReplayProcessor<String> processor = ReplayProcessor.create(historySize,
                unbounded);
        produce(processor.sink());
        consume(processor);
    }

    private void produce(FluxSink<String> sink) {
        sink.next("1");
        sink.next("2");
        sink.next("3");
        sink.complete();
    }
    private void consume(Flux<String> publisher) {
        for (int i = 0; i < 5; i++)
            publisher.doFirst(() -> log.debug("INIT CreationReplayProcessor"))
                    .doOnNext(log::debug)
                    .subscribe();
    }
}
