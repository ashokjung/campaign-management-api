package com.ashok.campaignmanagementapi.domain.campaign.aggregate;

import com.ashok.campaignmanagementapi.domain.campaign.entity.CampaignChannel;
import com.ashok.campaignmanagementapi.domain.campaign.exception.DomainRuleViolationException;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.*;

import java.time.Instant;
import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Builds a new campaign step by step. Name, business unit and period are required. Description,
 * channels, audiences and schedule are optional.
 *
 * <p>{@link #build} goes through the aggregate, so a built campaign obeys the same rules as any other.
 */
public final class CampaignBuilder {

    private final Map<ChannelType, TemplateId> channels = new EnumMap<>(ChannelType.class);
    private final Set<AudienceId> audienceIds = new LinkedHashSet<>();
    private BusinessUnit businessUnit;
    private CampaignName name;
    private CampaignPeriod period;
    private String description;
    private CampaignSchedule schedule;

    private CampaignBuilder() {
    }

    public static CampaignBuilder newCampaign() {
        return new CampaignBuilder();
    }

    public CampaignBuilder ownedBy(BusinessUnit unit) {
        this.businessUnit = unit;
        return this;
    }

    public CampaignBuilder named(CampaignName campaignName) {
        this.name = campaignName;
        return this;
    }

    public CampaignBuilder during(CampaignPeriod campaignPeriod) {
        this.period = campaignPeriod;
        return this;
    }

    public CampaignBuilder describedAs(String text) {
        this.description = text;
        return this;
    }

    public CampaignBuilder onChannel(ChannelType type, TemplateId templateId) {
        this.channels.put(type, templateId);
        return this;
    }

    public CampaignBuilder forAudiences(Collection<AudienceId> ids) {
        this.audienceIds.addAll(ids);
        return this;
    }

    public CampaignBuilder scheduledFor(CampaignSchedule plannedSchedule) {
        this.schedule = plannedSchedule;
        return this;
    }

    /**
     * Creates the campaign, and schedules it when a schedule was given.
     *
     * @param actor who creates it
     * @param now current time
     * @return a campaign in DRAFT, or in SCHEDULED when a schedule was given
     */
    public Campaign build(String actor, Instant now) {
        requirePresent(businessUnit, "business unit");
        requirePresent(name, "name");
        requirePresent(period, "period");
        Campaign campaign = Campaign.create(new CampaignState(
                CampaignId.newId(), businessUnit, name, description, period, CampaignStatus.DRAFT,
                channels.entrySet().stream()
                        .map(entry -> CampaignChannel.pending(entry.getKey(), entry.getValue()))
                        .toList(),
                audienceIds, null, false, AuditInfo.createdBy(actor, now), null));
        if (schedule != null) {
            campaign.schedule(schedule, actor, now);
        }
        return campaign;
    }

    private static void requirePresent(Object value, String field) {
        if (value == null) {
            throw new DomainRuleViolationException("CAMPAIGN_INCOMPLETE", "A campaign needs a " + field + ".");
        }
    }
}
