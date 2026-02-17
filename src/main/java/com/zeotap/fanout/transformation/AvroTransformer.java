package com.zeotap.fanout.transformation;

import java.util.Map;

public class AvroTransformer implements Transformer {
    @Override
    public Object transform(Map<String, Object> record) {
        // Mock implementation: Just return the map as is, simulating a generic record
        return record;
    }
}
