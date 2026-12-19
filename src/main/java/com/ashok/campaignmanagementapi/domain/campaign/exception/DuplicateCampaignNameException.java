package com.ashok.campaignmanagementapi.domain.campaign.exception;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.BusinessUnit;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignName;

/** The name is already used in the business unit. */
public class DuplicateCampaignNameException extends DomainException {

    private static final long serialVersionUID = 1L;

    public DuplicateCampaignNameException(BusinessUnit unit, CampaignName name) {
        super(Category.CONFLICT, "DUPLICATE_CAMPAIGN_NAME",
                "The business unit " + unit.value() + " already has a campaign named " + name.value() + ".");
    }
}
