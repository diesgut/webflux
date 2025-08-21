package com.diesgut.operators.creation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import reactor.core.publisher.EmitterProcessor;
import reactor.core.publisher.FluxSink;

@Slf4j
public class CreationProcessor {
    public void run(String... args) throws Exception {
        log.debug("INIT 3. CreationProcessor");

        EmitterProcessor<String> processor = EmitterProcessor.create();
        produce(processor.sink());

        processor.doFirst(() -> log.debug("INIT CreationProcessor"))
                .doOnNext(log::debug)
                .subscribe();
    }

    private void produce(FluxSink<String> sink) {
        sink.next("Processor 1");
        sink.next("Processor 2");
        sink.next("Processor 3");
        sink.complete();
    }
}
