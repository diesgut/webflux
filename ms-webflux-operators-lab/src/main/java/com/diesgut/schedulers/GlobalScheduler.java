package com.diesgut.schedulers;

import lombok.extern.slf4j.Slf4j;
import org.aopalliance.intercept.MethodInterceptor;
import org.springframework.aop.framework.ProxyFactoryBean;
import org.springframework.boot.CommandLineRunner;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class GlobalScheduler  implements CommandLineRunner {
    private final AtomicInteger methodInvocationCounts = new AtomicInteger();
    private String decoratorKey = "diesgut";

    @Override
    public void run(String... args) throws Exception {
        this.addDecorator();

        Flux<Integer> integerFlux = Flux.just(1).delayElements(Duration.ofMillis(1));
        integerFlux.doFirst(() -> log.debug("GlobalScheduler Init"))
                .doOnNext(integer -> log.debug("GlobalSche value: {}", integer))
                .subscribe();

        this.removeDecorator();
    }

    public void addDecorator(){
        Schedulers.resetFactory();
        Schedulers.addExecutorServiceDecorator(this.decoratorKey, (scheduler,
                                                                   scheduledExecutorService) -> this.decorate(scheduledExecutorService));
    }

    public void removeDecorator(){
        Schedulers.resetFactory();
        Schedulers.removeExecutorServiceDecorator(this.decoratorKey);
    }

    private ScheduledExecutorService decorate(ScheduledExecutorService executorService) {
        try {
            var pfb = new ProxyFactoryBean();
            pfb.setProxyInterfaces(new Class[] { ScheduledExecutorService.class });
            pfb.addAdvice((MethodInterceptor) methodInvocation -> {
                var className = methodInvocation.getClass().getName().toLowerCase();
                var methodName = methodInvocation.getMethod().getName().toLowerCase();
                this.methodInvocationCounts.incrementAndGet();
                log.info("className {}, methodName: {}, incrementing...", className, methodName);
                return methodInvocation.proceed();
            });
            pfb.setSingleton(true);
            pfb.setTarget(executorService);
            return (ScheduledExecutorService) pfb.getObject();
        }
        catch (Exception e) {
            log.error("Error", e);
        }
        return null;
    }
}
