package com.ashok.campaignmanagementapi.domain.campaign.repository;

import com.ashok.campaignmanagementapi.domain.campaign.aggregate.CampaignTemplate;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.TemplateId;

import java.util.Optional;

/** Reads message templates. */
public interface CampaignTemplateRepository {

    Optional<CampaignTemplate> findById(TemplateId id);

    Optional<CampaignTemplate> findDefaultFor(ChannelType channelType);
}
