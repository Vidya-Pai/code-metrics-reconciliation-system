package com.example.codemetrics.service;

import com.example.codemetrics.dto.AuditResponse;
import com.example.codemetrics.entity.AuditLog;
import com.example.codemetrics.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Returns all audit decisions for a given file, most-recent first.
     */
    public List<AuditResponse> getAuditHistory(String filePath) {
        List<AuditLog> logs = auditLogRepository.findByFilePathOrderByReconciledAtDesc(filePath);
        return logs.stream().map(this::toResponse).collect(Collectors.toList());
    }

    private AuditResponse toResponse(AuditLog log) {
        return AuditResponse.builder()
                .eventId(log.getEventId())
                .filePath(log.getFilePath())
                .sourceId(log.getSourceId())
                .previousEventId(log.getPreviousEventId())
                .resolutionReason(log.getResolutionReason())
                .reconciledMetrics(log.getReconciledMetrics())
                .reconciledAt(log.getReconciledAt())
                .build();
    }
}
