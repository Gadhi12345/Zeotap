package com.zeotap.fanout.transformation;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TransformerTest {

    @Test
    void testJsonTransformer() {
        Transformer transformer = new JsonTransformer();
        Map<String, Object> record = new HashMap<>();
        record.put("key", "value");
        record.put("id", 123);

        Object result = transformer.transform(record);
        assertTrue(result instanceof String);
        String json = (String) result;
        assertTrue(json.contains("\"key\":\"value\""));
        assertTrue(json.contains("\"id\":123"));
    }

    @Test
    void testXmlTransformer() {
        Transformer transformer = new XmlTransformer();
        Map<String, Object> record = new HashMap<>();
        record.put("key", "value");

        Object result = transformer.transform(record);
        assertTrue(result instanceof String);
        String xml = (String) result;
        assertTrue(xml.contains("<HashMap>")); // Jackson default root for Map
        assertTrue(xml.contains("<key>value</key>"));
    }

    @Test
    void testProtobufTransformer() {
        Transformer transformer = new ProtobufTransformer();
        Map<String, Object> record = new HashMap<>();
        record.put("key", "value");

        Object result = transformer.transform(record);
        assertNotNull(result);
        assertTrue(result instanceof byte[]);
    }
}
