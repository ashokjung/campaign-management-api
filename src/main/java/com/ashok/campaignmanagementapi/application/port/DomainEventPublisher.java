package com.ashok.campaignmanagementapi.application.port;

import com.ashok.campaignmanagementapi.domain.campaign.events.CampaignEvent;

/** Announces changes to other parts of this process, such as metrics. */
public interface DomainEventPublisher {

    void publish(CampaignEvent event);
}
