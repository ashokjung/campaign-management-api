package com.ashok.campaignmanagementapi.application.service;

import com.ashok.campaignmanagementapi.application.port.CampaignHistoryPort;
import com.ashok.campaignmanagementapi.application.port.DomainEventPublisher;
import com.ashok.campaignmanagementapi.application.port.OutboxPort;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.Campaign;
import com.ashok.campaignmanagementapi.domain.campaign.events.CampaignChanged;
import com.ashok.campaignmanagementapi.domain.campaign.events.CampaignEvent;
import com.ashok.campaignmanagementapi.domain.campaign.events.ChannelDeliveryRequested;
import com.ashok.campaignmanagementapi.domain.campaign.exception.CampaignNotFoundException;
import com.ashok.campaignmanagementapi.domain.campaign.exception.DuplicateCampaignNameException;
import com.ashok.campaignmanagementapi.domain.campaign.repository.CampaignRepository;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Saves a campaign together with its history and delivery work, so either all of them are stored
 * or none is. It insists on a transaction that the calling use case has opened.
 */
@Component
@Transactional(propagation = Propagation.MANDATORY)
public class CampaignUnitOfWork {

    private final CampaignRepository campaigns;
    private final CampaignHistoryPort history;
    private final OutboxPort outbox;
    private final DomainEventPublisher publisher;

    public CampaignUnitOfWork(CampaignRepository campaigns, CampaignHistoryPort history, OutboxPort outbox,
                              DomainEventPublisher publisher) {
        this.campaigns = campaigns;
        this.history = history;
        this.outbox = outbox;
        this.publisher = publisher;
    }

    public Campaign load(CampaignId id) {
        return campaigns.findById(id).orElseThrow(() -> new CampaignNotFoundException(id));
    }

    public void save(Campaign campaign) {
        campaigns.save(campaign);
        for (CampaignEvent event : campaign.pullEvents()) {
            switch (event) {
                case CampaignChanged change -> history.append(change);
                case ChannelDeliveryRequested request -> outbox.enqueue(request);
            }
            publisher.publish(event);
        }
    }

    public void requireFreeName(Campaign campaign) {
        if (campaigns.isNameTaken(campaign.businessUnit(), campaign.name(), campaign.id())) {
            throw new DuplicateCampaignNameException(campaign.businessUnit(), campaign.name());
        }
    }
}
