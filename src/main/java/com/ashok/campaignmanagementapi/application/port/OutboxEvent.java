package com.ashok.campaignmanagementapi.application.port;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;

import java.util.UUID;

/**
 * A claimed piece of delivery work.
 *
 * @param id identity, also sent to the provider as the idempotency key
 * @param campaignId campaign to deliver
 * @param channelType channel to deliver on
 * @param attempts attempts so far, including this one
 * @param correlationId correlation ID of the request that caused it, or null
 */
public record OutboxEvent(UUID id, CampaignId campaignId, ChannelType channelType, int attempts, String correlationId) {
}
