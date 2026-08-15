package com.example.codemetrics.reconciliation;

import com.example.codemetrics.entity.EventStatus;
import com.example.codemetrics.entity.MetricEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the ReconciliationEngine.
 *
 * These tests have ZERO Spring / database dependencies — they test pure business logic.
 * This validates that the engine is correctly isolated in its own layer.
 */
class ReconciliationEngineTest {

    private ReconciliationEngine engine;

    private static final String FILE = "/src/main/java/com/example/Service.java";

    @BeforeEach
    void setup() {
        SourcePriorityResolver resolver = new SourcePriorityResolver();
        EventComparator comparator      = new EventComparator(resolver);
        engine = new ReconciliationEngine(comparator, resolver);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private MetricEvent event(String eventId, String sourceId, String timestamp,
                              String revision, int complexity) {
        return MetricEvent.builder()
                .eventId(eventId)
                .sourceId(sourceId)
                .filePath(FILE)
                .methodCount(5)
                .commentDensity(20.0)
                .complexity(complexity)
                .eventTimestamp(Instant.parse(timestamp))
                .revision(revision)
                .status(EventStatus.RECEIVED)
                .build();
    }

    // ── Test 1: First event for a file becomes the winner automatically ───────

    @Test
    @DisplayName("Test 1 – First event wins automatically (no current winner)")
    void firstEventWins() {
        MetricEvent e = event("evt-1", "ci-001", "2026-08-15T10:00:00Z", "abc", 5);
        ReconciliationResult result = engine.reconcile(null, e);

        assertThat(result.getWinner().getEventId()).isEqualTo("evt-1");
        assertThat(result.getReason()).containsIgnoringCase("Initial");
    }

    // ── Test 2: CI beats IDE regardless of timestamp (Rule 1) ─────────────────

    @Test
    @DisplayName("Test 2/3 – CI source beats IDE source regardless of timestamp")
    void ciBeatsIdeRegardlessOfTimestamp() {
        // IDE arrives first with a later timestamp
        MetricEvent ide = event("evt-ide", "ide-001", "2026-08-15T10:05:00Z", "abc", 8);
        // CI arrives later but should win due to higher priority
        MetricEvent ci  = event("evt-ci",  "ci-001",  "2026-08-15T10:00:00Z", "abc", 5);

        ReconciliationResult r1 = engine.reconcile(null, ide);
        assertThat(r1.getWinner().getEventId()).isEqualTo("evt-ide");

        ReconciliationResult r2 = engine.reconcile(r1.getWinner(), ci);
        assertThat(r2.getWinner().getEventId()).isEqualTo("evt-ci");
        assertThat(r2.getReason()).containsIgnoringCase("priority");
    }

    // ── Test 4: Same source, later timestamp wins (Rule 2) ───────────────────

    @Test
    @DisplayName("Test 4 – Same source, later timestamp wins")
    void laterTimestampWins() {
        MetricEvent older = event("evt-a", "ide-001", "2026-08-15T10:00:00Z", "abc", 5);
        MetricEvent newer = event("evt-b", "ide-001", "2026-08-15T10:05:00Z", "abc", 8);

        ReconciliationResult r1 = engine.reconcile(null, older);
        ReconciliationResult r2 = engine.reconcile(r1.getWinner(), newer);

        assertThat(r2.getWinner().getEventId()).isEqualTo("evt-b");
        assertThat(r2.getReason()).containsIgnoringCase("timestamp");
    }

    // ── Test 5: Same source + same timestamp, higher revision wins (Rule 3) ───

    @Test
    @DisplayName("Test 5 – Same source and timestamp, lexicographically higher revision wins")
    void higherRevisionWins() {
        MetricEvent low  = event("evt-a", "ide-001", "2026-08-15T10:00:00Z", "abc123", 5);
        MetricEvent high = event("evt-b", "ide-001", "2026-08-15T10:00:00Z", "xyz999", 8);

        ReconciliationResult r1 = engine.reconcile(null, low);
        ReconciliationResult r2 = engine.reconcile(r1.getWinner(), high);

        assertThat(r2.getWinner().getEventId()).isEqualTo("evt-b");
        assertThat(r2.getReason()).containsIgnoringCase("revision");
    }

    // ── Test 6: Out-of-order arrival produces same winner (Rule 1) ────────────

    @Test
    @DisplayName("Test 6 – Out-of-order arrival still yields deterministic winner")
    void outOfOrderProducesSameWinner() {
        MetricEvent a = event("evt-a", "ci-001",  "2026-08-15T10:05:00Z", "rev2", 8);
        MetricEvent b = event("evt-b", "ide-001", "2026-08-15T10:00:00Z", "rev1", 5);

        // Order 1: A then B
        ReconciliationResult r1 = engine.reconcile(null, a);
        ReconciliationResult r2 = engine.reconcile(r1.getWinner(), b);
        String winnerOrder1 = r2.getWinner().getEventId();

        // Order 2: B then A
        ReconciliationResult r3 = engine.reconcile(null, b);
        ReconciliationResult r4 = engine.reconcile(r3.getWinner(), a);
        String winnerOrder2 = r4.getWinner().getEventId();

        assertThat(winnerOrder1).isEqualTo(winnerOrder2);
        assertThat(winnerOrder1).isEqualTo("evt-a"); // CI always wins
    }

    // ── Test 8: Late (older) event must not beat the current winner ───────────

    @Test
    @DisplayName("Test 8 – Late older event does not replace the current winner")
    void lateOlderEventLoses() {
        MetricEvent current = event("evt-new", "ide-001", "2026-08-15T10:10:00Z", "rev9", 8);
        MetricEvent late    = event("evt-old", "ide-001", "2026-08-15T09:00:00Z", "rev1", 3);

        ReconciliationResult r1 = engine.reconcile(null, current);
        ReconciliationResult r2 = engine.reconcile(r1.getWinner(), late);

        assertThat(r2.getWinner().getEventId()).isEqualTo("evt-new");
    }

    // ── Test 10: Idempotency - same winner returned twice should still win ─────

    @Test
    @DisplayName("Test 11 – Same event set in different orders yields identical final state")
    void determinismAcrossOrders() {
        MetricEvent e1 = event("evt-1", "local-001", "2026-08-15T09:00:00Z", "a", 3);
        MetricEvent e2 = event("evt-2", "ide-001",   "2026-08-15T09:00:00Z", "a", 5);
        MetricEvent e3 = event("evt-3", "ci-001",    "2026-08-15T08:00:00Z", "a", 7);

        // Order: e1 → e2 → e3
        ReconciliationResult r = engine.reconcile(null, e1);
        r = engine.reconcile(r.getWinner(), e2);
        r = engine.reconcile(r.getWinner(), e3);
        String winner1 = r.getWinner().getEventId();

        // Order: e3 → e1 → e2
        r = engine.reconcile(null, e3);
        r = engine.reconcile(r.getWinner(), e1);
        r = engine.reconcile(r.getWinner(), e2);
        String winner2 = r.getWinner().getEventId();

        assertThat(winner1).isEqualTo(winner2).isEqualTo("evt-3"); // CI always wins
    }
}
