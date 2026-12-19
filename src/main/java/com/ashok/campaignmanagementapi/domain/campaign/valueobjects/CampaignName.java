package com.ashok.campaignmanagementapi.domain.campaign.valueobjects;

import com.ashok.campaignmanagementapi.domain.campaign.exception.DomainRuleViolationException;

/**
 * Campaign name, trimmed and never blank.
 *
 * @param value text of the name
 */
public record CampaignName(String value) {

    public static final int MAX_LENGTH = 150;

    public CampaignName {
        value = value == null ? "" : value.strip();
        if (value.isEmpty() || value.length() > MAX_LENGTH) {
            throw new DomainRuleViolationException("INVALID_NAME",
                    "A campaign name must have between 1 and " + MAX_LENGTH + " characters.");
        }
    }
}