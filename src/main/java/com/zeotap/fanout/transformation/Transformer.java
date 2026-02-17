package com.zeotap.fanout.transformation;

import java.util.Map;

/**
 * Strategy interface for transforming data into sink-specific formats.
 */
public interface Transformer {
    /**
     * Transforms a generic record map into the target format.
     *
     * @param record The raw record
     * @return The transformed record (String, byte[], or Object)
     */
    Object transform(Map<String, Object> record);
}
