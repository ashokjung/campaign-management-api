package com.ashok.campaignmanagementapi.application.factory;

import com.ashok.campaignmanagementapi.application.delivery.CampaignDeliveryStrategy;
import com.ashok.campaignmanagementapi.application.delivery.EmailCampaignStrategy;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;
import org.springframework.stereotype.Component;

import com.ashok.campaignmanagementapi.application.port.EmailProviderPort;
/** Creates the email strategy. */
@Component
public class EmailStrategyFactory extends DeliveryStrategyFactory {

    private final EmailProviderPort provider;

    public EmailStrategyFactory(EmailProviderPort provider) {
        this.provider = provider;
    }

    @Override
    public ChannelType channelType() {
        return ChannelType.EMAIL;
    }

    @Override
    public CampaignDeliveryStrategy createStrategy() {
        return new EmailCampaignStrategy(provider);
    }
}
