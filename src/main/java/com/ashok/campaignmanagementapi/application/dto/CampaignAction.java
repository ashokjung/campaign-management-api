package com.ashok.campaignmanagementapi.application.dto;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignStatus;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** Actions a client can offer for a campaign. */
public enum CampaignAction {
    UPDATE,
    DELETE,
    ACTIVATE,
    DEACTIVATE,
    SCHEDULE,
    PUBLISH,
    CANCEL;

    /**
     * Lists what the lifecycle allows next. Content rules can still reject an action.
     *
     * @param status current status
     * @return allowed actions
     */
    public static Set<CampaignAction> allowedIn(CampaignStatus status) {
        Set<CampaignAction> actions = EnumSet.noneOf(CampaignAction.class);
        if (status.isEditable()) {
            actions.add(UPDATE);
        }
        if (status.isDeletable()) {
            actions.add(DELETE);
        }
        Map.of(CampaignStatus.ACTIVE, ACTIVATE,
                        CampaignStatus.INACTIVE, DEACTIVATE,
                        CampaignStatus.SCHEDULED, SCHEDULE,
                        CampaignStatus.PUBLISHING, PUBLISH,
                        CampaignStatus.CANCELLED, CANCEL)
                .forEach((target, action) -> {
                    if (status.canTransitionTo(target)) {
                        actions.add(action);
                    }
                });
        return actions;
    }
}
