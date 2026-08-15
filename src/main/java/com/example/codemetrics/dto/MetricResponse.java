package com.example.codemetrics.dto;

import java.time.Instant;

public class MetricResponse {

    private String filePath;
    private Integer methodCount;
    private Double commentDensity;
    private Integer complexity;
    private String sourceId;
    private String winningEventId;
    private Instant eventTimestamp;
    private String revision;
    private Instant reconciledAt;

    public MetricResponse() {}

    public String getFilePath() { return filePath; }
    public Integer getMethodCount() { return methodCount; }
    public Double getCommentDensity() { return commentDensity; }
    public Integer getComplexity() { return complexity; }
    public String getSourceId() { return sourceId; }
    public String getWinningEventId() { return winningEventId; }
    public Instant getEventTimestamp() { return eventTimestamp; }
    public String getRevision() { return revision; }
    public Instant getReconciledAt() { return reconciledAt; }

    public void setFilePath(String v) { this.filePath = v; }
    public void setMethodCount(Integer v) { this.methodCount = v; }
    public void setCommentDensity(Double v) { this.commentDensity = v; }
    public void setComplexity(Integer v) { this.complexity = v; }
    public void setSourceId(String v) { this.sourceId = v; }
    public void setWinningEventId(String v) { this.winningEventId = v; }
    public void setEventTimestamp(Instant v) { this.eventTimestamp = v; }
    public void setRevision(String v) { this.revision = v; }
    public void setReconciledAt(Instant v) { this.reconciledAt = v; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final MetricResponse obj = new MetricResponse();
        public Builder filePath(String v)          { obj.filePath = v; return this; }
        public Builder methodCount(Integer v)      { obj.methodCount = v; return this; }
        public Builder commentDensity(Double v)    { obj.commentDensity = v; return this; }
        public Builder complexity(Integer v)       { obj.complexity = v; return this; }
        public Builder sourceId(String v)          { obj.sourceId = v; return this; }
        public Builder winningEventId(String v)    { obj.winningEventId = v; return this; }
        public Builder eventTimestamp(Instant v)   { obj.eventTimestamp = v; return this; }
        public Builder revision(String v)          { obj.revision = v; return this; }
        public Builder reconciledAt(Instant v)     { obj.reconciledAt = v; return this; }
        public MetricResponse build()              { return obj; }
    }
}
