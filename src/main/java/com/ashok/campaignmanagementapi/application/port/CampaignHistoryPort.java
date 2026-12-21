package com.ashok.campaignmanagementapi.application.port;

import com.ashok.campaignmanagementapi.domain.campaign.events.CampaignChanged;

/** Appends to the campaign history. Entries are never changed or removed. */
public interface CampaignHistoryPort {

    void append(CampaignChanged change);
}
