package com.ashok.campaignmanagementapi.application.port;

import com.ashok.campaignmanagementapi.application.dto.*;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;

import java.util.Optional;

/** Reads campaigns for display, without loading aggregates. */
public interface CampaignQueryPort {

    PageResult<CampaignSummary> search(CampaignSearchCriteria criteria, PageQuery page);

    /**
     * Reads one campaign.
     *
     * @param id campaign
     * @param historySize most history entries to return
     * @return the campaign, or empty when it does not exist or was deleted
     */
    Optional<CampaignDetails> findDetails(CampaignId id, int historySize);
}
