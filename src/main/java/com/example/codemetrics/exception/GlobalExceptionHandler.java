package com.example.codemetrics.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Centralised exception handler. All controllers delegate error formatting here,
 * keeping controller code clean and returning consistent JSON error bodies.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ── Bean-Validation failures from @Valid on request bodies ──────────────
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest req) {

        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining("; "));

        return errorBody(HttpStatus.BAD_REQUEST, "Validation Error", message, req.getRequestURI());
    }

    // ── Bean-Validation failures on path/query params ────────────────────────
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraint(
            ConstraintViolationException ex, HttpServletRequest req) {
        return errorBody(HttpStatus.BAD_REQUEST, "Validation Error", ex.getMessage(), req.getRequestURI());
    }

    // ── Duplicate event submitted ─────────────────────────────────────────────
    @ExceptionHandler(DuplicateEventException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicate(
            DuplicateEventException ex, HttpServletRequest req) {
        return errorBody(HttpStatus.CONFLICT, "Duplicate Event", ex.getMessage(), req.getRequestURI());
    }

    // ── Metric state / event not found ───────────────────────────────────────
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            ResourceNotFoundException ex, HttpServletRequest req) {
        return errorBody(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), req.getRequestURI());
    }

    // ── Fallback for anything unexpected ─────────────────────────────────────
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(
            Exception ex, HttpServletRequest req) {
        return errorBody(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", ex.getMessage(), req.getRequestURI());
    }

    // ── Shared builder ────────────────────────────────────────────────────────
    private ResponseEntity<Map<String, Object>> errorBody(
            HttpStatus status, String error, String message, String path) {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);
        body.put("path", path);
        return ResponseEntity.status(status).body(body);
    }
}
