package com.ashok.campaignmanagementapi.domain.campaign.repository;

import com.ashok.campaignmanagementapi.domain.campaign.aggregate.Campaign;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.BusinessUnit;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignName;

import java.time.Instant;
import java.util.Optional;

/** Loads and stores whole campaigns. Deleted campaigns are never returned. */
public interface CampaignRepository {

    Optional<Campaign> findById(CampaignId id);

    /**
     * Saves a campaign at once, so that constraint and version conflicts surface here.
     *
     * @param campaign campaign to save
     */
    void save(Campaign campaign);

    /**
     * Tells whether another campaign in the business unit uses the name, ignoring case.
     *
     * @param unit business unit
     * @param name name to look for
     * @param self campaign to leave out
     * @return true when the name is taken
     */
    boolean isNameTaken(BusinessUnit unit, CampaignName name, CampaignId self);

    /**
     * Locks one scheduled campaign that is due. Campaigns locked by another replica are skipped.
     * The lock lasts until the current transaction ends.
     *
     * @param now current time
     * @return a due campaign, or empty when none is free
     */
    Optional<Campaign> lockNextDue(Instant now);
}
