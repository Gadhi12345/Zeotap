package com.zeotap.fanout.config;

import java.util.List;
import java.util.Map;

public class AppConfig {
    private List<SinkConfig> sinks;
    private String sourceFile;

    public List<SinkConfig> getSinks() {
        return sinks;
    }

    public void setSinks(List<SinkConfig> sinks) {
        this.sinks = sinks;
    }

    public String getSourceFile() {
        return sourceFile;
    }

    public void setSourceFile(String sourceFile) {
        this.sourceFile = sourceFile;
    }
}
