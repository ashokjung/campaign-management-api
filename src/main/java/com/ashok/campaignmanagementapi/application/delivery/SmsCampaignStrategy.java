package com.ashok.campaignmanagementapi.application.delivery;


import com.ashok.campaignmanagementapi.application.port.DeliveryReceipt;
import com.ashok.campaignmanagementapi.application.port.SmsMessage;
import com.ashok.campaignmanagementapi.application.port.SmsProviderPort;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.CampaignTemplate;
import com.ashok.campaignmanagementapi.domain.campaign.exception.DomainRuleViolationException;

/** Sends SMS, which has no subject and a limited length. */
public class SmsCampaignStrategy implements CampaignDeliveryStrategy {

    private final SmsProviderPort provider;
    private final int maxLength;

    public SmsCampaignStrategy(SmsProviderPort provider, int maxLength) {
        this.provider = provider;
        this.maxLength = maxLength;
    }

    @Override
    public void validate(CampaignTemplate template) {
        if (template.body().length() > maxLength) {
            throw new DomainRuleViolationException("INVALID_TEMPLATE",
                    "An SMS template can have at most " + maxLength + " characters.");
        }
    }

    @Override
    public DeliveryReceipt deliver(DeliveryRequest request) {
        return provider.send(new SmsMessage(request.idempotencyKey(), request.segmentKeys(),
                request.template().body()));
    }
}
