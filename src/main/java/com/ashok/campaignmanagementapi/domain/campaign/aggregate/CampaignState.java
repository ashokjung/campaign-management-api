package com.ashok.campaignmanagementapi.domain.campaign.aggregate;

import com.ashok.campaignmanagementapi.domain.campaign.entity.CampaignChannel;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.BusinessUnit;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignName;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignPeriod;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignStatus;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.AudienceId;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignSchedule;
import java.util.List;
import java.util.Set;

/**
 * Stored state from which a repository rebuilds a campaign.
 *
 * @param id identity
 * @param businessUnit owner
 * @param name name
 * @param description description, or null
 * @param period running period
 * @param status lifecycle status
 * @param channels delivery channels
 * @param audienceIds audiences
 * @param schedule planned publication, or null
 * @param deleted whether the campaign is soft-deleted
 * @param audit audit data
 * @param version optimistic lock version
 */
public record CampaignState(
        CampaignId id,
        BusinessUnit businessUnit,
        CampaignName name,
        String description,
        CampaignPeriod period,
        CampaignStatus status,
        List<CampaignChannel> channels,
        Set<AudienceId> audienceIds,
        CampaignSchedule schedule,
        boolean deleted,
        AuditInfo audit,
        Long version) {

    public CampaignState {
        channels = List.copyOf(channels);
        audienceIds = Set.copyOf(audienceIds);
    }
}
