package com.ashok.campaignmanagementapi.infrastructure.messaging;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import com.ashok.campaignmanagementapi.application.port.IdempotencyStore;
import com.ashok.campaignmanagementapi.application.port.OutboxPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

/** Removes technical rows that are no longer needed. Campaign history is never removed. */
public class CleanupWorker {

    private static final Logger LOG = LoggerFactory.getLogger(CleanupWorker.class);
    private static final Duration OUTBOX_RETENTION = Duration.ofDays(7);

    private final OutboxPort outbox;
    private final IdempotencyStore idempotencyKeys;
    private final Clock clock;

    public CleanupWorker(OutboxPort outbox, IdempotencyStore idempotencyKeys, Clock clock) {
        this.outbox = outbox;
        this.idempotencyKeys = idempotencyKeys;
        this.clock = clock;
    }

    @Scheduled(cron = "0 15 * * * *")
    public void cleanUp() {
        Instant now = clock.instant();
        int events = outbox.deleteFinishedBefore(now.minus(OUTBOX_RETENTION));
        int keys = idempotencyKeys.deleteExpired(now);
        LOG.info("Removed {} finished outbox events and {} expired idempotency keys", events, keys);
    }
}
