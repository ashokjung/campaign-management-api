package com.ashok.campaignmanagementapi.domain.campaign.exception;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;

/** The campaign does not exist or was deleted. */
public class CampaignNotFoundException extends DomainException {

    private static final long serialVersionUID = 1L;

    public CampaignNotFoundException(CampaignId id) {
        super(Category.NOT_FOUND, "CAMPAIGN_NOT_FOUND", "No campaign has the ID " + id.value() + ".");
    }
}
