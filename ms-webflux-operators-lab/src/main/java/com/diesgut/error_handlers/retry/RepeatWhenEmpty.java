package com.diesgut.error_handlers.retry;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import reactor.core.publisher.Flux;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class RepeatWhenEmpty implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {

    }
}