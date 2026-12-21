package com.ashok.campaignmanagementapi.application.usecase;

import java.time.Clock;

import com.ashok.campaignmanagementapi.application.service.CampaignUnitOfWork;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.Campaign;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Soft-deletes a campaign. Its history stays. */
@Service
public class DeleteCampaignUseCase {

    private final CampaignUnitOfWork unitOfWork;
    private final Clock clock;

    public DeleteCampaignUseCase(CampaignUnitOfWork unitOfWork, Clock clock) {
        this.unitOfWork = unitOfWork;
        this.clock = clock;
    }

    @Transactional
    public void execute(CampaignId id, String actor) {
        Campaign campaign = unitOfWork.load(id);
        campaign.delete(actor, clock.instant());
        unitOfWork.save(campaign);
    }
}
