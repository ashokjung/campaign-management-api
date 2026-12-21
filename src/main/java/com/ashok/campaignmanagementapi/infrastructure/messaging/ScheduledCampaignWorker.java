package com.ashok.campaignmanagementapi.infrastructure.messaging;

import com.ashok.campaignmanagementapi.application.usecase.PublishDueCampaignsUseCase;
import com.ashok.campaignmanagementapi.infrastructure.observability.CorrelationContext;
import org.springframework.scheduling.annotation.Scheduled;

/** Publishes campaigns when their scheduled time comes. */
public class ScheduledCampaignWorker {

    private final PublishDueCampaignsUseCase publishDue;
    private final WorkerSettings settings;

    public ScheduledCampaignWorker(PublishDueCampaignsUseCase publishDue, WorkerSettings settings) {
        this.publishDue = publishDue;
        this.settings = settings;
    }

    @Scheduled(fixedDelayString = "${campaign.outbox.poll-interval}")
    public void publishDueCampaigns() {
        CorrelationContext.run(null, () -> {
            int handled = 0;
            while (handled < settings.batchSize() && publishDue.publishNext()) {
                handled++;
            }
        });
    }
}
