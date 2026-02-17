package com.zeotap.fanout.sink;

import com.zeotap.fanout.config.SinkConfig;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;

import java.time.Duration;

public class SinkFactory {

    public static Sink createSink(SinkConfig config) {
        Sink rawSink = switch (config.getType().toUpperCase()) {
            case "REST" -> new RestSink(config.getName());
            case "GRPC" -> new GrpcSink(config.getName());
            default -> new RestSink(config.getName()); // Default to REST
        };

        // Wrap with Rate Limiter
        RateLimiterConfig rateLimiterConfig = RateLimiterConfig.custom()
                .limitRefreshPeriod(Duration.ofSeconds(1))
                .limitForPeriod(config.getRateLimit())
                .timeoutDuration(Duration.ofMillis(500))
                .build();
        
        RateLimiterRegistry rateLimiterRegistry = RateLimiterRegistry.of(rateLimiterConfig);
        RateLimiter rateLimiter = rateLimiterRegistry.rateLimiter(config.getName());

        // Wrap with Retry
        RetryConfig retryConfig = RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofMillis(100))
                .build();
        RetryRegistry retryRegistry = RetryRegistry.of(retryConfig);
        Retry retry = retryRegistry.retry(config.getName());

        return new ResilientSinkWrapper(rawSink, rateLimiter, retry);
    }
}
