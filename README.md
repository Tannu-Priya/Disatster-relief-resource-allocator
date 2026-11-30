# Disaster Relief Resource Allocator (Helping Hand)

A **Java 21 + Spring Boot 3** web application for managing disaster incidents, relief resource inventories, priority-based allocations, greedy multi-zone distribution, and shortest-route dispatch while preserving the original Helping Hand frontend.

## Tech Stack
- **Java 21** (`record` DTOs, enums, OOP entity hierarchy, `java.util.PriorityQueue`, `HashMap`, `ArrayDeque`, `LinkedList`)
- **Spring Boot 3.4.4** (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- **H2 Embedded Database** (with H2 console at `/h2-console`)
- **Frontend**: Preserved HTML5, CSS3, Leaflet map, and JavaScript connected via `api-client.js`

## Key Backend Features & DSA Implementations
- **Disaster & Inventory Management**: CRUD, urgency scoring, status updates, and `ConcurrentHashMap` / `EnumMap` indexing in `ResourceInventoryService` and `DisasterService`.
- **Priority-Based Allocation (`PriorityQueue`)**: `PriorityAllocationQueue` ranks incoming requests by severity weight, urgency score, and FIFO submission time.
- **Greedy Distribution**: `GreedyResourceDistributor` ranks competing disaster zones by severity-weighted victim impact per unit and allocates limited stock greedily.
- **Dijkstra's Shortest Route**: `DijkstraRouter` computes shortest paths across the Indian relief hub network (`HashMap` adjacency list + `PriorityQueue` min-heap) and feeds `map.html` and `dsa.html`.
- **Validation & Exception Handling**: Jakarta Bean Validation (`@Valid`) and `GlobalExceptionHandler` (`@RestControllerAdvice`) returning structured `ApiErrorResponse` JSON.

## How to Run

From `Disatster-relief-resource-allocator-main`:

```bash
# Run tests (JUnit 5 + Spring Boot integration tests)
./mvnw.cmd test

# Start the Spring Boot server (serves both REST APIs and existing HTML frontend)
./mvnw.cmd spring-boot:run
```

If port `8080` is already in use on your machine, run on a custom port:

```bash
./mvnw.cmd spring-boot:run -Dspring-boot.run.arguments="--server.port=8090"
```

Then open `http://localhost:8080` (or `http://localhost:8090`) in your browser.
