package com.ashok.campaignmanagementapi.domain.campaign.events;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignStatus;

import java.time.Instant;

/**
 * A change that belongs in the campaign history.
 *
 * @param campaignId changed campaign
 * @param type kind of change
 * @param fromStatus status before, or null for a new campaign
 * @param toStatus status after
 * @param actor who made the change
 * @param occurredAt when it happened
 * @param detail extra context, or null
 */
public record CampaignChanged(
        CampaignId campaignId,
        CampaignEventType type,
        CampaignStatus fromStatus,
        CampaignStatus toStatus,
        String actor,
        Instant occurredAt,
        String detail) implements CampaignEvent {
}
