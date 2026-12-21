package com.ashok.campaignmanagementapi.application.usecase;

import java.time.Clock;

import com.ashok.campaignmanagementapi.application.service.CampaignUnitOfWork;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.Campaign;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cancels a campaign for good. */
@Service
public class CancelCampaignUseCase {

    private final CampaignUnitOfWork unitOfWork;
    private final Clock clock;

    public CancelCampaignUseCase(CampaignUnitOfWork unitOfWork, Clock clock) {
        this.unitOfWork = unitOfWork;
        this.clock = clock;
    }

    @Transactional
    public void execute(CampaignId id, String reason, String actor) {
        Campaign campaign = unitOfWork.load(id);
        campaign.cancel(reason, actor, clock.instant());
        unitOfWork.save(campaign);
    }
}
