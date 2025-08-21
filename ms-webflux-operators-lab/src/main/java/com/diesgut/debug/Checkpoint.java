package com.diesgut.debug;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
public class Checkpoint implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
        var stackTrace = new AtomicReference<String>();
        var checkpoint = Flux
                .error(new IllegalArgumentException("Oops!")).checkpoint() //
                .delayElements(Duration.ofMillis(1))
                .onErrorResume(throwable -> {
                    stackTrace.set(stackTraceToString(throwable));
                    return Mono.just(1);
                });
        checkpoint.doFinally(signalType -> {
            log.debug("Error en flux : {}", stackTrace);
        }).subscribe();
    }

    private static String stackTraceToString(Throwable throwable) {
        try (var sw = new StringWriter(); var pw = new PrintWriter(sw)) {
            throwable.printStackTrace(pw);
            return sw.toString();
        } catch (Exception ioEx) {
            throw new RuntimeException(ioEx);
        }
    }
}
