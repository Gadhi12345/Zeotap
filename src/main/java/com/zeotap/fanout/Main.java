package com.zeotap.fanout;

import com.zeotap.fanout.config.AppConfig;
import com.zeotap.fanout.config.ConfigLoader;
import com.zeotap.fanout.core.FanOutEngine;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java -jar fanout-engine.jar <config-path.yaml>");
            System.exit(1);
        }

        String configPath = args[0];
        try {
            AppConfig config = ConfigLoader.load(configPath);
            
            FanOutEngine engine = new FanOutEngine(config);
            
            // Start Web Server
            new com.zeotap.fanout.web.WebServer(engine).start(8090);
            
            engine.run();
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}
