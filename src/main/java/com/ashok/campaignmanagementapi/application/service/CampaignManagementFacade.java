package com.ashok.campaignmanagementapi.application.service;

import java.util.UUID;
import java.util.stream.Collectors;

import com.ashok.campaignmanagementapi.application.dto.CampaignDetails;
import com.ashok.campaignmanagementapi.application.dto.CreateCampaignCommand;
import com.ashok.campaignmanagementapi.application.dto.UpdateCampaignCommand;
import com.ashok.campaignmanagementapi.application.dto.ResolvedConfiguration;
import com.ashok.campaignmanagementapi.application.dto.ScheduleSelection;
import com.ashok.campaignmanagementapi.application.dto.ChannelSelection;
import com.ashok.campaignmanagementapi.application.usecase.CreateCampaignUseCase;
import com.ashok.campaignmanagementapi.application.usecase.UpdateCampaignUseCase;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.BusinessUnit;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.CampaignId;
import org.springframework.stereotype.Service;

/**
 * Single entry point for changing campaigns. Facade pattern: it puts validation, audiences,
 * scheduling, strategy checks, publishing and history in the right order, and leaves the work itself
 * to other classes.
 *
 * <p>It opens no transaction. Each use case has its own, and calls reach it through Spring's proxy.
 */
@Service
public class CampaignManagementFacade {

    private final CampaignConfigurationResolver configurations;
    private final CampaignQueryService queries;
    private final CreateCampaignUseCase create;
    private final UpdateCampaignUseCase update;
    private final CampaignLifecycle lifecycle;

    public CampaignManagementFacade(CampaignConfigurationResolver configurations, CampaignQueryService queries,
                                    CreateCampaignUseCase create, UpdateCampaignUseCase update, CampaignLifecycle lifecycle) {
        this.configurations = configurations;
        this.queries = queries;
        this.create = create;
        this.update = update;
        this.lifecycle = lifecycle;
    }

    public CampaignDetails createCampaign(CreateCampaignCommand command, String actor) {
        ResolvedConfiguration configuration = configurations.resolve(
                new BusinessUnit(command.businessUnit()), command.channels(), command.audienceIds());
        return queries.get(create.execute(command, configuration, actor).value());
    }

    public CampaignDetails updateCampaign(UpdateCampaignCommand command, String actor) {
        BusinessUnit unit = new BusinessUnit(queries.get(command.campaignId()).businessUnit());
        ResolvedConfiguration configuration =
                configurations.resolve(unit, command.channels(), command.audienceIds());
        update.execute(command, configuration, actor);
        return queries.get(command.campaignId());
    }

    public void deleteCampaign(UUID id, String actor) {
        lifecycle.delete().execute(new CampaignId(id), actor);
    }

    public CampaignDetails activateCampaign(UUID id, String actor) {
        lifecycle.activate().execute(new CampaignId(id), actor);
        return queries.get(id);
    }

    public CampaignDetails deactivateCampaign(UUID id, String actor) {
        lifecycle.deactivate().execute(new CampaignId(id), actor);
        return queries.get(id);
    }

    public CampaignDetails scheduleCampaign(UUID id, ScheduleSelection schedule, String actor) {
        lifecycle.schedule().execute(new CampaignId(id), schedule, actor);
        return queries.get(id);
    }

    /**
     * Starts the publication. Templates and audiences are checked again, because they may have
     * changed since the campaign was created.
     *
     * @param id campaign
     * @param actor who publishes
     * @return the campaign, normally in PUBLISHING
     */
    public CampaignDetails publishCampaign(UUID id, String actor) {
        CampaignDetails current = queries.get(id);
        configurations.resolve(
                new BusinessUnit(current.businessUnit()),
                current.channels().stream()
                        .map(channel -> new ChannelSelection(channel.type(), channel.templateId()))
                        .toList(),
                current.audiences().stream().map(CampaignDetails.Audience::id).collect(Collectors.toSet()));
        lifecycle.publish().execute(new CampaignId(id), actor);
        return queries.get(id);
    }

    public CampaignDetails cancelCampaign(UUID id, String reason, String actor) {
        lifecycle.cancel().execute(new CampaignId(id), reason, actor);
        return queries.get(id);
    }
}
