package com.ashok.campaignmanagementapi.domain.campaign.aggregate;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignName;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignPeriod;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.TemplateId;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.AudienceId;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * The part of a campaign that users may edit.
 *
 * @param name name
 * @param description description, or null
 * @param period running period
 * @param channels template for each channel
 * @param audienceIds audiences
 */
public record CampaignContent(
        CampaignName name,
        String description,
        CampaignPeriod period,
        Map<ChannelType, TemplateId> channels,
        Set<AudienceId> audienceIds) {

    public CampaignContent {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(period, "period");
        channels = Map.copyOf(channels);
        audienceIds = Set.copyOf(audienceIds);
    }
}
