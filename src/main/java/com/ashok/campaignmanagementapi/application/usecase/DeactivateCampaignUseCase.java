package com.ashok.campaignmanagementapi.application.usecase;

import java.time.Clock;

import com.ashok.campaignmanagementapi.application.service.CampaignUnitOfWork;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.Campaign;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Deactivates a campaign and drops its schedule. */
@Service
public class DeactivateCampaignUseCase {

    private final CampaignUnitOfWork unitOfWork;
    private final Clock clock;

    public DeactivateCampaignUseCase(CampaignUnitOfWork unitOfWork, Clock clock) {
        this.unitOfWork = unitOfWork;
        this.clock = clock;
    }

    @Transactional
    public void execute(CampaignId id, String actor) {
        Campaign campaign = unitOfWork.load(id);
        campaign.deactivate(actor, clock.instant());
        unitOfWork.save(campaign);
    }
}
