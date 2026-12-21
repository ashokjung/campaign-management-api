package com.ashok.campaignmanagementapi.application.delivery;

import com.ashok.campaignmanagementapi.domain.campaign.aggregate.CampaignTemplate;

import java.util.List;
import java.util.UUID;

/**
 * Everything needed to send one channel of a campaign.
 *
 * @param eventId outbox event that asked for it
 * @param campaignName name of the campaign
 * @param segmentKeys recipient segments
 * @param template content to send
 */
public record DeliveryRequest(UUID eventId, String campaignName, List<String> segmentKeys, CampaignTemplate template) {

    public DeliveryRequest {
        segmentKeys = List.copyOf(segmentKeys);
    }

    String idempotencyKey() {
        return eventId.toString();
    }
}
