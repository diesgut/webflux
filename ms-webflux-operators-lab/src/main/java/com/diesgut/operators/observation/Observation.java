package com.diesgut.operators.observation;

import lombok.extern.slf4j.Slf4j;
import org.reactivestreams.Subscription;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Signal;
import reactor.core.publisher.SignalType;

import java.util.ArrayList;

@Slf4j
public class Observation  implements CommandLineRunner {

    public void run(String... args) throws Exception {
        log.debug("8 Observation");
        var signals = new ArrayList<Signal<Integer>>();
        var nextValues = new ArrayList<Integer>();
        var subscriptions = new ArrayList<Subscription>();
        var exceptions = new ArrayList<Throwable>();
        var finallySignals = new ArrayList<SignalType>();

        Flux<Integer> onFlux = Flux//
                .<Integer>create(sink -> {
                    sink.next(1);
                    sink.next(2);
                    sink.next(3);
                    sink.error(new IllegalArgumentException("oops!"));
                    sink.complete();
                })
                .doFirst(() -> log.debug("Init onFlux"))
                .doOnNext(nextValues::add) //
                .doOnEach(integerSignal -> {
                    if (integerSignal.isOnNext()) {
                        log.debug("Emmit {}", integerSignal.get());
                    } else if (integerSignal.isOnComplete()) {
                        log.debug("Flujo completado");
                    } else if (integerSignal.isOnError()) {
                        log.debug("Error {}", integerSignal.getThrowable().getLocalizedMessage());
                    }
                    signals.add(integerSignal);
                })
                .doOnSubscribe(subscriptions::add)//
                .doOnError(IllegalArgumentException.class, exceptions::add)//
                .doFinally(finallySignals::add);

        onFlux.subscribe();

        log.debug("signals {}",signals.size());
        signals.forEach(integerSignal -> {
            if(integerSignal.isOnNext()){
                log.debug("signal {}", integerSignal.get());
            }
        });

        log.debug("finallySignals {}",finallySignals.size());
        finallySignals.forEach(signalType -> log.debug(signalType.toString()));

        log.debug("subscription {}",subscriptions.size());
        subscriptions.forEach(subscription -> {log.debug(subscription.toString());});

        log.debug("exceptions {}",exceptions.size());
        exceptions.forEach(throwable -> log.debug(throwable.getClass().toString()));

        log.debug("nextValues {}",nextValues.size());
        nextValues.forEach(integer -> log.debug(integer.toString()));

    }
}
