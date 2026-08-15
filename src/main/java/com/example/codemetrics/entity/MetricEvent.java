package com.example.codemetrics.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "metric_events", indexes = {
        @Index(name = "idx_event_id", columnList = "eventId", unique = true),
        @Index(name = "idx_file_path", columnList = "filePath")
})
public class MetricEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String eventId;

    @Column(nullable = false)
    private String sourceId;

    @Column(nullable = false)
    private String filePath;

    @Column(nullable = false)
    private Integer methodCount;

    @Column(nullable = false)
    private Double commentDensity;

    @Column(nullable = false)
    private Integer complexity;

    @Column(nullable = false)
    private Instant eventTimestamp;

    private String revision;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = Instant.now();
    }

    public MetricEvent() {}

    // Getters
    public Long getId() { return id; }
    public String getEventId() { return eventId; }
    public String getSourceId() { return sourceId; }
    public String getFilePath() { return filePath; }
    public Integer getMethodCount() { return methodCount; }
    public Double getCommentDensity() { return commentDensity; }
    public Integer getComplexity() { return complexity; }
    public Instant getEventTimestamp() { return eventTimestamp; }
    public String getRevision() { return revision; }
    public EventStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public void setSourceId(String sourceId) { this.sourceId = sourceId; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public void setMethodCount(Integer methodCount) { this.methodCount = methodCount; }
    public void setCommentDensity(Double commentDensity) { this.commentDensity = commentDensity; }
    public void setComplexity(Integer complexity) { this.complexity = complexity; }
    public void setEventTimestamp(Instant eventTimestamp) { this.eventTimestamp = eventTimestamp; }
    public void setRevision(String revision) { this.revision = revision; }
    public void setStatus(EventStatus status) { this.status = status; }

    // Builder
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final MetricEvent obj = new MetricEvent();
        public Builder eventId(String v)          { obj.eventId = v; return this; }
        public Builder sourceId(String v)         { obj.sourceId = v; return this; }
        public Builder filePath(String v)         { obj.filePath = v; return this; }
        public Builder methodCount(Integer v)     { obj.methodCount = v; return this; }
        public Builder commentDensity(Double v)   { obj.commentDensity = v; return this; }
        public Builder complexity(Integer v)      { obj.complexity = v; return this; }
        public Builder eventTimestamp(Instant v)  { obj.eventTimestamp = v; return this; }
        public Builder revision(String v)         { obj.revision = v; return this; }
        public Builder status(EventStatus v)      { obj.status = v; return this; }
        public MetricEvent build()                { return obj; }
    }
}
