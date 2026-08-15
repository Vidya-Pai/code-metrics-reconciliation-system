package com.example.codemetrics.reconciliation;

import com.example.codemetrics.entity.MetricEvent;
import org.springframework.stereotype.Component;

import java.util.Comparator;

@Component
public class EventComparator implements Comparator<MetricEvent> {

    private final SourcePriorityResolver priorityResolver;

    public EventComparator(SourcePriorityResolver priorityResolver) {
        this.priorityResolver = priorityResolver;
    }

    @Override
    public int compare(MetricEvent e1, MetricEvent e2) {
        int p1 = priorityResolver.getPriority(e1.getSourceId());
        int p2 = priorityResolver.getPriority(e2.getSourceId());
        if (p1 != p2) {
            return Integer.compare(p1, p2);
        }

        int timeComp = e1.getEventTimestamp().compareTo(e2.getEventTimestamp());
        if (timeComp != 0) {
            return timeComp;
        }

        String rev1 = e1.getRevision() == null ? "" : e1.getRevision();
        String rev2 = e2.getRevision() == null ? "" : e2.getRevision();
        int revComp = rev1.compareTo(rev2);
        if (revComp != 0) {
            return revComp;
        }

        return e1.getEventId().compareTo(e2.getEventId());
    }
}
