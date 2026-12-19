package com.ashok.campaignmanagementapi.domain.campaign.valueobjects;

import com.ashok.campaignmanagementapi.domain.campaign.exception.DomainRuleViolationException;

import java.time.Instant;

/**
 * Time in which a campaign may run.
 *
 * @param startAt first moment of the campaign
 * @param endAt moment the campaign ends, always later than {@code startAt}
 */
public record CampaignPeriod(Instant startAt, Instant endAt) {

    public CampaignPeriod {
        if (startAt == null || endAt == null) {
            throw new DomainRuleViolationException("INVALID_PERIOD", "A campaign needs a start and an end date.");
        }
        if (!endAt.isAfter(startAt)) {
            throw new DomainRuleViolationException("INVALID_PERIOD",
                    "The campaign end date must be later than its start date.");
        }
    }

    public boolean contains(Instant moment) {
        return !moment.isBefore(startAt) && moment.isBefore(endAt);
    }

    public boolean hasEndedBy(Instant moment) {
        return !moment.isBefore(endAt);
    }
}
