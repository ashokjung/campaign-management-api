package com.ashok.campaignmanagementapi.domain.campaign.exception;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignStatus;

/** The requested status may not follow the current one. */
public class InvalidStatusTransitionException extends DomainException {

    private static final long serialVersionUID = 1L;

    public InvalidStatusTransitionException(CampaignStatus from, CampaignStatus to) {
        super(Category.CONFLICT, "INVALID_TRANSITION", "A campaign in status " + from + " cannot move to " + to + ".");
    }
}
