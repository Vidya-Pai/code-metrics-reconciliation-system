package com.example.codemetrics.reconciliation;

import com.example.codemetrics.entity.MetricEvent;
import org.springframework.stereotype.Component;

@Component
public class ReconciliationEngine {

    private final EventComparator eventComparator;
    private final SourcePriorityResolver priorityResolver;

    public ReconciliationEngine(EventComparator eventComparator, SourcePriorityResolver priorityResolver) {
        this.eventComparator = eventComparator;
        this.priorityResolver = priorityResolver;
    }

    public ReconciliationResult reconcile(MetricEvent currentWinner, MetricEvent newEvent) {
        if (currentWinner == null) {
            return new ReconciliationResult(newEvent, "Initial event for file.");
        }

        int comparison = eventComparator.compare(newEvent, currentWinner);

        if (comparison > 0) {
            return new ReconciliationResult(newEvent, buildReason(newEvent, currentWinner));
        } else {
            return new ReconciliationResult(currentWinner, buildReason(currentWinner, newEvent));
        }
    }

    private String buildReason(MetricEvent winner, MetricEvent loser) {
        int pWinner = priorityResolver.getPriority(winner.getSourceId());
        int pLoser = priorityResolver.getPriority(loser.getSourceId());
        
        if (pWinner > pLoser) {
            return String.format("Source '%s' has higher priority than '%s'.", winner.getSourceId(), loser.getSourceId());
        }
        
        int timeComp = winner.getEventTimestamp().compareTo(loser.getEventTimestamp());
        if (timeComp > 0) {
            return "Later timestamp preferred over older event.";
        }
        
        String rev1 = winner.getRevision() == null ? "" : winner.getRevision();
        String rev2 = loser.getRevision() == null ? "" : loser.getRevision();
        int revComp = rev1.compareTo(rev2);
        if (revComp > 0) {
            return "Lexicographically higher revision preferred.";
        }
        
        return "Deterministic tie-breaker applied based on event ID.";
    }
}
