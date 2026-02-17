package com.zeotap.fanout.core;

import com.zeotap.fanout.config.AppConfig;
import com.zeotap.fanout.config.SinkConfig;
import com.zeotap.fanout.ingestion.JsonlScalarReader;
import com.zeotap.fanout.ingestion.SourceReader;
import com.zeotap.fanout.sink.Sink;
import com.zeotap.fanout.sink.SinkFactory;
import com.zeotap.fanout.transformation.Transformer;
import com.zeotap.fanout.transformation.TransformerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public class FanOutEngine {
    private static final Logger logger = LoggerFactory.getLogger(FanOutEngine.class);
    private final AppConfig config;
    private final BlockingQueue<Map<String, Object>> buffer;
    private final List<Consumer> consumers;
    private final ExecutorService executorService;
    private final SourceReader sourceReader;

    // Metrics
    private final AtomicLong processedRecords = new AtomicLong(0);
    private final AtomicLong startTime = new AtomicLong(0);

    public FanOutEngine(AppConfig config) {
        this.config = config;
        this.buffer = new ArrayBlockingQueue<>(10000); // Backpressure buffer
        this.consumers = new ArrayList<>();
        // Use Virtual Threads for high concurrency
        this.executorService = Executors.newVirtualThreadPerTaskExecutor();
        this.sourceReader = new JsonlScalarReader();
    }

    public void run() {
        logger.info("Starting Fan-Out Engine...");
        startTime.set(System.currentTimeMillis());

        // Initialize Sinks & Consumers
        for (SinkConfig sinkConfig : config.getSinks()) {
            Sink sink = SinkFactory.createSink(sinkConfig);
            Transformer transformer = TransformerFactory.getTransformer(sinkConfig.getFormat());
            consumers.add(new Consumer(sink, transformer));
        }

        // Start Producer (Ingestion)
        CompletableFuture<Void> producerFuture = CompletableFuture.runAsync(() -> {
            try {
                sourceReader.read(Paths.get(config.getSourceFile()), buffer);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, Executors.newSingleThreadExecutor()); // Dedicated thread for I/O reading

        // Start Observability Thread
        ScheduledExecutorService monitor = Executors.newScheduledThreadPool(1);
        monitor.scheduleAtFixedRate(this::printStats, 5, 5, TimeUnit.SECONDS);

        // Process records from buffer
        try {
            // Keep running to serve Web Dashboard
            while (true) {
                Map<String, Object> record = buffer.poll(100, TimeUnit.MILLISECONDS);
                if (record != null) {
                    processRecord(record);
                    processedRecords.incrementAndGet();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            monitor.shutdown();
            printStats(); // Final stats
        }
    }

    private void processRecord(Map<String, Object> record) {
        // Fan-out to all sinks in parallel using Virtual Threads
        var futures = consumers.stream()
                .map(consumer -> CompletableFuture.runAsync(() -> {
                    try {
                        Object transformed = consumer.transformer.transform(record);
                        consumer.sink.send(transformed).join(); // internal sink handles async/retries
                    } catch (Exception e) {
                        logger.error("Error dispatching to sink {}", consumer.sink.getName(), e);
                    }
                }, executorService))
                .toArray(CompletableFuture[]::new);
        
        CompletableFuture.allOf(futures).join();
    }

    public void ingest(Map<String, Object> record) {
        if (!buffer.offer(record)) {
            // Drop or throw if full
            logger.warn("Buffer full, dropping record");
        }
    }

    public Map<String, Object> getMetrics() {
        long elapsedSeconds = (System.currentTimeMillis() - startTime.get()) / 1000;
        if (elapsedSeconds == 0) elapsedSeconds = 1;
        long total = processedRecords.get();
        return Map.of(
            "processed", total,
            "throughput", total / elapsedSeconds,
            "uptime", elapsedSeconds,
            "bufferSize", buffer.size()
        );
    }

    private void printStats() {
        Map<String, Object> metrics = getMetrics();
        logger.info("Processed: {} records | Throughput: {} rec/sec", metrics.get("processed"), metrics.get("throughput"));
    }

    private record Consumer(Sink sink, Transformer transformer) {}
}
