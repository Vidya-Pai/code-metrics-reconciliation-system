package com.example.codemetrics.controller;

import com.example.codemetrics.dto.MetricEventRequest;
import com.example.codemetrics.dto.MetricResponse;
import com.example.codemetrics.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    /**
     * POST /api/events
     *
     * Accepts a metric event, validates it, persists it, and triggers reconciliation.
     * Returns 202 Accepted with the current reconciled state.
     * Returns 409 Conflict if the event is a duplicate (idempotency).
     */
    @PostMapping
    public ResponseEntity<MetricResponse> ingestEvent(@Valid @RequestBody MetricEventRequest request) {
        MetricResponse response = eventService.ingestEvent(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }
}
