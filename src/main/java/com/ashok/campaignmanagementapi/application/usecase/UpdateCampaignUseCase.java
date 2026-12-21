package com.ashok.campaignmanagementapi.application.usecase;

import java.time.Clock;

import com.ashok.campaignmanagementapi.application.dto.ResolvedConfiguration;
import com.ashok.campaignmanagementapi.application.dto.UpdateCampaignCommand;
import com.ashok.campaignmanagementapi.application.mapper.CampaignCommandMapper;
import com.ashok.campaignmanagementapi.application.service.CampaignUnitOfWork;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.Campaign;
import com.ashok.campaignmanagementapi.domain.campaign.exception.ConcurrentCampaignUpdateException;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Replaces the content of a campaign, unless someone changed it first. */
@Service
public class UpdateCampaignUseCase {

    private final CampaignUnitOfWork unitOfWork;
    private final Clock clock;

    public UpdateCampaignUseCase(CampaignUnitOfWork unitOfWork, Clock clock) {
        this.unitOfWork = unitOfWork;
        this.clock = clock;
    }

    @Transactional
    public void execute(UpdateCampaignCommand command, ResolvedConfiguration configuration, String actor) {
        Campaign campaign = unitOfWork.load(new CampaignId(command.campaignId()));
        if (campaign.version() != command.version()) {
            throw new ConcurrentCampaignUpdateException(campaign.id());
        }
        campaign.update(CampaignCommandMapper.toContent(command, configuration), actor, clock.instant());
        unitOfWork.requireFreeName(campaign);
        unitOfWork.save(campaign);
    }
}
