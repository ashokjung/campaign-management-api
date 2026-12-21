package com.ashok.campaignmanagementapi.infrastructure.messaging;

import com.ashok.campaignmanagementapi.application.port.DomainEventPublisher;
import com.ashok.campaignmanagementapi.domain.campaign.events.CampaignEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/** Publishes domain events as Spring events inside this process. */
@Component
public class SpringDomainEventPublisher implements DomainEventPublisher {

    private final ApplicationEventPublisher publisher;

    public SpringDomainEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void publish(CampaignEvent event) {
        publisher.publishEvent(event);
    }
}
