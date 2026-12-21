package com.ashok.campaignmanagementapi.application.service;

import java.util.List;
import java.util.Optional;

import com.ashok.campaignmanagementapi.application.delivery.DeliveryRequest;
import com.ashok.campaignmanagementapi.application.port.OutboxEvent;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.Campaign;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.CampaignAudience;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.CampaignTemplate;
import com.ashok.campaignmanagementapi.domain.campaign.repository.CampaignAudienceRepository;
import com.ashok.campaignmanagementapi.domain.campaign.repository.CampaignRepository;
import com.ashok.campaignmanagementapi.domain.campaign.repository.CampaignTemplateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Collects what a delivery needs in one short read-only transaction. */
@Service
public class DeliveryRequestLoader {

    private final CampaignRepository campaigns;
    private final CampaignTemplateRepository templates;
    private final CampaignAudienceRepository audiences;

    public DeliveryRequestLoader(CampaignRepository campaigns, CampaignTemplateRepository templates,
                                 CampaignAudienceRepository audiences) {
        this.campaigns = campaigns;
        this.templates = templates;
        this.audiences = audiences;
    }

    /**
     * Loads the request behind an event.
     *
     * @param event claimed event
     * @return the request, or empty when the channel no longer waits for delivery
     */
    @Transactional(readOnly = true)
    public Optional<DeliveryRequest> load(OutboxEvent event) {
        return campaigns.findById(event.campaignId())
                .filter(campaign -> campaign.isAwaiting(event.channelType()))
                .map(campaign -> toRequest(event, campaign));
    }

    private DeliveryRequest toRequest(OutboxEvent event, Campaign campaign) {
        CampaignTemplate template = campaign.channels().stream()
                .filter(channel -> channel.type() == event.channelType())
                .findFirst()
                .flatMap(channel -> templates.findById(channel.templateId()))
                .orElseThrow(() -> new IllegalStateException("Template is missing for event " + event.id()));
        List<String> segmentKeys = audiences.findAllByIds(campaign.audienceIds()).stream()
                .map(CampaignAudience::segmentKey)
                .sorted()
                .toList();
        return new DeliveryRequest(event.id(), campaign.name().value(), segmentKeys, template);
    }
}
