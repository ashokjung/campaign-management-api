package com.ashok.campaignmanagementapi.domain.campaign.aggregate;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.TemplateId;

/**
 * Message content for one channel type.
 *
 * @param id identity
 * @param channelType channel the content is written for
 * @param name display name
 * @param subject subject line, required for email
 * @param body message text
 */
public record CampaignTemplate(TemplateId id, ChannelType channelType, String name, String subject, String body) {

    public CampaignTemplate {
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("A template needs a body");
        }
    }
}
