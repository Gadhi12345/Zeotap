package com.zeotap.fanout.sink;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.retry.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public class ResilientSinkWrapper implements Sink {
    private static final Logger logger = LoggerFactory.getLogger(ResilientSinkWrapper.class);
    private final Sink delegate;
    private final RateLimiter rateLimiter;
    private final Retry retry;

    public ResilientSinkWrapper(Sink delegate, RateLimiter rateLimiter, Retry retry) {
        this.delegate = delegate;
        this.rateLimiter = rateLimiter;
        this.retry = retry;
    }

    @Override
    public CompletableFuture<Boolean> send(Object data) {
        // executeSupplier applies the retry and rate limiter logic to the call
        Supplier<Boolean> decoratedSupplier = Retry.decorateSupplier(retry, 
            RateLimiter.decorateSupplier(rateLimiter, () -> {
                try {
                    // We need to join the future here to ensure resilience4j tracks the execution
                    return delegate.send(data).join();
                } catch (Exception e) {
                   throw new RuntimeException(e);
                }
            })
        );

        return CompletableFuture.supplyAsync(() -> {
            try {
                return decoratedSupplier.get();
            } catch (Exception e) {
                logger.error("Failed to send data to sink after retries: {}", delegate.getName(), e);
                return false;
            }
        });
    }

    @Override
    public String getName() {
        return delegate.getName();
    }
}
