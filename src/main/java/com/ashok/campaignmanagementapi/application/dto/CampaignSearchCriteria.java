package com.ashok.campaignmanagementapi.application.dto;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignStatus;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Filters of a campaign search. Null or empty filters are ignored, and the rest must all match.
 *
 * @param text part of the name, ignoring case
 * @param statuses accepted statuses
 * @param businessUnit owner
 * @param channel channel the campaign must use
 * @param audienceId audience the campaign must target
 * @param startFrom earliest start, inclusive
 * @param startTo latest start, exclusive
 */
public record CampaignSearchCriteria(
        String text,
        Set<CampaignStatus> statuses,
        String businessUnit,
        ChannelType channel,
        UUID audienceId,
        Instant startFrom,
        Instant startTo) {

    public CampaignSearchCriteria {
        statuses = statuses == null ? Set.of() : Set.copyOf(statuses);
    }
}