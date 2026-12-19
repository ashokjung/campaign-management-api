package com.ashok.campaignmanagementapi.domain.campaign.valueobjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Identity of a campaign.
 *
 * @param value underlying identifier
 */
public record CampaignId(UUID value) {

    public CampaignId {
        Objects.requireNonNull(value, "value");
    }

    public static CampaignId newId() {
        return new CampaignId(UUID.randomUUID());
    }
}
