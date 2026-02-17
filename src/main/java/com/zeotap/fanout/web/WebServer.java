package com.zeotap.fanout.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import com.zeotap.fanout.core.FanOutEngine;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class WebServer {
    private final FanOutEngine engine;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public WebServer(FanOutEngine engine) {
        this.engine = engine;
    }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        
        // Serve UI
        server.createContext("/", new StaticHandler());
        
        // API
        server.createContext("/api/stats", new StatsHandler());
        server.createContext("/api/ingest", new IngestHandler());

        server.setExecutor(java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor());
        server.start();
        System.out.println("Web Dashboard started at http://localhost:" + port);
    }

    class StatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            System.out.println("[WEB] Request: " + exchange.getRequestMethod() + " " + exchange.getRequestURI());
            if ("GET".equals(exchange.getRequestMethod())) {
                Map<String, Object> metrics = engine.getMetrics();
                String json = objectMapper.writeValueAsString(metrics);
                sendResponse(exchange, 200, json);
            } else {
                sendResponse(exchange, 405, "Method Not Allowed");
            }
        }
    }

    class IngestHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                try {
                    Map<String, Object> record = objectMapper.readValue(exchange.getRequestBody(), Map.class);
                    engine.ingest(record);
                    sendResponse(exchange, 202, "{\"status\":\"accepted\"}");
                } catch (Exception e) {
                    sendResponse(exchange, 400, "Invalid JSON");
                }
            } else {
                sendResponse(exchange, 405, "Method Not Allowed");
            }
        }
    }

    class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Method Not Allowed");
                return;
            }

            String path = exchange.getRequestURI().getPath();
            if ("/".equals(path)) path = "/index.html";
            
            try (InputStream is = getClass().getResourceAsStream(path)) {
                if (is == null) {
                    sendResponse(exchange, 404, "Not Found");
                    return;
                }
                byte[] bytes = is.readAllBytes();
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            }
        }
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
