package com.example.codemetrics.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public class MetricData {

    @NotNull(message = "methodCount is required")
    @PositiveOrZero(message = "methodCount must be >= 0")
    private Integer methodCount;

    @NotNull(message = "commentDensity is required")
    @PositiveOrZero(message = "commentDensity must be >= 0")
    @Max(value = 100, message = "commentDensity must not exceed 100")
    private Double commentDensity;

    @NotNull(message = "complexity is required")
    @PositiveOrZero(message = "complexity must be >= 0")
    private Integer complexity;

    public MetricData() {}

    public MetricData(Integer methodCount, Double commentDensity, Integer complexity) {
        this.methodCount = methodCount;
        this.commentDensity = commentDensity;
        this.complexity = complexity;
    }

    public Integer getMethodCount() { return methodCount; }
    public Double getCommentDensity() { return commentDensity; }
    public Integer getComplexity() { return complexity; }

    public void setMethodCount(Integer methodCount) { this.methodCount = methodCount; }
    public void setCommentDensity(Double commentDensity) { this.commentDensity = commentDensity; }
    public void setComplexity(Integer complexity) { this.complexity = complexity; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final MetricData obj = new MetricData();
        public Builder methodCount(Integer v)   { obj.methodCount = v; return this; }
        public Builder commentDensity(Double v) { obj.commentDensity = v; return this; }
        public Builder complexity(Integer v)    { obj.complexity = v; return this; }
        public MetricData build()               { return obj; }
    }
}
