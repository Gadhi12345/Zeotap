package com.zeotap.fanout.transformation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

public class JsonTransformer implements Transformer {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Object transform(Map<String, Object> record) {
        try {
            return objectMapper.writeValueAsString(record);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert record to JSON", e);
        }
    }
}
