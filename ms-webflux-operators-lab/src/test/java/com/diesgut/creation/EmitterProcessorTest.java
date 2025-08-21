package com.diesgut.creation;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.EmitterProcessor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;
import reactor.test.StepVerifier;

public class EmitterProcessorTest {
    @Test
    public void emitterProcessor() {
        EmitterProcessor<String> processor = EmitterProcessor.create(); //El método de fábrica EmitterProcessor.create crea un nuevo EmitterProcessor que actúa como una especie de cola.
        produce(processor.sink());
        consume(processor);
    }

    //El método produce publica tres cadenas, 1, 2 y 3, con el EmitterProcessor.
    private void produce(FluxSink<String> sink) {
        sink.next("1");
        sink.next("2");
        sink.next("3");
        sink.complete();
    }

    //El método consume confirma la publicación de los tres elementos.
    private void consume(Flux<String> publisher) {
        StepVerifier //
                .create(publisher)//
                .expectNext("1")//
                .expectNext("2")//
                .expectNext("3")//
                .verifyComplete();
    }
}
