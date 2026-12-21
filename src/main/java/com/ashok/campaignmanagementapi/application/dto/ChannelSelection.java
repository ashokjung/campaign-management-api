package com.ashok.campaignmanagementapi.application.dto;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;

import java.util.UUID;

/**
 * A channel chosen for a campaign.
 *
 * @param type channel
 * @param templateId template, or null for the channel's default template
 */
public record ChannelSelection(ChannelType type, UUID templateId) {
}
