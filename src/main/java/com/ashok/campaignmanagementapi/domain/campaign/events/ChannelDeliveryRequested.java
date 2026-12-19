package com.ashok.campaignmanagementapi.domain.campaign.events;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;

/**
 * One channel of a campaign is ready to be sent.
 *
 * @param campaignId campaign to send
 * @param channelType channel to send it on
 */
public record ChannelDeliveryRequested(CampaignId campaignId, ChannelType channelType) implements CampaignEvent {
}
