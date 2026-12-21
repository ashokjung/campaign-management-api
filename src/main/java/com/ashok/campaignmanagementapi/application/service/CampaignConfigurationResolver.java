package com.ashok.campaignmanagementapi.application.service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ashok.campaignmanagementapi.application.dto.ChannelSelection;
import com.ashok.campaignmanagementapi.application.dto.ResolvedConfiguration;
import com.ashok.campaignmanagementapi.application.factory.DeliveryStrategyRegistry;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.CampaignTemplate;
import com.ashok.campaignmanagementapi.domain.campaign.exception.DomainRuleViolationException;
import com.ashok.campaignmanagementapi.domain.campaign.service.CampaignPublishingPolicy;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.AudienceId;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.BusinessUnit;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.TemplateId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ashok.campaignmanagementapi.domain.campaign.repository.CampaignTemplateRepository;
import com.ashok.campaignmanagementapi.domain.campaign.repository.CampaignAudienceRepository;


/** Turns requested channels and audiences into a configuration that is known to be deliverable. */
@Service
public class CampaignConfigurationResolver {

    private final CampaignTemplateRepository templates;
    private final CampaignAudienceRepository audiences;
    private final DeliveryStrategyRegistry strategies;
    private final CampaignPublishingPolicy policy = new CampaignPublishingPolicy();

    public CampaignConfigurationResolver(CampaignTemplateRepository templates, CampaignAudienceRepository audiences,
                                         DeliveryStrategyRegistry strategies) {
        this.templates = templates;
        this.audiences = audiences;
        this.strategies = strategies;
    }

    /**
     * Checks a configuration.
     *
     * @param unit business unit of the campaign
     * @param channels requested channels, each type at most once
     * @param audienceIds requested audiences
     * @return the configuration with default templates filled in
     */
    @Transactional(readOnly = true)
    public ResolvedConfiguration resolve(BusinessUnit unit, List<ChannelSelection> channels, Set<UUID> audienceIds) {
        Map<ChannelType, CampaignTemplate> chosen = new EnumMap<>(ChannelType.class);
        for (ChannelSelection selection : channels) {
            if (chosen.put(selection.type(), templateFor(selection)) != null) {
                throw new DomainRuleViolationException("DUPLICATE_CHANNEL",
                        "The channel " + selection.type() + " is listed more than once.");
            }
        }
        policy.checkTemplates(chosen);
        chosen.forEach((type, template) -> strategies.strategyFor(type).validate(template));

        Set<AudienceId> requested = audienceIds.stream().map(AudienceId::new).collect(Collectors.toSet());
        policy.checkAudiences(unit, requested, audiences.findAllByIds(requested));

        Map<ChannelType, TemplateId> templateIds = new EnumMap<>(ChannelType.class);
        chosen.forEach((type, template) -> templateIds.put(type, template.id()));
        return new ResolvedConfiguration(templateIds, requested);
    }

    private CampaignTemplate templateFor(ChannelSelection selection) {
        Optional<CampaignTemplate> template = selection.templateId() == null
                ? templates.findDefaultFor(selection.type())
                : templates.findById(new TemplateId(selection.templateId()));
        return template.orElseThrow(() -> new DomainRuleViolationException("TEMPLATE_NOT_AVAILABLE",
                selection.templateId() == null
                        ? "The channel " + selection.type() + " has no default template."
                        : "No template has the ID " + selection.templateId() + "."));
    }
}
