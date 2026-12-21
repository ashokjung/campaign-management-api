package com.ashok.campaignmanagementapi.application.usecase;

import java.time.Clock;

import com.ashok.campaignmanagementapi.application.dto.CreateCampaignCommand;
import com.ashok.campaignmanagementapi.application.dto.ResolvedConfiguration;
import com.ashok.campaignmanagementapi.application.mapper.CampaignCommandMapper;
import com.ashok.campaignmanagementapi.application.service.CampaignUnitOfWork;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.Campaign;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Creates a campaign, and schedules it when the command has a plan. */
@Service
public class CreateCampaignUseCase {

    private final CampaignUnitOfWork unitOfWork;
    private final Clock clock;

    public CreateCampaignUseCase(CampaignUnitOfWork unitOfWork, Clock clock) {
        this.unitOfWork = unitOfWork;
        this.clock = clock;
    }

    @Transactional
    public CampaignId execute(CreateCampaignCommand command, ResolvedConfiguration configuration, String actor) {
        Campaign campaign = CampaignCommandMapper.toBuilder(command, configuration).build(actor, clock.instant());
        unitOfWork.requireFreeName(campaign);
        unitOfWork.save(campaign);
        return campaign.id();
    }
}
