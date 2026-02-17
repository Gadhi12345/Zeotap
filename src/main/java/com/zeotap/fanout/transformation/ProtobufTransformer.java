package com.zeotap.fanout.transformation;

import java.nio.charset.StandardCharsets;
import java.util.Map;

public class ProtobufTransformer implements Transformer {
    @Override
    public Object transform(Map<String, Object> record) {
        // Mock implementation: Convert to a string representation that looks like protobuf debug output
        return ("Protobuf(bytes=" + record.toString() + ")").getBytes(StandardCharsets.UTF_8);
    }
}
