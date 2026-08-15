package com.example.codemetrics.controller;

import com.example.codemetrics.dto.ReplayRequest;
import com.example.codemetrics.dto.MetricResponse;
import com.example.codemetrics.service.ReplayService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/replay")
public class ReplayController {

    private final ReplayService replayService;

    public ReplayController(ReplayService replayService) {
        this.replayService = replayService;
    }

    /**
     * POST /api/replay
     *
     * Replays all historical events for the given file in canonical order
     * and returns the deterministically reconciled state.
     */
    @PostMapping
    public ResponseEntity<MetricResponse> replay(@Valid @RequestBody ReplayRequest request) {
        MetricResponse response = replayService.replay(request.getFilePath());
        return ResponseEntity.ok(response);
    }
}
