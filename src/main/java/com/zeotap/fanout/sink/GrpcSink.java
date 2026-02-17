package com.zeotap.fanout.sink;

public class GrpcSink extends BaseSink {

    public GrpcSink(String name) {
        super(name);
    }

    @Override
    protected void process(Object data) throws Exception {
        simulateLatency(10, 50); // gRPC is faster
        System.out.println("[gRPC] Stream " + name + " : " + data.toString().length() + " bytes");
    }
}
