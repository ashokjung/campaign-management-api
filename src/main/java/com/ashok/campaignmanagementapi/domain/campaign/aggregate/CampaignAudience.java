package com.ashok.campaignmanagementapi.domain.campaign.aggregate;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.AudienceId;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.BusinessUnit;

/**
 * A reusable group of recipients. The people themselves stay with the delivery provider, so this
 * service holds no contact data.
 *
 * @param id identity
 * @param businessUnit owner
 * @param name display name
 * @param segmentKey key of the segment at the provider
 * @param estimatedSize approximate number of recipients
 */
public record CampaignAudience(
        AudienceId id, BusinessUnit businessUnit, String name, String segmentKey, int estimatedSize) {

    public CampaignAudience {
        if (segmentKey == null || segmentKey.isBlank() || estimatedSize <= 0) {
            throw new IllegalArgumentException("An audience needs a segment key and a positive size");
        }
    }
}
