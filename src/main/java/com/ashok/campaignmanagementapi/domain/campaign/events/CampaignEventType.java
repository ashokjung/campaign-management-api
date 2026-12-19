package com.ashok.campaignmanagementapi.domain.campaign.events;


/** What happened to a campaign. */
public enum CampaignEventType {
    CREATED,
    UPDATED,
    ACTIVATED,
    DEACTIVATED,
    SCHEDULED,
    SCHEDULE_MISSED,
    PUBLISH_REQUESTED,
    PUBLISHED,
    PUBLISH_FAILED,
    CANCELLED,
    DELETED
}
