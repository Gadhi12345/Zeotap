package com.zeotap.fanout.sink;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

public abstract class BaseSink implements Sink {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final String name;

    public BaseSink(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    /**
     * Simulates network latency.
     */
    protected void simulateLatency(int minMs, int maxMs) {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(minMs, maxMs));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public CompletableFuture<Boolean> send(Object data) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                process(data);
                return true;
            } catch (Exception e) {
                logger.error("Sink {} failed to process data", name, e);
                throw new RuntimeException(e);
            }
        });
    }

    protected abstract void process(Object data) throws Exception;
}
