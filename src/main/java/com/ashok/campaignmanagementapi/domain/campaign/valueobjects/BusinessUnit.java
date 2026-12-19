package com.ashok.campaignmanagementapi.domain.campaign.valueobjects;

import com.ashok.campaignmanagementapi.domain.campaign.exception.DomainRuleViolationException;

/**
 * Business unit that owns a campaign. Campaign names are unique within it.
 *
 * @param value name of the unit
 */
public record BusinessUnit(String value) {

    public static final int MAX_LENGTH = 80;

    public BusinessUnit {
        value = value == null ? "" : value.strip();
        if (value.isEmpty() || value.length() > MAX_LENGTH) {
            throw new DomainRuleViolationException("INVALID_BUSINESS_UNIT",
                    "A business unit must have between 1 and " + MAX_LENGTH + " characters.");
        }
    }
}