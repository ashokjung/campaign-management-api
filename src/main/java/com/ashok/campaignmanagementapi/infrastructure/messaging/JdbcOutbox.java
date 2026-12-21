package com.ashok.campaignmanagementapi.infrastructure.messaging;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import com.ashok.campaignmanagementapi.application.port.OutboxEvent;
import com.ashok.campaignmanagementapi.application.port.OutboxPort;
import com.ashok.campaignmanagementapi.domain.campaign.events.ChannelDeliveryRequested;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;
import com.ashok.campaignmanagementapi.infrastructure.observability.CorrelationContext;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Outbox table in PostgreSQL. It joins the caller's transaction when there is one. */
@Repository
@Transactional
public class JdbcOutbox implements OutboxPort {

    private static final String EVENT_TYPE = "CHANNEL_DELIVERY_REQUESTED";

    private final JdbcClient jdbc;

    public JdbcOutbox(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void enqueue(ChannelDeliveryRequested request) {
        jdbc.sql("""
                insert into campaign.outbox_events (id, aggregate_id, event_type, payload)
                values (:id, :campaignId, :type,
                        jsonb_build_object('channelType', cast(:channel as text),
                                           'correlationId', cast(:correlationId as text)))
                """)
                .param("id", UUID.randomUUID())
                .param("campaignId", request.campaignId().value())
                .param("type", EVENT_TYPE)
                .param("channel", request.channelType().name())
                .param("correlationId", CorrelationContext.currentId())
                .update();
    }

    @Override
    public List<OutboxEvent> claim(int limit, Duration lease) {
        // Moving next_attempt_at is the lease. SKIP LOCKED lets replicas claim different rows.
        return jdbc.sql("""
                update campaign.outbox_events
                   set attempts = attempts + 1,
                       next_attempt_at = now() + :leaseSeconds * interval '1 second'
                 where id in (select id
                                from campaign.outbox_events
                               where status = 'PENDING' and next_attempt_at <= now()
                               order by next_attempt_at
                               limit :limit
                                 for update skip locked)
                returning id, aggregate_id, attempts,
                          payload ->> 'channelType' as channel_type,
                          payload ->> 'correlationId' as correlation_id
                """)
                .param("leaseSeconds", lease.toSeconds())
                .param("limit", limit)
                .query((row, number) -> new OutboxEvent(
                        row.getObject("id", UUID.class),
                        new CampaignId(row.getObject("aggregate_id", UUID.class)),
                        ChannelType.valueOf(row.getString("channel_type")),
                        row.getInt("attempts"),
                        row.getString("correlation_id")))
                .list();
    }

    @Override
    public void markDone(UUID eventId) {
        finish(eventId, "DONE");
    }

    @Override
    public void markFailed(UUID eventId) {
        finish(eventId, "FAILED");
    }

    private void finish(UUID eventId, String status) {
        jdbc.sql("update campaign.outbox_events set status = :status, processed_at = now() where id = :id")
                .param("status", status)
                .param("id", eventId)
                .update();
    }

    @Override
    public void retryAt(UUID eventId, Instant nextAttempt) {
        jdbc.sql("update campaign.outbox_events set next_attempt_at = :next where id = :id and status = 'PENDING'")
                .param("next", nextAttempt.atOffset(ZoneOffset.UTC))
                .param("id", eventId)
                .update();
    }

    @Override
    public int deleteFinishedBefore(Instant cutoff) {
        return jdbc.sql("delete from campaign.outbox_events where status <> 'PENDING' and processed_at < :cutoff")
                .param("cutoff", cutoff.atOffset(ZoneOffset.UTC))
                .update();
    }
}
