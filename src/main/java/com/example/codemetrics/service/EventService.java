package com.example.codemetrics.service;

import com.example.codemetrics.dto.MetricEventRequest;
import com.example.codemetrics.dto.MetricResponse;
import com.example.codemetrics.entity.AuditLog;
import com.example.codemetrics.entity.EventStatus;
import com.example.codemetrics.entity.MetricEvent;
import com.example.codemetrics.entity.ReconciledMetric;
import com.example.codemetrics.exception.DuplicateEventException;
import com.example.codemetrics.reconciliation.ReconciliationEngine;
import com.example.codemetrics.reconciliation.ReconciliationResult;
import com.example.codemetrics.repository.AuditLogRepository;
import com.example.codemetrics.repository.MetricEventRepository;
import com.example.codemetrics.repository.ReconciledMetricRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Core orchestration service for event ingestion.
 *
 * Responsibilities:
 *  1. Idempotency check — reject duplicate eventIds.
 *  2. Persist the raw event (immutable).
 *  3. Delegate comparison to ReconciliationEngine.
 *  4. Update the reconciled_metrics table when a new winner is found.
 *  5. Write an immutable audit record for every decision.
 */
@Service
public class EventService {

    private final MetricEventRepository       metricEventRepository;
    private final ReconciledMetricRepository  reconciledMetricRepository;
    private final AuditLogRepository          auditLogRepository;
    private final ReconciliationEngine        reconciliationEngine;

    public EventService(MetricEventRepository metricEventRepository,
                        ReconciledMetricRepository reconciledMetricRepository,
                        AuditLogRepository auditLogRepository,
                        ReconciliationEngine reconciliationEngine) {
        this.metricEventRepository = metricEventRepository;
        this.reconciledMetricRepository = reconciledMetricRepository;
        this.auditLogRepository = auditLogRepository;
        this.reconciliationEngine = reconciliationEngine;
    }

    /**
     * Main entry point called by EventController.
     *
     * @param request  Validated DTO from the HTTP request body.
     * @return         The current reconciled metric state for the file.
     */
    @Transactional
    public MetricResponse ingestEvent(MetricEventRequest request) {

        // ── 1. IDEMPOTENCY CHECK ──────────────────────────────────────────────
        // If this exact eventId was already processed, return 409 immediately.
        if (metricEventRepository.existsByEventId(request.getEventId())) {
            throw new DuplicateEventException(request.getEventId());
        }

        // ── 2. PERSIST THE INCOMING EVENT ────────────────────────────────────
        // We always record every unique incoming event; this forms the audit trail.
        MetricEvent newEvent = metricEventRepository.save(toEntity(request));

        // ── 3. LOAD CURRENT WINNER FOR THIS FILE ─────────────────────────────
        ReconciledMetric currentState = reconciledMetricRepository
                .findByFilePath(request.getFilePath())
                .orElse(null);

        // Fetch the winning event entity (needed by the engine to compare fields)
        MetricEvent currentWinner = null;
        if (currentState != null) {
            currentWinner = metricEventRepository
                    .findByEventId(currentState.getWinningEventId())
                    .orElse(null);
        }

        // ── 4. RECONCILE ─────────────────────────────────────────────────────
        ReconciliationResult result = reconciliationEngine.reconcile(currentWinner, newEvent);

        // ── 5. UPDATE RECONCILED STATE (only if the new event wins) ──────────
        String previousEventId = currentState != null ? currentState.getWinningEventId() : null;
        MetricEvent winner = result.getWinner();

        if (currentState == null) {
            // First event for this file
            reconciledMetricRepository.save(buildReconciledMetric(winner));
        } else if (winner.getEventId().equals(newEvent.getEventId())) {
            // New event beats the old winner
            updateReconciledMetric(currentState, winner);
            reconciledMetricRepository.save(currentState);
        }
        // else: current winner stays, nothing to update.

        // Update the status on the stored new event
        newEvent.setStatus(
                winner.getEventId().equals(newEvent.getEventId())
                        ? EventStatus.RECONCILED
                        : EventStatus.IGNORED);
        metricEventRepository.save(newEvent);

        // ── 6. PERSIST AUDIT LOG ─────────────────────────────────────────────
        auditLogRepository.save(buildAuditLog(newEvent, winner, previousEventId, result.getReason()));

        // ── 7. RETURN CURRENT STATE ───────────────────────────────────────────
        ReconciledMetric finalState = reconciledMetricRepository
                .findByFilePath(request.getFilePath())
                .orElseThrow();

        return toMetricResponse(finalState);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private MetricEvent toEntity(MetricEventRequest req) {
        return MetricEvent.builder()
                .eventId(req.getEventId())
                .sourceId(req.getSourceId())
                .filePath(req.getFilePath())
                .methodCount(req.getMetrics().getMethodCount())
                .commentDensity(req.getMetrics().getCommentDensity())
                .complexity(req.getMetrics().getComplexity())
                .eventTimestamp(req.getTimestamp())
                .revision(req.getRevision())
                .status(EventStatus.RECEIVED)
                .build();
    }

    private ReconciledMetric buildReconciledMetric(MetricEvent winner) {
        return ReconciledMetric.builder()
                .filePath(winner.getFilePath())
                .methodCount(winner.getMethodCount())
                .commentDensity(winner.getCommentDensity())
                .complexity(winner.getComplexity())
                .winningEventId(winner.getEventId())
                .sourceId(winner.getSourceId())
                .eventTimestamp(winner.getEventTimestamp())
                .revision(winner.getRevision())
                .reconciledAt(Instant.now())
                .build();
    }

    private void updateReconciledMetric(ReconciledMetric state, MetricEvent winner) {
        state.setMethodCount(winner.getMethodCount());
        state.setCommentDensity(winner.getCommentDensity());
        state.setComplexity(winner.getComplexity());
        state.setWinningEventId(winner.getEventId());
        state.setSourceId(winner.getSourceId());
        state.setEventTimestamp(winner.getEventTimestamp());
        state.setRevision(winner.getRevision());
        state.setReconciledAt(Instant.now());
    }

    private AuditLog buildAuditLog(MetricEvent incoming, MetricEvent winner,
                                   String previousEventId, String reason) {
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
                .previousEventId(previousEventId)
                .resolutionReason(reason)
                .reconciledMetrics(metricsSnapshot)
                .build();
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
