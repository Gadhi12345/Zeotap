package com.zeotap.fanout.transformation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

import java.util.Map;

public class XmlTransformer implements Transformer {
    private final XmlMapper xmlMapper = new XmlMapper();

    @Override
    public Object transform(Map<String, Object> record) {
        try {
            // Root name is required for XML
            return xmlMapper.writeValueAsString(record);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert record to XML", e);
        }
    }
}
