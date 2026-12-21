package com.ashok.campaignmanagementapi.application.delivery;


import com.ashok.campaignmanagementapi.application.port.DeliveryReceipt;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.CampaignTemplate;

/** How to send a campaign on one channel. Strategy pattern. */
public interface CampaignDeliveryStrategy {

    /**
     * Checks that the content fits the channel, before anyone tries to send it.
     *
     * @param template content to check
     */
    void validate(CampaignTemplate template);

    DeliveryReceipt deliver(DeliveryRequest request);
}
