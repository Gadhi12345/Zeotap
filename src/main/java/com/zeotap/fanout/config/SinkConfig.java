package com.zeotap.fanout.config;

public class SinkConfig {
    private String name;
    private String type; // REST, GRPC, KAFKA, DB
    private String format; // JSON, PROTOBUF, XML, AVRO
    private int rateLimit; // req/sec
    private String endpoint; // Make this optional/generic

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public int getRateLimit() {
        return rateLimit;
    }

    public void setRateLimit(int rateLimit) {
        this.rateLimit = rateLimit;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }
}
