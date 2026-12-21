package com.ashok.campaignmanagementapi.application.factory;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.ashok.campaignmanagementapi.application.delivery.CampaignDeliveryStrategy;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;
import org.springframework.stereotype.Component;

/**
 * Finds the strategy of a channel. This is the only place that links channels to strategies, so
 * no other class needs a switch over channel types.
 */
@Component
public class DeliveryStrategyRegistry {

    private final Map<ChannelType, CampaignDeliveryStrategy> strategies = new EnumMap<>(ChannelType.class);

    /**
     * Builds the registry and fails at startup when a channel has no factory or more than one.
     *
     * @param factories all strategy factories
     */
    public DeliveryStrategyRegistry(List<DeliveryStrategyFactory> factories) {
        for (DeliveryStrategyFactory factory : factories) {
            if (strategies.put(factory.channelType(), factory.createStrategy()) != null) {
                throw new IllegalStateException("More than one delivery factory for " + factory.channelType());
            }
        }
        Set<ChannelType> missing = EnumSet.allOf(ChannelType.class);
        missing.removeAll(strategies.keySet());
        if (!missing.isEmpty()) {
            throw new IllegalStateException("No delivery factory for " + missing);
        }
    }

    public CampaignDeliveryStrategy strategyFor(ChannelType channelType) {
        return strategies.get(channelType);
    }
}
