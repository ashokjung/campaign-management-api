package com.ashok.campaignmanagementapi.domain.campaign.exception;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignStatus;

/** The current status forbids the operation. */
public class CampaignNotEditableException extends DomainException {

    private static final long serialVersionUID = 1L;

    public CampaignNotEditableException(CampaignStatus status, String operation) {
        super(Category.CONFLICT, "CAMPAIGN_NOT_EDITABLE",
                "A campaign in status " + status + " cannot be " + operation + ".");
    }
}
