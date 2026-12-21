package com.ashok.campaignmanagementapi.application.usecase;

import java.time.Clock;

import com.ashok.campaignmanagementapi.application.service.CampaignUnitOfWork;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.Campaign;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Activates a campaign. */
@Service
public class ActivateCampaignUseCase {

    private final CampaignUnitOfWork unitOfWork;
    private final Clock clock;

    public ActivateCampaignUseCase(CampaignUnitOfWork unitOfWork, Clock clock) {
        this.unitOfWork = unitOfWork;
        this.clock = clock;
    }

    @Transactional
    public void execute(CampaignId id, String actor) {
        Campaign campaign = unitOfWork.load(id);
        campaign.activate(actor, clock.instant());
        unitOfWork.save(campaign);
    }
}
