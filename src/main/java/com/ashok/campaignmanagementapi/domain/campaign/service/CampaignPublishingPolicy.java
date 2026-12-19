package com.ashok.campaignmanagementapi.domain.campaign.service;

import com.ashok.campaignmanagementapi.domain.campaign.aggregate.CampaignAudience;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.CampaignTemplate;
import com.ashok.campaignmanagementapi.domain.campaign.exception.DomainRuleViolationException;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.AudienceId;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.BusinessUnit;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Rules that need more than one aggregate, so they fit in none of them. */
public final class CampaignPublishingPolicy {

    /**
     * Checks that every requested audience exists and belongs to the campaign's business unit.
     *
     * @param unit business unit of the campaign
     * @param requested audiences the campaign asks for
     * @param found audiences that exist
     */
    public void checkAudiences(BusinessUnit unit, Set<AudienceId> requested, Collection<CampaignAudience> found) {
        Set<AudienceId> usable = found.stream()
                .filter(audience -> audience.businessUnit().equals(unit))
                .map(CampaignAudience::id)
                .collect(Collectors.toSet());
        if (!usable.containsAll(requested)) {
            throw new DomainRuleViolationException("AUDIENCE_NOT_AVAILABLE",
                    "Every audience must exist and belong to the business unit " + unit.value() + ".");
        }
    }

    /**
     * Checks that each template was written for the channel that uses it.
     *
     * @param templates chosen template of each channel
     */
    public void checkTemplates(Map<ChannelType, CampaignTemplate> templates) {
        templates.forEach((channel, template) -> {
            if (template.channelType() != channel) {
                throw new DomainRuleViolationException("TEMPLATE_CHANNEL_MISMATCH",
                        "Template " + template.id().value() + " is for " + template.channelType()
                                + " and cannot be used for " + channel + ".");
            }
        });
    }
}
