# Load Testing Tool

Groovy/Gradle project that lets you define HTTP workloads at runtime, fan them out across configurable dummy users, capture latency/error metrics with Micrometer, and export a bar-chart report via JFreeChart.

## Features
- Interactive CLI for entering any number of GET/POST requests, think-times, and concurrent user counts.
- Concurrent execution via worker threads that reuse a shared scenario and HTTP client (Apache HttpClient 5).
- Response-time and error tracking per user/request-type using Micrometer with a Prometheus registry.
- Automatic PNG report (`load_test_chart.png`) generated with JFreeChart, color-coding each HTTP verb.
- SLF4J + Logback logging so the tool is ready for production-friendly diagnostics.

## Project Structure
```
app/src/main/groovy/org/example
├─ App.groovy                  # Bootstraps LoadTestRunner
├─ LoadTestRunner.java         # CLI inputs, orchestrates load + reporting
├─ HTTPHandling/               # HttpClient wrapper + result type
├─ loadGeneration/             # LoadGenerator and UserSimulator worker
├─ metricsCollection/          # MetricsCollector (Micrometer + in-memory averages)
└─ reportGeneration/           # ReportGenerator (JFreeChart)
```

## Requirements
- JDK 21 (configured via `JAVA_HOME`).
- Internet access for Gradle to download dependencies on first run.
- Optional: Prometheus or other Micrometer exporters if you want to scrape metrics while the tool runs.

## Getting Started
1. **Install JDK** 21 and set `JAVA_HOME` accordingly.
2. **Clone / open** the project directory.
3. **Run the CLI tool**
   ```bash
   ./gradlew :app:run
   ```
   The Gradle wrapper handles compilation and dependency resolution; no global Gradle install required.

### CLI Workflow
During execution, answer the prompts:
1. URL shared by all requests (per run).
2. Repeatedly enter request type (`GET`/`POST`) and think-time (ms). Choose whether to add more.
3. Provide the number of dummy users to simulate concurrently.

Once user threads finish, a `load_test_chart.png` file appears in the project root summarizing average response times per user/request-type pair. Logs and metrics continue to stream to the console/Prometheus registry.

## Metrics & Reporting
- **Micrometer:** Each request records a timer (`http.response.time`) tagged by user + verb, plus a counter (`http.error.count`) for failures (network issues or non-2xx responses). Average response times are computed from accumulated totals to feed the chart.
- **JFreeChart:** `ReportGenerator` builds a bar chart with custom colors per HTTP verb. The legend highlights which methods appear; unexpected verbs get auto-generated colors.

## Customization Ideas
- Extend `HTTPClientService` to support payloads, headers, or other verbs.
- Swap `PrometheusMeterRegistry` for another Micrometer backend.
- Persist raw metrics to disk/DB for historical runs.
- Enhance `ReportGenerator` with additional chart types (percentiles, error rates, etc.).

## Troubleshooting
- **`JAVA_HOME is not set`**: Ensure `java -version` works in your shell and export `JAVA_HOME` to point at the JDK 21 installation.
- **SLF4J binder warnings**: Already mitigated via Logback; if you add another binding, keep only one on the classpath.
- **Network/API errors**: Non-2xx responses increment error counters and still appear in the chart, so inspect the console/logs for real HTTP status codes.

## License
This repository currently has no explicit license. Add one before sharing publicly.
