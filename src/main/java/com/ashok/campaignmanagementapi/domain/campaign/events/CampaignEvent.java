package com.ashok.campaignmanagementapi.domain.campaign.events;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;

/** A fact about a campaign. The aggregate records it and the application layer handles it. */
public sealed interface CampaignEvent permits CampaignChanged, ChannelDeliveryRequested {

    CampaignId campaignId();
}
