package com.example.codemetrics.controller;

import com.example.codemetrics.dto.AuditResponse;
import com.example.codemetrics.service.AuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    /**
     * GET /api/audit/{filePath}
     *
     * Returns the full reconciliation history for a file, most-recent first.
     * Uses the same path extraction utility as MetricsController.
     */
    @GetMapping("/**")
    public ResponseEntity<List<AuditResponse>> getAuditHistory(
            jakarta.servlet.http.HttpServletRequest request) {

        String filePath = MetricsController.extractFilePath(request.getRequestURI(), "/api/audit");
        List<AuditResponse> history = auditService.getAuditHistory(filePath);
        return ResponseEntity.ok(history);
    }
}
