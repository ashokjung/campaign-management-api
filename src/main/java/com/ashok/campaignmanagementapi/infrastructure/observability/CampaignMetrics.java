package com.ashok.campaignmanagementapi.infrastructure.observability;

import com.ashok.campaignmanagementapi.domain.campaign.events.CampaignChanged;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.Locale;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Counts campaign changes. It waits for the commit, so a rolled-back change is not counted. */
@Component
public class CampaignMetrics {

    private final MeterRegistry registry;

    public CampaignMetrics(MeterRegistry registry) {
        this.registry = registry;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onChange(CampaignChanged change) {
        registry.counter("campaign.changes", "event", change.type().name().toLowerCase(Locale.ROOT)).increment();
    }
}
