package com.diesgut.schedulers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class SchedulersSubscribeOn implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
        log.debug("SchedulersSubscribeOn");

        var threadName = SchedulersSubscribeOn.class.getName();
        var map = new ConcurrentHashMap<String, AtomicInteger>();
        var executor = Executors.newFixedThreadPool(5, runnable -> {
            Runnable wrapper = () -> {
                var key = Thread.currentThread().getName();
                var result = map.computeIfAbsent(key, s -> new AtomicInteger());
                log.debug("key {}, result {}", key, result);
                result.incrementAndGet();
                runnable.run();
            };
            return new Thread(wrapper, threadName);
        });
        //Creamos nuestro propio Scheduler utilizando un Executor personalizado
        Scheduler scheduler = Schedulers.fromExecutor(executor);
        Flux<Integer> integerFlux = Flux.range(1, 10).subscribeOn(scheduler);

        integerFlux.doOnNext(integer -> log.debug("Value {}", integer))
                .doFinally(signal -> map.forEach((k, v) -> log.info(k + '=' + v)))
                .subscribe();


    }
}
