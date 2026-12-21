package com.ashok.campaignmanagementapi.application.dto;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignStatus;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * One row of a campaign list.
 *
 * @param id identity
 * @param businessUnit owner
 * @param name name
 * @param status lifecycle status
 * @param startAt start of the period
 * @param endAt end of the period
 * @param channels channel types
 * @param updatedAt time of the last change
 * @param version current version
 */
public record CampaignSummary(
        UUID id,
        String businessUnit,
        String name,
        CampaignStatus status,
        Instant startAt,
        Instant endAt,
        List<ChannelType> channels,
        Instant updatedAt,
        long version) {

    public CampaignSummary {
        channels = List.copyOf(channels);
    }
}
