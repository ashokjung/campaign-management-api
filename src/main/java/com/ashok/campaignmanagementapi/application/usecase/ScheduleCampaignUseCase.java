package com.ashok.campaignmanagementapi.application.usecase;

import java.time.Clock;

import com.ashok.campaignmanagementapi.application.dto.ScheduleSelection;
import com.ashok.campaignmanagementapi.application.mapper.CampaignCommandMapper;
import com.ashok.campaignmanagementapi.application.service.CampaignUnitOfWork;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.Campaign;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Plans the publication of a campaign. */
@Service
public class ScheduleCampaignUseCase {

    private final CampaignUnitOfWork unitOfWork;
    private final Clock clock;

    public ScheduleCampaignUseCase(CampaignUnitOfWork unitOfWork, Clock clock) {
        this.unitOfWork = unitOfWork;
        this.clock = clock;
    }

    @Transactional
    public void execute(CampaignId id, ScheduleSelection selection, String actor) {
        Campaign campaign = unitOfWork.load(id);
        campaign.schedule(CampaignCommandMapper.toSchedule(selection), actor, clock.instant());
        unitOfWork.save(campaign);
    }
}