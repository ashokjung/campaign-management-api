package com.ashok.campaignmanagementapi.application.usecase;

import java.time.Clock;
import java.time.Duration;

import com.ashok.campaignmanagementapi.application.port.DeliveryReceipt;
import com.ashok.campaignmanagementapi.application.port.OutboxEvent;
import com.ashok.campaignmanagementapi.application.port.OutboxPort;
import com.ashok.campaignmanagementapi.application.service.CampaignUnitOfWork;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.Campaign;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Stores the result of a delivery attempt and closes its outbox event in the same transaction. */
@Service
public class RecordDeliveryResultUseCase {

    static final String ACTOR = "system:delivery";

    private final CampaignUnitOfWork unitOfWork;
    private final OutboxPort outbox;
    private final Clock clock;

    public RecordDeliveryResultUseCase(CampaignUnitOfWork unitOfWork, OutboxPort outbox, Clock clock) {
        this.unitOfWork = unitOfWork;
        this.outbox = outbox;
        this.clock = clock;
    }

    @Transactional
    public void accepted(OutboxEvent event, DeliveryReceipt receipt) {
        Campaign campaign = unitOfWork.load(event.campaignId());
        campaign.recordAccepted(event.channelType(), receipt.reference(), ACTOR, clock.instant());
        unitOfWork.save(campaign);
        outbox.markDone(event.id());
    }

    @Transactional
    public void failed(OutboxEvent event) {
        Campaign campaign = unitOfWork.load(event.campaignId());
        campaign.recordFailed(event.channelType(), ACTOR, clock.instant());
        unitOfWork.save(campaign);
        outbox.markFailed(event.id());
    }

    @Transactional
    public void retryLater(OutboxEvent event, Duration delay) {
        outbox.retryAt(event.id(), clock.instant().plus(delay));
    }

    @Transactional
    public void discard(OutboxEvent event) {
        outbox.markDone(event.id());
    }
}
