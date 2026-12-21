package com.ashok.campaignmanagementapi.application.dto;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Request to create a campaign.
 *
 * @param businessUnit owner
 * @param name name
 * @param description description, or null
 * @param startAt start of the period
 * @param endAt end of the period
 * @param channels chosen channels
 * @param audienceIds chosen audiences
 * @param schedule publication plan, or null
 */
public record CreateCampaignCommand(
        String businessUnit,
        String name,
        String description,
        Instant startAt,
        Instant endAt,
        List<ChannelSelection> channels,
        Set<UUID> audienceIds,
        ScheduleSelection schedule) {

    public CreateCampaignCommand {
        channels = List.copyOf(channels);
        audienceIds = Set.copyOf(audienceIds);
    }
}
