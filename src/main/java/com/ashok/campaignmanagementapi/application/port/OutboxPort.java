package com.ashok.campaignmanagementapi.application.port;

import com.ashok.campaignmanagementapi.domain.campaign.events.ChannelDeliveryRequested;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Durable queue of delivery work, stored with the business data. It is also the place to connect
 * RabbitMQ or Kafka if a broker is ever needed.
 */
public interface OutboxPort {

    /**
     * Adds work in the caller's transaction, so the work exists only if the change was saved.
     *
     * @param request work to add
     */
    void enqueue(ChannelDeliveryRequested request);

    /**
     * Claims due events for a limited time. An event becomes due again when the lease ends.
     *
     * @param limit most events to claim
     * @param lease how long the caller owns them
     * @return claimed events
     */
    List<OutboxEvent> claim(int limit, Duration lease);

    void markDone(UUID eventId);

    void markFailed(UUID eventId);

    void retryAt(UUID eventId, Instant nextAttempt);

    /**
     * Deletes events that were finished before the given time.
     *
     * @param cutoff finish time
     * @return number of deleted events
     */
    int deleteFinishedBefore(Instant cutoff);
}
