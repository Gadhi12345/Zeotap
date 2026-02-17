package com.zeotap.fanout.sink;

public class RestSink extends BaseSink {

    public RestSink(String name) {
        super(name);
    }

    @Override
    protected void process(Object data) throws Exception {
        simulateLatency(50, 200); // Simulate network (50-200ms)
        // Simulate random failure (1% chance)
        // if (Math.random() < 0.01) throw new RuntimeException("500 Internal Server Error");
        // Keeping it stable for now
        System.out.println("[REST] POST " + name + " : " + data.toString().substring(0, Math.min(50, data.toString().length())) + "...");
    }
}
