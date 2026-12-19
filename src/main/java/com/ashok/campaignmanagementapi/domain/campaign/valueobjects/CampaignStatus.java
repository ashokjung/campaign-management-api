package com.ashok.campaignmanagementapi.domain.campaign.valueobjects;
import java.util.EnumSet;
import java.util.Set;

/** Lifecycle of a campaign, including which status may follow which. */
public enum CampaignStatus {
    DRAFT,
    ACTIVE,
    SCHEDULED,
    INACTIVE,
    PUBLISHING,
    PUBLISH_FAILED,
    PUBLISHED,
    CANCELLED;

    public Set<CampaignStatus> allowedTransitions() {
        return switch (this) {
            case DRAFT -> EnumSet.of(ACTIVE, SCHEDULED, CANCELLED);
            case ACTIVE -> EnumSet.of(INACTIVE, SCHEDULED, PUBLISHING, CANCELLED);
            case SCHEDULED -> EnumSet.of(SCHEDULED, INACTIVE, PUBLISHING, CANCELLED);
            case INACTIVE -> EnumSet.of(ACTIVE, CANCELLED);
            case PUBLISHING -> EnumSet.of(PUBLISHED, PUBLISH_FAILED);
            case PUBLISH_FAILED -> EnumSet.of(PUBLISHING, CANCELLED);
            case PUBLISHED, CANCELLED -> EnumSet.noneOf(CampaignStatus.class);
        };
    }

    public boolean canTransitionTo(CampaignStatus target) {
        return allowedTransitions().contains(target);
    }

    public boolean isEditable() {
        return this == DRAFT || this == INACTIVE;
    }

    public boolean isDeletable() {
        return this == DRAFT || this == CANCELLED;
    }
}