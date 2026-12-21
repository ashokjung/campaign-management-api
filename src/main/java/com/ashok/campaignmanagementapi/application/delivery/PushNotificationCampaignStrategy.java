package com.ashok.campaignmanagementapi.application.delivery;

import com.ashok.campaignmanagementapi.application.port.DeliveryReceipt;
import com.ashok.campaignmanagementapi.application.port.PushMessage;
import com.ashok.campaignmanagementapi.application.port.PushNotificationProviderPort;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.CampaignTemplate;
import com.ashok.campaignmanagementapi.domain.campaign.exception.DomainRuleViolationException;

/** Sends push notifications. The campaign name is the title when the template has no subject. */
public class PushNotificationCampaignStrategy implements CampaignDeliveryStrategy {

    private final PushNotificationProviderPort provider;
    private final int maxLength;

    public PushNotificationCampaignStrategy(PushNotificationProviderPort provider, int maxLength) {
        this.provider = provider;
        this.maxLength = maxLength;
    }

    @Override
    public void validate(CampaignTemplate template) {
        if (template.body().length() > maxLength) {
            throw new DomainRuleViolationException("INVALID_TEMPLATE",
                    "A push template can have at most " + maxLength + " characters.");
        }
    }

    @Override
    public DeliveryReceipt deliver(DeliveryRequest request) {
        String subject = request.template().subject();
        String title = subject == null || subject.isBlank() ? request.campaignName() : subject;
        return provider.send(new PushMessage(request.idempotencyKey(), request.segmentKeys(), title,
                request.template().body()));
    }
}
