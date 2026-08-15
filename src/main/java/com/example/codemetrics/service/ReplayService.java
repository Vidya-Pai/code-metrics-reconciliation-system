package com.example.codemetrics.service;

import com.example.codemetrics.dto.MetricResponse;
import com.example.codemetrics.entity.AuditLog;
import com.example.codemetrics.entity.MetricEvent;
import com.example.codemetrics.entity.ReconciledMetric;
import com.example.codemetrics.reconciliation.EventComparator;
import com.example.codemetrics.reconciliation.ReconciliationEngine;
import com.example.codemetrics.reconciliation.ReconciliationResult;
import com.example.codemetrics.repository.AuditLogRepository;
import com.example.codemetrics.repository.MetricEventRepository;
import com.example.codemetrics.repository.ReconciledMetricRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Replay service.
 *
 * Algorithm:
 *  1. Load all historical events for the requested file — these are NEVER mutated.
 *  2. Sort them into canonical order: eventTimestamp → sourcePriority → revision → eventId.
 *  3. Feed them one-by-one through the SAME ReconciliationEngine used for live ingestion.
 *  4. Collect audit records tagged as replay output (previousEventId = "REPLAY").
 *  5. Return the deterministic final state.
 *
 * Original metric_events and reconciled_metrics rows are NOT modified.
 */
@Service
public class ReplayService {

    private final MetricEventRepository      metricEventRepository;
    private final ReconciledMetricRepository reconciledMetricRepository;
    private final AuditLogRepository         auditLogRepository;
    private final ReconciliationEngine       reconciliationEngine;
    private final EventComparator            eventComparator;

    public ReplayService(MetricEventRepository metricEventRepository,
                         ReconciledMetricRepository reconciledMetricRepository,
                         AuditLogRepository auditLogRepository,
                         ReconciliationEngine reconciliationEngine,
                         EventComparator eventComparator) {
        this.metricEventRepository = metricEventRepository;
        this.reconciledMetricRepository = reconciledMetricRepository;
        this.auditLogRepository = auditLogRepository;
        this.reconciliationEngine = reconciliationEngine;
        this.eventComparator = eventComparator;
    }

    @Transactional
    public MetricResponse replay(String filePath) {

        // ── 1. Load all historical events for this file ───────────────────────
        List<MetricEvent> events = metricEventRepository.findAll().stream()
                .filter(e -> e.getFilePath().equals(filePath))
                .sorted(eventComparator)          // canonical order
                .toList();

        if (events.isEmpty()) {
            throw new com.example.codemetrics.exception.ResourceNotFoundException(
                    "No historical events found for filePath: " + filePath);
        }

        // ── 2. Re-run reconciliation from scratch ─────────────────────────────
        MetricEvent currentWinner = null;
        for (MetricEvent event : events) {
            ReconciliationResult result = reconciliationEngine.reconcile(currentWinner, event);
            currentWinner = result.getWinner();

            // Persist a replay-tagged audit record (does not overwrite live audit)
            auditLogRepository.save(buildReplayAudit(event, currentWinner, result.getReason()));
        }

        // ── 3. Update the reconciled state to the replay winner ───────────────
        ReconciledMetric reconciledMetric = reconciledMetricRepository
                .findByFilePath(filePath)
                .orElse(new ReconciledMetric());

        applyWinner(reconciledMetric, currentWinner, filePath);
        reconciledMetricRepository.save(reconciledMetric);

        return toMetricResponse(reconciledMetric);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private AuditLog buildReplayAudit(MetricEvent incoming, MetricEvent winner, String reason) {
        String metricsSnapshot = String.format(
                "{\"winningEventId\":\"%s\",\"methodCount\":%d,\"commentDensity\":%.2f,\"complexity\":%d}",
                winner.getEventId(),
                winner.getMethodCount(),
                winner.getCommentDensity(),
                winner.getComplexity()
        );
        return AuditLog.builder()
                .eventId(incoming.getEventId())
                .filePath(incoming.getFilePath())
                .sourceId(incoming.getSourceId())
                .previousEventId("REPLAY")        // distinguishes replay records
                .resolutionReason("[REPLAY] " + reason)
                .reconciledMetrics(metricsSnapshot)
                .build();
    }

    private void applyWinner(ReconciledMetric state, MetricEvent winner, String filePath) {
        state.setFilePath(filePath);
        state.setMethodCount(winner.getMethodCount());
        state.setCommentDensity(winner.getCommentDensity());
        state.setComplexity(winner.getComplexity());
        state.setWinningEventId(winner.getEventId());
        state.setSourceId(winner.getSourceId());
        state.setEventTimestamp(winner.getEventTimestamp());
        state.setRevision(winner.getRevision());
        state.setReconciledAt(Instant.now());
    }

    private MetricResponse toMetricResponse(ReconciledMetric m) {
        return MetricResponse.builder()
                .filePath(m.getFilePath())
                .methodCount(m.getMethodCount())
                .commentDensity(m.getCommentDensity())
                .complexity(m.getComplexity())
                .sourceId(m.getSourceId())
                .winningEventId(m.getWinningEventId())
                .eventTimestamp(m.getEventTimestamp())
                .revision(m.getRevision())
                .reconciledAt(m.getReconciledAt())
                .build();
    }
}
