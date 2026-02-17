package com.zeotap.fanout.ingestion;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.BlockingQueue;

public class JsonlScalarReader implements SourceReader {
    private static final Logger logger = LoggerFactory.getLogger(JsonlScalarReader.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void read(Path filePath, BlockingQueue<Map<String, Object>> queue) {
        logger.info("Starting ingestion from file: {}", filePath);
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    Map<String, Object> record = objectMapper.readValue(line, new TypeReference<>() {});
                    queue.put(record); // Blocks if queue is full
                } catch (IOException e) {
                    logger.error("Failed to parse line: {}", line, e);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    logger.warn("Ingestion interrupted");
                    break;
                }
            }
        } catch (IOException e) {
            logger.error("Error reading file: {}", filePath, e);
            throw new RuntimeException(e);
        }
        logger.info("Finished ingestion from file: {}", filePath);
    }
}
