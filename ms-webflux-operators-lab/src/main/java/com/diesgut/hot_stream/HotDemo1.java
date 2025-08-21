package com.diesgut.hot_stream;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import reactor.core.publisher.EmitterProcessor;
import reactor.core.publisher.FluxSink;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Slf4j
public class HotDemo1 implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
        log.debug("HotDemo1");

        var first = new ArrayList<Integer>();
        var second = new ArrayList<Integer>();

        EmitterProcessor<Integer> emitter = EmitterProcessor.create(2);

        FluxSink<Integer> sink = emitter.sink();
        emitter.subscribe(collect(first));
        sink.next(1);
        sink.next(2);

        emitter.subscribe(collect(second));
        sink.next(3);
        sink.complete();
        log.debug("first {}", first); //first [1, 2, 3]
        log.debug("second {}", second); //second [3]
    }

    Consumer<Integer> collect(List<Integer> collection) {
        return collection::add;
    }
}
