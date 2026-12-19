package com.ashok.campaignmanagementapi.domain.campaign.exception;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;

/** Another change was saved first. */
public class ConcurrentCampaignUpdateException extends DomainException {

    private static final long serialVersionUID = 1L;

    public ConcurrentCampaignUpdateException(CampaignId id) {
        super(Category.CONFLICT, "CAMPAIGN_CHANGED",
                "Campaign " + id.value() + " was changed by someone else. Read it again and retry.");
    }
}
