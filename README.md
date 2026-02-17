# High-Throughput Fan-Out Engine

A high-performance Java application designed to ingest large datasets and distribute them to multiple downstream sinks with different formats and rate limits.

## Architecture

The system follows a **Producer-Consumer** architecture using the **Fan-Out** pattern.

```mermaid
graph LR
    Source["File Source"] -->|Reads Line by Line| Buffer["BlockingQueue"]
    Buffer -->|Pulls| Engine["FanOutEngine"]
    Engine -->|Virtual Thread| RestSink["REST Sink (JSON)"]
    Engine -->|Virtual Thread| GrpcSink["gRPC Sink (Protobuf)"]
    Engine -->|Virtual Thread| DbSink["DB Sink (Avro)"]
    
    subgraph FanOut Logic
    RestSink -->|Rate Limit + Retry| ExternalAPI
    GrpcSink -->|Rate Limit + Retry| ExternalService
    end
```

### Components
1.  **Ingestion Layer**: Reads data from files without loading the entire file into memory (Streaming), utilizing `BufferedReader`.
2.  **Transformation Layer**: Uses the **Strategy Pattern** to transform data into JSON, XML, Protobuf, or Avro formats.
3.  **Distribution Layer**:
    -   **Sinks**: Mock implementations for REST, gRPC, etc.
    -   **Resilience**: Wraps sinks with **Rate Limiter** and **Retry** mechanisms using Resilience4j.
4.  **Concurrency**: Uses **Java 21 Virtual Threads** (`Executors.newVirtualThreadPerTaskExecutor()`) to handle thousands of concurrent I/O operations efficiently.

## Design Decisions

-   **Backpressure**: A `BlockingQueue` with a fixed capacity (10,000) acts as a buffer. The `SourceReader` blocks when the queue is full, preventing Out-Of-Memory (OOM) errors.
-   **Concurrency**: Virtual Threads are used because the workload is I/O bound (waiting for sinks). This allows us to scale to thousands of concurrent requests without the overhead of OS threads.
-   **Resilience**: A generic `ResilientSinkWrapper` decorates any internal Sink implementation, ensuring consistent retry and throttling behavior across all sink types.

## Setup & Run

### Prerequisites
-   Java 21+
-   Maven 3.8+

### Build

```bash
mvn clean package
```

### Run

```bash
java -jar target/fanout-engine-1.0-SNAPSHOT.jar config.yaml
```

### Configuration (`config.yaml`)

```yaml
sourceFile: "path/to/input.jsonl"
sinks:
  - name: "MyRestSink"
    type: "REST"
    format: "JSON"
    rateLimit: 50
```

## Testing

Run unit and integration tests:

```bash
mvn test
```
