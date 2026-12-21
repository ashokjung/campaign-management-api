package com.ashok.campaignmanagementapi.application.mapper;


import com.ashok.campaignmanagementapi.application.dto.CreateCampaignCommand;
import com.ashok.campaignmanagementapi.application.dto.ResolvedConfiguration;
import com.ashok.campaignmanagementapi.application.dto.ScheduleSelection;
import com.ashok.campaignmanagementapi.application.dto.UpdateCampaignCommand;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.CampaignBuilder;
import com.ashok.campaignmanagementapi.domain.campaign.aggregate.CampaignContent;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.BusinessUnit;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignName;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignPeriod;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignSchedule;

/** Turns commands into domain objects. */
public final class CampaignCommandMapper {

    private CampaignCommandMapper() {
    }

    public static CampaignBuilder toBuilder(CreateCampaignCommand command, ResolvedConfiguration configuration) {
        CampaignBuilder builder = CampaignBuilder.newCampaign()
                .ownedBy(new BusinessUnit(command.businessUnit()))
                .named(new CampaignName(command.name()))
                .during(new CampaignPeriod(command.startAt(), command.endAt()))
                .describedAs(command.description())
                .forAudiences(configuration.audienceIds());
        configuration.templates().forEach(builder::onChannel);
        if (command.schedule() != null) {
            builder.scheduledFor(toSchedule(command.schedule()));
        }
        return builder;
    }

    public static CampaignContent toContent(UpdateCampaignCommand command, ResolvedConfiguration configuration) {
        return new CampaignContent(
                new CampaignName(command.name()),
                command.description(),
                new CampaignPeriod(command.startAt(), command.endAt()),
                configuration.templates(),
                configuration.audienceIds());
    }

    public static CampaignSchedule toSchedule(ScheduleSelection selection) {
        return new CampaignSchedule(selection.publishAt(), selection.timeZone());
    }
}
