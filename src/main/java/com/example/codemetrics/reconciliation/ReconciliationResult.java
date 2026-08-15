package com.example.codemetrics.reconciliation;

import com.example.codemetrics.entity.MetricEvent;

public class ReconciliationResult {
    private MetricEvent winner;
    private String reason;

    public ReconciliationResult() {}

    public ReconciliationResult(MetricEvent winner, String reason) {
        this.winner = winner;
        this.reason = reason;
    }

    public MetricEvent getWinner() { return winner; }
    public void setWinner(MetricEvent winner) { this.winner = winner; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private MetricEvent winner;
        private String reason;

        public Builder winner(MetricEvent winner) { this.winner = winner; return this; }
        public Builder reason(String reason) { this.reason = reason; return this; }
        public ReconciliationResult build() { return new ReconciliationResult(winner, reason); }
    }
}
