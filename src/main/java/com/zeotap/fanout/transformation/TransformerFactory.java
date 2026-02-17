package com.zeotap.fanout.transformation;

import java.util.HashMap;
import java.util.Map;

public class TransformerFactory {
    private static final Map<String, Transformer> transformers = new HashMap<>();

    static {
        transformers.put("JSON", new JsonTransformer());
        transformers.put("XML", new XmlTransformer());
        transformers.put("PROTOBUF", new ProtobufTransformer()); // Mock
        transformers.put("AVRO", new AvroTransformer()); // Mock
    }

    public static Transformer getTransformer(String format) {
        Transformer transformer = transformers.get(format.toUpperCase());
        if (transformer == null) {
            throw new IllegalArgumentException("Unknown format: " + format);
        }
        return transformer;
    }
}
