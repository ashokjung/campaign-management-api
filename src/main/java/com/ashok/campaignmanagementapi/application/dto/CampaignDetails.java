package com.ashok.campaignmanagementapi.application.dto;

import com.ashok.campaignmanagementapi.domain.campaign.events.CampaignEventType;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignStatus;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.DeliveryStatus;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Everything a client may read about one campaign.
 *
 * @param id identity
 * @param businessUnit owner
 * @param name name
 * @param description description, or null
 * @param status lifecycle status
 * @param startAt start of the period
 * @param endAt end of the period
 * @param channels channels with their delivery progress
 * @param audiences audiences
 * @param schedule publication plan, or null
 * @param recentHistory latest changes, newest first
 * @param createdAt creation time
 * @param createdBy creator
 * @param updatedAt time of the last change
 * @param updatedBy author of the last change
 * @param version version to send back when updating
 */
public record CampaignDetails(
        UUID id,
        String businessUnit,
        String name,
        String description,
        CampaignStatus status,
        Instant startAt,
        Instant endAt,
        List<Channel> channels,
        List<Audience> audiences,
        ScheduleSelection schedule,
        List<HistoryEntry> recentHistory,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy,
        long version) {

    public CampaignDetails {
        channels = List.copyOf(channels);
        audiences = List.copyOf(audiences);
        recentHistory = List.copyOf(recentHistory);
    }

    public Set<CampaignAction> allowedActions() {
        return CampaignAction.allowedIn(status);
    }

    /**
     * A channel and its progress.
     *
     * @param type channel
     * @param templateId template in use
     * @param templateName name of the template
     * @param deliveryStatus delivery progress
     * @param deliveredAt when the provider accepted it, or null
     */
    public record Channel(
            ChannelType type,
            UUID templateId,
            String templateName,
            DeliveryStatus deliveryStatus,
            Instant deliveredAt) {
    }

    /**
     * An audience of the campaign.
     *
     * @param id identity
     * @param name name
     * @param estimatedSize approximate number of recipients
     */
    public record Audience(UUID id, String name, int estimatedSize) {
    }

    /**
     * One change in the campaign history.
     *
     * @param event kind of change
     * @param fromStatus status before, or null
     * @param toStatus status after
     * @param actor who made the change
     * @param occurredAt when it happened
     * @param detail extra context, or null
     */
    public record HistoryEntry(
            CampaignEventType event,
            CampaignStatus fromStatus,
            CampaignStatus toStatus,
            String actor,
            Instant occurredAt,
            String detail) {
    }
}
