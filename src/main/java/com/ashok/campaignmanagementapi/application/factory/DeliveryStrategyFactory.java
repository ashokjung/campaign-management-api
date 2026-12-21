package com.ashok.campaignmanagementapi.application.factory;

import com.ashok.campaignmanagementapi.application.delivery.CampaignDeliveryStrategy;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;


/**
 * Creates the delivery strategy of one channel. Factory Method pattern: subclasses decide which
 * strategy to create and with which provider and limits.
 */
public abstract class DeliveryStrategyFactory {

    public abstract ChannelType channelType();

    public abstract CampaignDeliveryStrategy createStrategy();
}
