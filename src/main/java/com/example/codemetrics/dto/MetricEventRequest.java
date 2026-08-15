package com.example.codemetrics.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public class MetricEventRequest {

    @NotBlank(message = "eventId must not be blank")
    private String eventId;

    @NotBlank(message = "sourceId must not be blank")
    private String sourceId;

    @NotBlank(message = "filePath must not be blank")
    private String filePath;

    @Valid
    @NotNull(message = "metrics object is required")
    private MetricData metrics;

    @NotNull(message = "timestamp is required")
    private Instant timestamp;

    private String revision;

    public MetricEventRequest() {}

    public String getEventId() { return eventId; }
    public String getSourceId() { return sourceId; }
    public String getFilePath() { return filePath; }
    public MetricData getMetrics() { return metrics; }
    public Instant getTimestamp() { return timestamp; }
    public String getRevision() { return revision; }

    public void setEventId(String eventId) { this.eventId = eventId; }
    public void setSourceId(String sourceId) { this.sourceId = sourceId; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public void setMetrics(MetricData metrics) { this.metrics = metrics; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    public void setRevision(String revision) { this.revision = revision; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final MetricEventRequest obj = new MetricEventRequest();
        public Builder eventId(String v)      { obj.eventId = v; return this; }
        public Builder sourceId(String v)     { obj.sourceId = v; return this; }
        public Builder filePath(String v)     { obj.filePath = v; return this; }
        public Builder metrics(MetricData v)  { obj.metrics = v; return this; }
        public Builder timestamp(java.time.Instant v) { obj.timestamp = v; return this; }
        public Builder revision(String v)     { obj.revision = v; return this; }
        public MetricEventRequest build()     { return obj; }
    }
}
