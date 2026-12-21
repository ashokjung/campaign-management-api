package com.ashok.campaignmanagementapi.config;

import java.time.Clock;

import com.ashok.campaignmanagementapi.application.port.IdempotencyStore;
import com.ashok.campaignmanagementapi.application.port.OutboxPort;
import com.ashok.campaignmanagementapi.application.service.DeliveryProcessor;
import com.ashok.campaignmanagementapi.application.usecase.PublishDueCampaignsUseCase;
import com.ashok.campaignmanagementapi.infrastructure.messaging.CleanupWorker;
import com.ashok.campaignmanagementapi.infrastructure.messaging.OutboxWorker;
import com.ashok.campaignmanagementapi.infrastructure.messaging.ScheduledCampaignWorker;
import com.ashok.campaignmanagementapi.infrastructure.messaging.WorkerSettings;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Background workers. Set campaign.workers.enabled to false for a replica that only serves requests. */
@Configuration(proxyBeanMethods = false)
@EnableScheduling
@ConditionalOnProperty(name = "campaign.workers.enabled", matchIfMissing = true)
public class WorkerConfig {

    @Bean
    WorkerSettings workerSettings(CampaignProperties properties) {
        return new WorkerSettings(properties.outbox().batchSize(), properties.outbox().lease());
    }

    @Bean
    OutboxWorker outboxWorker(OutboxPort outbox, DeliveryProcessor processor, WorkerSettings settings) {
        return new OutboxWorker(outbox, processor, settings);
    }

    @Bean
    ScheduledCampaignWorker scheduledCampaignWorker(PublishDueCampaignsUseCase publishDue, WorkerSettings settings) {
        return new ScheduledCampaignWorker(publishDue, settings);
    }

    @Bean
    CleanupWorker cleanupWorker(OutboxPort outbox, IdempotencyStore idempotencyKeys, Clock clock) {
        return new CleanupWorker(outbox, idempotencyKeys, clock);
    }
}
