package com.ashok.campaignmanagementapi.application.factory;

import com.ashok.campaignmanagementapi.application.delivery.CampaignDeliveryStrategy;
import com.ashok.campaignmanagementapi.application.delivery.PushNotificationCampaignStrategy;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;
import org.springframework.stereotype.Component;
import com.ashok.campaignmanagementapi.application.port.PushNotificationProviderPort;
/** Creates the push notification strategy. */
@Component
public class PushNotificationStrategyFactory extends DeliveryStrategyFactory {

    /** Longer texts are cut off on most phones. */
    static final int MAX_LENGTH = 240;

    private final PushNotificationProviderPort provider;

    public PushNotificationStrategyFactory(PushNotificationProviderPort provider) {
        this.provider = provider;
    }

    @Override
    public ChannelType channelType() {
        return ChannelType.PUSH;
    }

    @Override
    public CampaignDeliveryStrategy createStrategy() {
        return new PushNotificationCampaignStrategy(provider, MAX_LENGTH);
    }
}
