package com.example.codemetrics.dto;

import java.time.Instant;

public class AuditResponse {

    private String eventId;
    private String filePath;
    private String sourceId;
    private String previousEventId;
    private String resolutionReason;
    private String reconciledMetrics;
    private Instant reconciledAt;

    public AuditResponse() {}

    public String getEventId() { return eventId; }
    public String getFilePath() { return filePath; }
    public String getSourceId() { return sourceId; }
    public String getPreviousEventId() { return previousEventId; }
    public String getResolutionReason() { return resolutionReason; }
    public String getReconciledMetrics() { return reconciledMetrics; }
    public Instant getReconciledAt() { return reconciledAt; }

    public void setEventId(String v) { this.eventId = v; }
    public void setFilePath(String v) { this.filePath = v; }
    public void setSourceId(String v) { this.sourceId = v; }
    public void setPreviousEventId(String v) { this.previousEventId = v; }
    public void setResolutionReason(String v) { this.resolutionReason = v; }
    public void setReconciledMetrics(String v) { this.reconciledMetrics = v; }
    public void setReconciledAt(Instant v) { this.reconciledAt = v; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final AuditResponse obj = new AuditResponse();
        public Builder eventId(String v)           { obj.eventId = v; return this; }
        public Builder filePath(String v)          { obj.filePath = v; return this; }
        public Builder sourceId(String v)          { obj.sourceId = v; return this; }
        public Builder previousEventId(String v)   { obj.previousEventId = v; return this; }
        public Builder resolutionReason(String v)  { obj.resolutionReason = v; return this; }
        public Builder reconciledMetrics(String v) { obj.reconciledMetrics = v; return this; }
        public Builder reconciledAt(Instant v)     { obj.reconciledAt = v; return this; }
        public AuditResponse build()               { return obj; }
    }
}
