package com.zeotap.fanout.core;

import com.zeotap.fanout.config.AppConfig;
import com.zeotap.fanout.config.SinkConfig;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class FanOutEngineTest {

    @Test
    void testEngineExecution() throws IOException {
        // Create temporary config and input file
        Path tempConfigFile = Files.createTempFile("config", ".yaml");
        Path tempInputFile = Files.createTempFile("input", ".jsonl");

        // Write sample data
        Files.writeString(tempInputFile, "{\"id\": 1, \"name\": \"Alice\"}\n{\"id\": 2, \"name\": \"Bob\"}");

        // Create Config object manually (mocking loading)
        AppConfig config = new AppConfig();
        config.setSourceFile(tempInputFile.toString());
        
        List<SinkConfig> sinks = new ArrayList<>();
        SinkConfig sink1 = new SinkConfig();
        sink1.setName("sink1");
        sink1.setType("REST");
        sink1.setFormat("JSON");
        sink1.setRateLimit(10);
        sinks.add(sink1);
        
        config.setSinks(sinks);

        // Run Engine
        FanOutEngine engine = new FanOutEngine(config);
        
        // Just verify it runs without exception
        assertDoesNotThrow(engine::run);

        // Cleanup
        Files.deleteIfExists(tempConfigFile);
        Files.deleteIfExists(tempInputFile);
    }
}
