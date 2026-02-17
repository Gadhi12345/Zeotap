package com.zeotap.fanout.ingestion;

import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.BlockingQueue;

/**
 * Interface for reading records from a source file.
 */
public interface SourceReader {
    /**
     * Reads records from the file and puts them into the queue.
     * This method is expected to block until the file is fully processed.
     *
     * @param filePath Path to the source file
     * @param queue    Queue to populate with records
     * @throws InterruptedException if the operation is interrupted
     */
    void read(Path filePath, BlockingQueue<Map<String, Object>> queue) throws InterruptedException;
}
