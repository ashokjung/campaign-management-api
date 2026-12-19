package com.ashok.campaignmanagementapi.domain.campaign.repository;

import com.ashok.campaignmanagementapi.domain.campaign.aggregate.CampaignAudience;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.AudienceId;

import java.util.Collection;
import java.util.List;

/** Reads audiences. */
public interface CampaignAudienceRepository {

    List<CampaignAudience> findAllByIds(Collection<AudienceId> ids);
}
