package com.example.codemetrics.controller;

import com.example.codemetrics.dto.MetricResponse;
import com.example.codemetrics.service.MetricsQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/metrics")
public class MetricsController {

    private final MetricsQueryService metricsQueryService;

    public MetricsController(MetricsQueryService metricsQueryService) {
        this.metricsQueryService = metricsQueryService;
    }

    /**
     * GET /api/metrics/{filePath}
     *
     * Handles URL-encoded file paths such as:
     *   GET /api/metrics/src/main/java/com/example/Service.java
     *
     * Spring's /** mapping captures everything after /api/metrics/ as the raw path.
     * We then decode it and prepend "/" to reconstruct the original file path.
     */
    @GetMapping("/**")
    public ResponseEntity<MetricResponse> getCurrentMetrics(
            jakarta.servlet.http.HttpServletRequest request) {

        String filePath = extractFilePath(request.getRequestURI(), "/api/metrics");
        MetricResponse response = metricsQueryService.getCurrentMetrics(filePath);
        return ResponseEntity.ok(response);
    }

    static String extractFilePath(String requestUri, String prefix) {
        int idx = requestUri.indexOf(prefix);
        String encoded = requestUri.substring(idx + prefix.length());
        // e.g. encoded = "/src/main/java/..."  or "src/main/java/..."
        String decoded = URLDecoder.decode(encoded, StandardCharsets.UTF_8);
        // Ensure it always starts with "/"
        return decoded.startsWith("/") ? decoded : "/" + decoded;
    }
}
