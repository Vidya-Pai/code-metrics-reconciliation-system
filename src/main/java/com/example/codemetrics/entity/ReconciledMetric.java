package com.example.codemetrics.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "reconciled_metrics", indexes = {
        @Index(name = "idx_rm_file_path", columnList = "filePath", unique = true)
})
public class ReconciledMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String filePath;

    @Column(nullable = false)
    private Integer methodCount;

    @Column(nullable = false)
    private Double commentDensity;

    @Column(nullable = false)
    private Integer complexity;

    @Column(nullable = false)
    private String winningEventId;

    @Column(nullable = false)
    private String sourceId;

    @Column(nullable = false)
    private Instant eventTimestamp;

    private String revision;

    @Column(nullable = false)
    private Instant reconciledAt;

    public ReconciledMetric() {}

    // Getters
    public Long getId() { return id; }
    public String getFilePath() { return filePath; }
    public Integer getMethodCount() { return methodCount; }
    public Double getCommentDensity() { return commentDensity; }
    public Integer getComplexity() { return complexity; }
    public String getWinningEventId() { return winningEventId; }
    public String getSourceId() { return sourceId; }
    public Instant getEventTimestamp() { return eventTimestamp; }
    public String getRevision() { return revision; }
    public Instant getReconciledAt() { return reconciledAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public void setMethodCount(Integer methodCount) { this.methodCount = methodCount; }
    public void setCommentDensity(Double commentDensity) { this.commentDensity = commentDensity; }
    public void setComplexity(Integer complexity) { this.complexity = complexity; }
    public void setWinningEventId(String winningEventId) { this.winningEventId = winningEventId; }
    public void setSourceId(String sourceId) { this.sourceId = sourceId; }
    public void setEventTimestamp(Instant eventTimestamp) { this.eventTimestamp = eventTimestamp; }
    public void setRevision(String revision) { this.revision = revision; }
    public void setReconciledAt(Instant reconciledAt) { this.reconciledAt = reconciledAt; }

    // Builder
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final ReconciledMetric obj = new ReconciledMetric();
        public Builder filePath(String v)         { obj.filePath = v; return this; }
        public Builder methodCount(Integer v)     { obj.methodCount = v; return this; }
        public Builder commentDensity(Double v)   { obj.commentDensity = v; return this; }
        public Builder complexity(Integer v)      { obj.complexity = v; return this; }
        public Builder winningEventId(String v)   { obj.winningEventId = v; return this; }
        public Builder sourceId(String v)         { obj.sourceId = v; return this; }
        public Builder eventTimestamp(Instant v)  { obj.eventTimestamp = v; return this; }
        public Builder revision(String v)         { obj.revision = v; return this; }
        public Builder reconciledAt(Instant v)    { obj.reconciledAt = v; return this; }
        public ReconciledMetric build()           { return obj; }
    }
}
