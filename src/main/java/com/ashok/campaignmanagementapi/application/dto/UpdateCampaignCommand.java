package com.ashok.campaignmanagementapi.application.dto;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Request to replace the content of a campaign.
 *
 * @param campaignId campaign to change
 * @param version version the caller last read
 * @param name new name
 * @param description new description, or null
 * @param startAt new start of the period
 * @param endAt new end of the period
 * @param channels new channels
 * @param audienceIds new audiences
 */
public record UpdateCampaignCommand(
        UUID campaignId,
        long version,
        String name,
        String description,
        Instant startAt,
        Instant endAt,
        List<ChannelSelection> channels,
        Set<UUID> audienceIds) {

    public UpdateCampaignCommand {
        channels = List.copyOf(channels);
        audienceIds = Set.copyOf(audienceIds);
    }
}
