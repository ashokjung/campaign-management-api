package com.ashok.campaignmanagementapi.domain.campaign.valueobjects;

import com.ashok.campaignmanagementapi.domain.campaign.exception.DomainRuleViolationException;

import java.time.Instant;
import java.time.ZoneId;

/**
 * Planned publication of a campaign.
 *
 * @param publishAt moment to publish
 * @param timeZone zone the planner works in, kept for display
 */
public record CampaignSchedule(Instant publishAt, ZoneId timeZone) {

    public CampaignSchedule {
        if (publishAt == null || timeZone == null) {
            throw new DomainRuleViolationException("INVALID_SCHEDULE",
                    "A schedule needs a publish time and a time zone.");
        }
    }
}
