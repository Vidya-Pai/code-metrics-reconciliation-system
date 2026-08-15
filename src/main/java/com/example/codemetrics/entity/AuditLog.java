package com.example.codemetrics.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_logs", indexes = {
        @Index(name = "idx_audit_file_path", columnList = "filePath")
})
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String eventId;

    @Column(nullable = false)
    private String filePath;

    @Column(nullable = false)
    private String sourceId;

    private String previousEventId;

    @Column(nullable = false, length = 1000)
    private String resolutionReason;

    @Column(length = 2000)
    private String reconciledMetrics;

    @Column(nullable = false, updatable = false)
    private Instant reconciledAt;

    @PrePersist
    public void prePersist() {
        this.reconciledAt = Instant.now();
    }

    public AuditLog() {}

    // Getters
    public Long getId() { return id; }
    public String getEventId() { return eventId; }
    public String getFilePath() { return filePath; }
    public String getSourceId() { return sourceId; }
    public String getPreviousEventId() { return previousEventId; }
    public String getResolutionReason() { return resolutionReason; }
    public String getReconciledMetrics() { return reconciledMetrics; }
    public Instant getReconciledAt() { return reconciledAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public void setSourceId(String sourceId) { this.sourceId = sourceId; }
    public void setPreviousEventId(String previousEventId) { this.previousEventId = previousEventId; }
    public void setResolutionReason(String resolutionReason) { this.resolutionReason = resolutionReason; }
    public void setReconciledMetrics(String reconciledMetrics) { this.reconciledMetrics = reconciledMetrics; }
    public void setReconciledAt(Instant reconciledAt) { this.reconciledAt = reconciledAt; }

    // Builder
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final AuditLog obj = new AuditLog();
        public Builder eventId(String v)             { obj.eventId = v; return this; }
        public Builder filePath(String v)            { obj.filePath = v; return this; }
        public Builder sourceId(String v)            { obj.sourceId = v; return this; }
        public Builder previousEventId(String v)     { obj.previousEventId = v; return this; }
        public Builder resolutionReason(String v)    { obj.resolutionReason = v; return this; }
        public Builder reconciledMetrics(String v)   { obj.reconciledMetrics = v; return this; }
        public AuditLog build()                      { return obj; }
    }
}
