package com.ashok.campaignmanagementapi.application.delivery;

import com.ashok.campaignmanagementapi.application.port.DeliveryReceipt;
import com.ashok.campaignmanagementapi.application.port.EmailMessage;
import com.ashok.campaignmanagementapi.application.port.EmailProviderPort;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.CampaignTemplate;
import com.ashok.campaignmanagementapi.domain.campaign.exception.DomainRuleViolationException;

/** Sends email, which must have a subject line. */
public class EmailCampaignStrategy implements CampaignDeliveryStrategy {

    private final EmailProviderPort provider;

    public EmailCampaignStrategy(EmailProviderPort provider) {
        this.provider = provider;
    }

    @Override
    public void validate(CampaignTemplate template) {
        if (template.subject() == null || template.subject().isBlank()) {
            throw new DomainRuleViolationException("INVALID_TEMPLATE", "An email template needs a subject.");
        }
    }

    @Override
    public DeliveryReceipt deliver(DeliveryRequest request) {
        return provider.send(new EmailMessage(request.idempotencyKey(), request.segmentKeys(),
                request.template().subject(), request.template().body()));
    }
}
