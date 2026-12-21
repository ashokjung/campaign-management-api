package com.ashok.campaignmanagementapi.application.dto;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.AudienceId;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.TemplateId;

import java.util.Map;
import java.util.Set;

/**
 * Channels and audiences that were checked and are safe to use.
 *
 * @param templates template of each channel
 * @param audienceIds audiences
 */
public record ResolvedConfiguration(Map<ChannelType, TemplateId> templates, Set<AudienceId> audienceIds) {

    public ResolvedConfiguration {
        templates = Map.copyOf(templates);
        audienceIds = Set.copyOf(audienceIds);
    }
}
