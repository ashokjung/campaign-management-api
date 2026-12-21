package com.ashok.campaignmanagementapi.infrastructure.observability;

import java.util.UUID;
import org.slf4j.MDC;

/** Correlation ID of the current thread. It is kept in the MDC, so every log line carries it. */
public final class CorrelationContext {

    public static final String MDC_KEY = "correlationId";

    private CorrelationContext() {
    }

    public static String currentId() {
        return MDC.get(MDC_KEY);
    }

    /**
     * Runs work under a correlation ID and restores the previous one afterwards.
     *
     * @param correlationId ID to use, or null to create one
     * @param work work to run
     */
    public static void run(String correlationId, Runnable work) {
        String previous = MDC.get(MDC_KEY);
        MDC.put(MDC_KEY, correlationId == null ? UUID.randomUUID().toString() : correlationId);
        try {
            work.run();
        } finally {
            if (previous == null) {
                MDC.remove(MDC_KEY);
            } else {
                MDC.put(MDC_KEY, previous);
            }
        }
    }
}
