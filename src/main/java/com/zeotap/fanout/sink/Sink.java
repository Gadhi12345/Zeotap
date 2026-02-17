package com.zeotap.fanout.sink;

import java.util.concurrent.CompletableFuture;

/**
 * Interface for a Data Sink.
 */
public interface Sink {
    /**
     * Sends the data to the sink.
     *
     * @param data The transformed data
     * @return A CompletableFuture representing the completion of the operation.
     */
    CompletableFuture<Boolean> send(Object data);

    String getName();
}
