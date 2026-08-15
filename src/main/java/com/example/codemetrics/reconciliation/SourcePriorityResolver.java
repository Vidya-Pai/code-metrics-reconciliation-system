package com.example.codemetrics.reconciliation;

import org.springframework.stereotype.Component;
import java.util.Locale;

@Component
public class SourcePriorityResolver {
    
    public int getPriority(String sourceId) {
        if (sourceId == null) return 0;
        String lowerSource = sourceId.toLowerCase(Locale.ROOT);
        if (lowerSource.startsWith("ci")) {
            return 3;
        } else if (lowerSource.startsWith("ide")) {
            return 2;
        } else if (lowerSource.startsWith("local")) {
            return 1;
        }
        return 0;
    }
}
