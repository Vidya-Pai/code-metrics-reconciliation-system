# Real-Time Code Metrics Reconciliation System

## 1. Project Title
**Real-Time Code Metrics Reconciliation System for Distributed Development Teams**

---

## 2. Problem Statement
In a distributed development environment, multiple tools — CI pipelines, IDE plugins, and local
static analyzers — independently compute code metrics for the same source files. Because these
tools run asynchronously, events can arrive out of order, conflict with each other, or be
submitted more than once.

Without a reconciliation layer, the "current" metric state for a file is simply the value of
the *last event to arrive*, which is non-deterministic and unreliable.

---

## 3. Motivation
This project demonstrates backend engineering concepts that go well beyond CRUD:

* **Idempotency** — safe to retry any submission.
* **Deterministic conflict resolution** — same inputs always produce the same output.
* **Out-of-order event handling** — arrival order does not affect correctness.
* **Immutable audit trail** — every decision is explainable.
* **Replayability** — historical events reproduce the same final state.

---

## 4. Features
| Feature | Detail |
|---|---|
| Event ingestion | `POST /api/events` accepts metric events from any source |
| Idempotency | Duplicate `eventId` returns HTTP 409, no side-effects |
| Conflict resolution | Deterministic 4-rule reconciliation engine |
| Out-of-order safety | Events evaluated by rules, not arrival order |
| Audit trail | Every reconciliation decision stored immutably |
| Metric query | `GET /api/metrics/**` returns current winning state |
| Audit query | `GET /api/audit/**` returns full decision history |
| Replay | `POST /api/replay` re-processes historical events deterministically |

---

## 5. Architecture

```
HTTP Request
     │
     ▼
Controller          ← parse & validate DTO (@Valid)
     │
     ▼
EventService        ← orchestrate: idempotency check, save, reconcile, audit
     │
     ├──► ReconciliationEngine   ← PURE domain logic, no Spring/DB dependencies
     │         └──► EventComparator   ← applies 4 comparison rules
     │         └──► SourcePriorityResolver  ← centralised priority table
     │
     ├──► MetricEventRepository       ← metric_events table
     ├──► ReconciledMetricRepository  ← reconciled_metrics table
     └──► AuditLogRepository          ← audit_logs table
```

The `reconciliation` package has **zero** Spring or JPA dependencies — it can be tested
with plain JUnit without starting a Spring context.

---

## 6. Technology Stack
| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Persistence | Spring Data JPA + Hibernate |
| Database | MySQL 8 |
| Validation | Jakarta Bean Validation |
| Build | Maven |
| Testing | JUnit 5 + Mockito |
| Boilerplate reduction | Lombok |

---

## 7. Database Design

### `metric_events`
Stores every incoming event. **Never deleted or overwritten.**

| Column | Type | Notes |
|---|---|---|
| id | BIGINT PK | Auto-increment |
| event_id | VARCHAR | Unique — idempotency key |
| source_id | VARCHAR | e.g. `ci-job-123` |
| file_path | VARCHAR | e.g. `/src/Service.java` |
| method_count | INT | >= 0 |
| comment_density | DOUBLE | 0–100 |
| complexity | INT | >= 0 |
| event_timestamp | TIMESTAMP | From the event payload |
| revision | VARCHAR | Optional VCS revision |
| status | ENUM | RECEIVED / RECONCILED / IGNORED / DUPLICATE |
| created_at | TIMESTAMP | Server insert time |

### `reconciled_metrics`
One row per file — the current winning state.

| Column | Type | Notes |
|---|---|---|
| id | BIGINT PK | |
| file_path | VARCHAR UNIQUE | One state per file |
| method_count | INT | |
| comment_density | DOUBLE | |
| complexity | INT | |
| winning_event_id | VARCHAR | FK (logical) to metric_events |
| source_id | VARCHAR | |
| event_timestamp | TIMESTAMP | |
| revision | VARCHAR | |
| reconciled_at | TIMESTAMP | Last update time |

### `audit_logs`
Immutable records of every reconciliation decision.

| Column | Type | Notes |
|---|---|---|
| id | BIGINT PK | |
| event_id | VARCHAR | Event considered in this decision |
| file_path | VARCHAR | |
| source_id | VARCHAR | |
| previous_event_id | VARCHAR | Previous winner (`REPLAY` for replay runs) |
| resolution_reason | VARCHAR(1000) | Human-readable decision explanation |
| reconciled_metrics | VARCHAR(2000) | JSON snapshot of winning metrics |
| reconciled_at | TIMESTAMP | Decision time |

---

## 8. Reconciliation Rules

The engine applies four rules in strict priority order. Rules are implemented in
`EventComparator` and the decision is never dependent on database insertion order.

| Rule | Condition | Winner |
|---|---|---|
| 1 | Source priority differs | CI (3) > IDE (2) > LOCAL (1) > unknown (0) |
| 2 | Same priority, timestamps differ | Later `event_timestamp` wins |
| 3 | Same timestamp, revisions differ | Lexicographically higher revision wins |
| 4 | All else equal | Lexicographically higher `event_id` wins |

### Canonical Replay Order
`event_timestamp ASC → source_priority ASC → revision ASC → event_id ASC`

This order, combined with the pairwise comparison rules, guarantees the same final state
for any permutation of the same event set.

---

## 9. API Documentation

### POST /api/events — Ingest a metric event

**Request:**
```json
{
  "eventId": "ci-job-123-run-1",
  "sourceId": "ci-job-123",
  "filePath": "/src/main/java/com/example/Service.java",
  "metrics": {
    "methodCount": 15,
    "commentDensity": 22.5,
    "complexity": 7
  },
  "timestamp": "2026-08-15T10:00:00Z",
  "revision": "abc123"
}
```

**Response 202 Accepted:**
```json
{
  "filePath": "/src/main/java/com/example/Service.java",
  "methodCount": 15,
  "commentDensity": 22.5,
  "complexity": 7,
  "sourceId": "ci-job-123",
  "winningEventId": "ci-job-123-run-1",
  "eventTimestamp": "2026-08-15T10:00:00Z",
  "revision": "abc123",
  "reconciledAt": "2026-08-15T04:30:05Z"
}
```

**Response 409 Conflict (duplicate eventId):**
```json
{
  "timestamp": "2026-08-15T04:30:06Z",
  "status": 409,
  "error": "Duplicate Event",
  "message": "Event with ID 'ci-job-123-run-1' already exists. Duplicate submission ignored.",
  "path": "/api/events"
}
```

---

### GET /api/metrics/{filePath} — Query current state

**Request:**
```
GET /api/metrics/src/main/java/com/example/Service.java
```

**Response 200 OK:** Same structure as the ingest response.

**Response 404 Not Found:**
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "No reconciled metrics found for filePath: /src/main/java/com/example/Service.java"
}
```

---

### POST /api/replay — Replay events for a file

**Request:**
```json
{ "filePath": "/src/main/java/com/example/Service.java" }
```

**Response 200 OK:** Returns the deterministic reconciled state after replaying all events.

---

### GET /api/audit/{filePath} — Audit history

**Response 200 OK:**
```json
[
  {
    "eventId": "ci-job-123-run-1",
    "filePath": "/src/main/java/com/example/Service.java",
    "sourceId": "ci-job-123",
    "previousEventId": "ide-evt-55",
    "resolutionReason": "Source 'ci-job-123' has higher priority than 'ide-plugin-1'.",
    "reconciledMetrics": "{\"winningEventId\":\"ci-job-123-run-1\",\"methodCount\":15,\"commentDensity\":22.50,\"complexity\":7}",
    "reconciledAt": "2026-08-15T04:30:05Z"
  }
]
```

---

## 10. Example Requests (cURL)

```bash
# Ingest an event
curl -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "ci-run-001",
    "sourceId": "ci-job-123",
    "filePath": "/src/main/java/com/example/Service.java",
    "metrics": { "methodCount": 15, "commentDensity": 22.5, "complexity": 7 },
    "timestamp": "2026-08-15T10:00:00Z",
    "revision": "abc123"
  }'

# Query current metrics (URL-encode the slash as %2F)
curl http://localhost:8080/api/metrics/src/main/java/com/example/Service.java

# Replay events for a file
curl -X POST http://localhost:8080/api/replay \
  -H "Content-Type: application/json" \
  -d '{ "filePath": "/src/main/java/com/example/Service.java" }'

# Query audit history
curl http://localhost:8080/api/audit/src/main/java/com/example/Service.java
```

---

## 11. Replay Mechanism

Replay is implemented in `ReplayService`. It:

1. Loads **all** historical events for the file from `metric_events` (events are never deleted).
2. Sorts them in **canonical order**: `eventTimestamp ASC → sourcePriority ASC → revision ASC → eventId ASC`.
3. Feeds them one-by-one through the **same** `ReconciliationEngine` used for live ingestion.
4. Writes audit records tagged with `previousEventId = "REPLAY"` to distinguish them from live decisions.
5. Updates the `reconciled_metrics` table with the deterministic replay winner.

> The canonical ordering ensures that the same set of events **always** produces the same
> final state, regardless of the order in which they were originally received.

---

## 12. Idempotency Approach

Every event payload **must** include a client-generated `eventId` (UUID or similar unique string).

When `POST /api/events` is called:
1. The service calls `MetricEventRepository.existsByEventId(eventId)`.
2. If it exists → throw `DuplicateEventException` → HTTP 409 Conflict is returned immediately.
3. No event is saved, no reconciliation runs, no audit record is created.

The `event_id` column has a `UNIQUE` database constraint as a second safety net.

---

## 13. Audit Mechanism

Every call to `EventService.ingestEvent()` — including cases where the new event **loses** —
produces an `AuditLog` record containing:

| Field | Description |
|---|---|
| `eventId` | The event that was considered |
| `previousEventId` | The previous winner (null for first event) |
| `resolutionReason` | Human-readable explanation e.g. "CI source has higher priority than IDE source." |
| `reconciledMetrics` | JSON snapshot of the winner's metric values |
| `reconciledAt` | Timestamp of the decision |

Audit records are **never** modified after creation.

---

## 14. Testing

### Unit Tests (no Spring context, runs instantly)
* `ReconciliationEngineTest` — 8 scenarios covering all 4 rules, out-of-order, late events, and determinism.
* `EventServiceTest` — Mockito-based tests for duplicate detection and idempotency.

### Running Tests
```bash
mvn test
```

---

## 15. Fixture Structure

```
src/test/resources/fixtures/
├── duplicate/        events.json + expected.txt   (idempotency)
├── conflict/         events.json + expected.txt   (CI vs IDE)
├── out-of-order/     events.json + expected.txt   (arrival order independence)
├── invalid/          events.json + expected.txt   (validation rejection)
├── late-event/       events.json + expected.txt   (old event arrives late)
└── replay/           events.json + expected.txt   (deterministic replay)
```

Each `expected.txt` documents the expected HTTP response, winning event, and audit reason.

---

## 16. Setup Instructions

### Prerequisites
* Java 17+
* Maven 3.8+
* MySQL 8.0+

### MySQL Setup
```sql
CREATE DATABASE codemetrics_db;
-- Then create a user or use root with your password.
```

### Configuration
Edit `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/codemetrics_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root
    password: YOUR_PASSWORD_HERE
```

Hibernate will auto-create all tables on first run (`ddl-auto: update`).

---

## 17. How to Run

```bash
# From the project root (codemetrics/)
mvn spring-boot:run
```

The server starts on `http://localhost:8080`.

---

## 18. How to Test

```bash
# Run all unit tests
mvn test

# Run tests with verbose output
mvn test -Dsurefire.useFile=false
```

---

## 19. Canonical Ordering Decision

> **Why not simply use the latest timestamp?**
>
> Because a CI job from yesterday is still more authoritative than an IDE plugin from today.
> Source priority (Rule 1) must take precedence over wall-clock time. Timestamp is only used
> as a tiebreaker when two events come from the same priority tier.

---

## 20. Future Enhancements

* **Flyway migrations** — Replace `ddl-auto: update` with versioned SQL migrations.
* **Pagination** — Add paging to `GET /api/audit` for files with thousands of events.
* **Per-file source priority overrides** — Allow teams to configure custom source rankings.
* **Metrics dashboard** — A read-only REST endpoint summarising all files and their winning sources.
* **Integration tests** — Use `@SpringBootTest` + H2 in-memory DB for end-to-end REST layer tests.
* **Optimistic locking** — Add `@Version` to `ReconciledMetric` to guard against concurrent updates.
