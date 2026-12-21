package com.ashok.campaignmanagementapi.application.factory;

import com.ashok.campaignmanagementapi.application.delivery.CampaignDeliveryStrategy;
import com.ashok.campaignmanagementapi.application.delivery.SmsCampaignStrategy;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;
import org.springframework.stereotype.Component;
import com.ashok.campaignmanagementapi.application.port.SmsProviderPort;

/** Creates the SMS strategy. */
@Component
public class SmsStrategyFactory extends DeliveryStrategyFactory {

    /** Three concatenated SMS segments of 160 characters. */
    static final int MAX_LENGTH = 480;

    private final SmsProviderPort provider;

    public SmsStrategyFactory(SmsProviderPort provider) {
        this.provider = provider;
    }

    @Override
    public ChannelType channelType() {
        return ChannelType.SMS;
    }

    @Override
    public CampaignDeliveryStrategy createStrategy() {
        return new SmsCampaignStrategy(provider, MAX_LENGTH);
    }
}
