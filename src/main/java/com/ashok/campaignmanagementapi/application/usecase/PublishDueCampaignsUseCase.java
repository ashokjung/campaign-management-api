package com.ashok.campaignmanagementapi.application.usecase;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

import com.ashok.campaignmanagementapi.application.service.CampaignUnitOfWork;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.Campaign;
import com.ashok.campaignmanagementapi.domain.campaign.exception.DomainException;
import com.ashok.campaignmanagementapi.domain.campaign.repository.CampaignRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Publishes scheduled campaigns whose time has come. */
@Service
public class PublishDueCampaignsUseCase {

    static final String ACTOR = "system:scheduler";

    private final CampaignRepository campaigns;
    private final CampaignUnitOfWork unitOfWork;
    private final Clock clock;

    public PublishDueCampaignsUseCase(CampaignRepository campaigns, CampaignUnitOfWork unitOfWork, Clock clock) {
        this.campaigns = campaigns;
        this.unitOfWork = unitOfWork;
        this.clock = clock;
    }

    /**
     * Handles one due campaign in its own transaction. A campaign that can no longer be published
     * becomes inactive, so that it does not block the others.
     *
     * @return true when a campaign was handled, false when none was due
     */
    @Transactional
    public boolean publishNext() {
        Instant now = clock.instant();
        Optional<Campaign> due = campaigns.lockNextDue(now);
        due.ifPresent(campaign -> {
            try {
                campaign.publish(ACTOR, now);
            } catch (DomainException problem) {
                campaign.missSchedule(problem.getMessage(), ACTOR, now);
            }
            unitOfWork.save(campaign);
        });
        return due.isPresent();
    }
}
