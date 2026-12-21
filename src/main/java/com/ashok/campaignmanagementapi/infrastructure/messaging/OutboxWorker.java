package com.ashok.campaignmanagementapi.infrastructure.messaging;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.ashok.campaignmanagementapi.application.port.OutboxEvent;
import com.ashok.campaignmanagementapi.application.port.OutboxPort;
import com.ashok.campaignmanagementapi.application.service.DeliveryProcessor;
import com.ashok.campaignmanagementapi.infrastructure.observability.CorrelationContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * Sends claimed deliveries. Each event gets its own virtual thread, so one slow provider cannot use
 * up the lease of the other events in the batch.
 */
public class OutboxWorker {

    private static final Logger LOG = LoggerFactory.getLogger(OutboxWorker.class);

    private final OutboxPort outbox;
    private final DeliveryProcessor processor;
    private final WorkerSettings settings;

    public OutboxWorker(OutboxPort outbox, DeliveryProcessor processor, WorkerSettings settings) {
        this.outbox = outbox;
        this.processor = processor;
        this.settings = settings;
    }

    @Scheduled(fixedDelayString = "${campaign.outbox.poll-interval}")
    public void deliverDueEvents() {
        List<OutboxEvent> events = outbox.claim(settings.batchSize(), settings.lease());
        if (events.isEmpty()) {
            return;
        }
        // Closing the executor waits for all deliveries, also during a graceful shutdown.
        try (ExecutorService threads = Executors.newVirtualThreadPerTaskExecutor()) {
            events.forEach(event -> threads.execute(() -> deliver(event)));
        }
    }

    private void deliver(OutboxEvent event) {
        CorrelationContext.run(event.correlationId(), () -> {
            try {
                processor.process(event);
            } catch (RuntimeException unexpected) {
                // The event stays pending and becomes due again when its lease ends.
                LOG.error("Could not process outbox event {}", event.id(), unexpected);
            }
        });
    }
}
