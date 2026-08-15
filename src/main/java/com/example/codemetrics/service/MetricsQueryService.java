package com.example.codemetrics.service;

import com.example.codemetrics.dto.MetricResponse;
import com.example.codemetrics.entity.ReconciledMetric;
import com.example.codemetrics.exception.ResourceNotFoundException;
import com.example.codemetrics.repository.ReconciledMetricRepository;
import org.springframework.stereotype.Service;

@Service
public class MetricsQueryService {

    private final ReconciledMetricRepository reconciledMetricRepository;

    public MetricsQueryService(ReconciledMetricRepository reconciledMetricRepository) {
        this.reconciledMetricRepository = reconciledMetricRepository;
    }

    /**
     * Returns the current reconciled (winning) metric state for a file.
     */
    public MetricResponse getCurrentMetrics(String filePath) {
        ReconciledMetric metric = reconciledMetricRepository.findByFilePath(filePath)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No reconciled metrics found for filePath: " + filePath));
        return toResponse(metric);
    }

    private MetricResponse toResponse(ReconciledMetric metric) {
        return MetricResponse.builder()
                .filePath(metric.getFilePath())
                .methodCount(metric.getMethodCount())
                .commentDensity(metric.getCommentDensity())
                .complexity(metric.getComplexity())
                .sourceId(metric.getSourceId())
                .winningEventId(metric.getWinningEventId())
                .eventTimestamp(metric.getEventTimestamp())
                .revision(metric.getRevision())
                .reconciledAt(metric.getReconciledAt())
                .build();
    }
}
