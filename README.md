# Observability Skeleton

## Build and Run
- **Verify tools:** `java -version` (Java 17) and `mvn -v`
- **Build JAR:** `mvn clean package`
- **Run without agent:** `mvn spring-boot:run` (starts on `http://localhost:8080`)

## Run with OpenTelemetry Java Agent
**Pre-requirement: Need have `opentelemetry-javaagent.jar`, can be downloaded from [here](https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/latest/download/opentelemetry-javaagent.jar)**
- **Console telemetry (PowerShell):** `java -javaagent:opentelemetry-javaagent.jar "-Dotel.service.name=observability-skeleton" "-Dotel.traces.exporter=console" "-Dotel.metrics.exporter=console" "-Dotel.metric.export.interval=20000" "-Dotel.logs.exporter=console" -jar target\observability-skeleton-0.0.1-SNAPSHOT.jar`

## Exposed Endpoints & Traffic Commands
- **Create user (`201` / `409`):** `curl.exe -i -X POST http://localhost:8080/users -H "Content-Type: application/json" -d '{\"name\":\"Alice\",\"email\":\"alice@example.com\"}'`
- **Get user (`200` / `404`):** `curl.exe -i http://localhost:8080/users/1`
- **Delete user (`204` / `404`):** `curl.exe -i -X DELETE http://localhost:8080/users/1`
- **Trigger failure (`404`):** `curl.exe -i -X DELETE http://localhost:8080/users/999`

## Where to View Telemetry
- **Traces:** Printed in the app console by `LoggingSpanExporter`.
- **Metrics:** Printed in the app console by `LoggingMetricExporter` every 20s.
- **Logs:** Printed in the app console with `operation`, `user.id`, and matching `[trace_id=... span_id=...]` context.

## Manual vs Automatic Instrumentation
- **Automatic instrumentation:** Provided by `opentelemetry-javaagent.jar` for top-level HTTP server spans (`GET /users/{id}`, `POST /users`, `DELETE /users/{id}`) and Logback MDC trace context.
- **Manual instrumentation:** Implemented in `UserService` for child spans (`create-user`, `delete-user` with `operation.name`, `user.id`, and error recording), metrics (`users.operation.count`, `users.operation.duration`), and lifecycle logs (`getUser` has no manual span).
